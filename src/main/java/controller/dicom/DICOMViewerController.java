package controller.dicom;



import com.pixelmed.dicom.AttributeList;
import com.pixelmed.dicom.TagFromName;
import controller.communication.DICOM.DicomCFind;
import controller.communication.DICOM.DicomCGet;
import controller.communication.DICOM.DicomToJpg;
import controller.communication.DICOM.DicomViewer;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import model.db.jooq.tables.Patient;
import model.db.jooq.tables.records.PatientRecord;
import org.jooq.DSLContext;
import util.DBComboBox;

import static controller.communication.DICOM.DicomCFind.getAttributeValue;


import java.io.File;
import java.io.IOException;
import java.util.List;

public class DICOMViewerController {

    @FXML
    private DBComboBox<PatientRecord> patComboBox;

    @FXML
    private TreeView<String> treeViewDicom;

    private final DSLContext context;

    public DICOMViewerController(DSLContext context){
        this.context = context;

    }
    @FXML
    private void initialize() {
        loadPatients();
        setupTreeViewListener();
        setupComboBoxClickListener();
    }

    /**
     * this Method load the DICOM Tree Items of the selected Patient
     */
    @FXML
    private void loadDicomData() {
        PatientRecord selectedPatient = patComboBox.getSelectionModel().getSelectedItem();
        if (selectedPatient == null) {
            System.out.println("No patient selected.");
            return;
        }

        String patientName =selectedPatient.getVorname().trim()  + "^" + selectedPatient.getNachname().trim();
      //  String patientBirthDate = selectedPatient.getGeburtsdatum().toString();

        System.out.println("Loading DICOM data for Patient: " + patientName );

        // Root node for TreeView
        TreeItem<String> rootItem = new TreeItem<>("Studies for Patient: " + patientName);
        treeViewDicom.setRoot(rootItem);

        new Thread(() -> {
            // **Step 1: Perform C-FIND for Studies using Patient Name**
            List<AttributeList> studies = DicomCFind.performCFind("STUDY", TagFromName.PatientName, patientName);

            Platform.runLater(() -> {
                for (AttributeList study : studies) {
                    String studyUID = getAttributeValue(study, TagFromName.StudyInstanceUID);
                    String studyDescription = getAttributeValue(study, TagFromName.StudyDescription);
                    TreeItem<String> studyItem = new TreeItem<>("Study: " + studyDescription + " [" + studyUID + "]");

                    // **Step 2: Perform C-FIND for Series within each Study**
                    List<AttributeList> seriesList = DicomCFind.performCFind("SERIES", TagFromName.StudyInstanceUID, studyUID);

                    for (AttributeList series : seriesList) {
                        String seriesUID = getAttributeValue(series, TagFromName.SeriesInstanceUID);
                        String seriesDescription = getAttributeValue(series, TagFromName.SeriesDescription);
                        TreeItem<String> seriesItem = new TreeItem<>("Series: " + seriesDescription + " [" + seriesUID + "]");

                        // **Step 3: Perform C-FIND for Images within each Series**
                        List<AttributeList> images = DicomCFind.performCFind("IMAGE", TagFromName.SeriesInstanceUID, seriesUID);

                        for (AttributeList image : images) {
                            String sopInstanceUID = getAttributeValue(image, TagFromName.SOPInstanceUID);
                            TreeItem<String> imageItem = new TreeItem<>("Image: " + sopInstanceUID);
                            seriesItem.getChildren().add(imageItem);
                        }

                        studyItem.getChildren().add(seriesItem);
                    }

                    rootItem.getChildren().add(studyItem);
                }

                rootItem.setExpanded(true);
                System.out.println("DICOM hierarchy loaded into TreeView.");
            });
        }).start();
    }


    /**
     * Adds a listener to the TreeView to handle user clicks on image nodes.
     */
    private void setupTreeViewListener() {
        treeViewDicom.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && newValue.getValue().startsWith("Image:")) {
                // Extract SOPInstanceUID from the TreeItem's value
                String sopInstanceUID = extractSOPInstanceUID(newValue.getValue());
                if (sopInstanceUID != null) {
                    handleImageSelection(sopInstanceUID);
                }
            }
        });
    }
    /**
     * Extracts the SOPInstanceUID from a TreeItem's string value.
     *
     * @param treeItemValue The string value of the TreeItem.
     * @return The extracted SOPInstanceUID, or null if not found.
     */
    private String extractSOPInstanceUID(String treeItemValue) {
        // Example format: "Image: ID_0247eb561"
        if (treeItemValue.startsWith("Image:")) {
            return treeItemValue.substring("Image:".length()).trim();
        }
        return null;
    }
    /**
     * Handles the selection of an image in the TreeView.
     *
     * @param sopInstanceUID The SOPInstanceUID of the selected image.
     */
    private void handleImageSelection(String sopInstanceUID) {
        System.out.println("Selected SOPInstanceUID: " + sopInstanceUID);

        // Define directories for DICOM and PNG files
        String outputDir = "dicom-images-test";
        String pngDir = "convertedToPng";

        // Define file paths
        String dicomFilePath = outputDir + "/" + sopInstanceUID + ".dcm";
        String pngFilePath = pngDir + "/" + sopInstanceUID + ".png";

        new Thread(() -> {
            try {
                // Ensure the DICOM and PNG directories exist
                File pngDirectory = new File(pngDir);
                if (!pngDirectory.exists() && !pngDirectory.mkdirs()) {
                    throw new IOException("Failed to create PNG directory: " + pngDir);
                }

                // Step 1: Perform C-GET to retrieve the DICOM file
                DicomCGet.retrieveData(null, null, null, sopInstanceUID, outputDir);
                System.out.println("DICOM file retrieved successfully: " + dicomFilePath);

                // Step 2: Convert the DICOM file to PNG
                DicomToJpg dicomToJpg = new DicomToJpg();
                dicomToJpg.conversionOfDicomToJava(dicomFilePath, pngFilePath);
                System.out.println("DICOM file converted to PNG: " + pngFilePath);

                // Step 3: Display the PNG file on the JavaFX Application Thread
                Platform.runLater(() -> {
                    try {
                        DicomViewer.displayFirstFrame(pngFilePath);
                    } catch (Exception e) {
                        System.err.println("Error displaying the PNG file: " + e.getMessage());
                        e.printStackTrace();
                    }
                });
            } catch (Exception e) {
                System.err.println("Error handling image selection: " + e.getMessage());
                e.printStackTrace();
            }
        }).start();
    }

    /**
     * load the comboBox with the Pat from the Database
     */
    public void loadPatients() {
        try {
            patComboBox.setText(patient -> patient.getPatientenId()+ ": " +  patient.getVorname() + " " + patient.getNachname());
            List<PatientRecord> patients = context.selectFrom(Patient.PATIENT).fetchInto(PatientRecord.class);
            ObservableList<PatientRecord> patientNames = FXCollections.observableArrayList(patients);
            patComboBox.setItems(patientNames);
            System.out.println("Patients loaded into ComboBox.");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error loading patients into ComboBox.");
        }
    }
    /**
     * Adds a listener to the patient ComboBox that triggers when the ComboBox is clicked.
     */
    private void setupComboBoxClickListener() {
        patComboBox.setOnMouseClicked(event -> {
            loadPatients();
        });
    }
}