package controller.dicom;



import com.pixelmed.dicom.AttributeList;
import com.pixelmed.dicom.TagFromName;
import controller.communication.DICOM.DicomCFind;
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


import java.util.List;

public class DICOMViewerController {

    @FXML
    private DBComboBox<PatientRecord> patComboBox;

    @FXML
    private TreeView<String> treeViewDicom;

    private DSLContext context;

    public DICOMViewerController(DSLContext context){
        this.context = context;

    }
    @FXML
    private void initialize() {
        loadPatients();
    }

    @FXML
    void convertToPng(ActionEvent event) {

    }
    @FXML
    void exitApplication(ActionEvent event) {

    }
    @FXML
    private void loadDicomData(ActionEvent event) {
        // Get the selected patient
        PatientRecord selectedPatient = patComboBox.getSelectionModel().getSelectedItem();
        if (selectedPatient == null) {
            System.out.println("No patient selected.");
            return;
        }

        //String patientID = String.valueOf(selectedPatient.getPatientenId()); TODO: remove after debugging
        String patientID = "99001";
        System.out.println("Loading DICOM data for PatientID: " + patientID);

        // Root node for TreeView
        TreeItem<String> rootItem = new TreeItem<>("Studies for Patient: " + patientID);
        treeViewDicom.setRoot(rootItem);

        new Thread(() -> {
            List<AttributeList> studies = DicomCFind.performCFind(
                    "STUDY",
                    TagFromName.PatientID,
                    patientID
            );

            Platform.runLater(() -> {
                for (AttributeList study : studies) {
                    String studyUID = getAttributeValue(study, TagFromName.StudyInstanceUID);
                    String studyDescription = getAttributeValue(study, TagFromName.StudyDescription);
                    TreeItem<String> studyItem = new TreeItem<>("Study: " + studyDescription + " [" + studyUID + "]");

                    List<AttributeList> seriesList = DicomCFind.performCFind(
                            "SERIES",
                            TagFromName.StudyInstanceUID,
                            studyUID
                    );

                    for (AttributeList series : seriesList) {
                        String seriesUID = getAttributeValue(series, TagFromName.SeriesInstanceUID);
                        String seriesDescription = getAttributeValue(series, TagFromName.SeriesDescription);
                        TreeItem<String> seriesItem = new TreeItem<>("Series: " + seriesDescription + " [" + seriesUID + "]");

                        List<AttributeList> images = DicomCFind.performCFind(
                                "IMAGE",
                                TagFromName.SeriesInstanceUID,
                                seriesUID
                        );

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



    @FXML
    private void retrieveSelectedImage(ActionEvent event) {

    }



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
}