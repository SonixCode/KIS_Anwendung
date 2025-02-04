package controller.admission;

import controller.overview.OverviewController;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Screen;
import javafx.stage.Stage;
import org.jooq.DSLContext;
import util.ControllerInjection;
import model.db.jooq.tables.Patient;
import model.db.jooq.tables.records.PatientRecord;
import util.DBComboBox;

import java.util.List;
import java.io.IOException;
import java.util.Map;

@SuppressWarnings({"Convert2MethodRef", "FieldCanBeLocal"})
public class AdmissionController {
    private DSLContext context;
    private PatientRecord patient;


    private Parent root;

    @FXML
    private DBComboBox<PatientRecord> selectPatient;

    /**
     * For KIS System
     */
    @FXML
    private CaseController caseController; //line 26-27 in TabAdmission.fxml

    /**
     * For OPS System
     */
    @FXML
    private OPController opController; //line 26-27 in TabAdmission.fxml

    private OverviewController overviewController;

    /**
     * Constructor for AdmissionController.
     * @param overviewController the overview controller for managing overview operations
     * @param context the database context for performing database operations
     */
    public AdmissionController(OverviewController overviewController, DSLContext context) {
        this.overviewController = overviewController;
        this.context = context;
        patient = new PatientRecord();
    }
    /**
     * Loads patients from the database and populates the ComboBox.
     */
    public void loadPatients() {
        try {
            selectPatient.setText(patient -> patient.getPatientenId()+ ": " +  patient.getVorname() + " " + patient.getNachname());

            // Fetch patients from the database
            List<PatientRecord> patients = context.selectFrom(Patient.PATIENT).fetchInto(PatientRecord.class);

            // Create an ObservableList to store full names
            ObservableList<PatientRecord> patientNames = FXCollections.observableArrayList(patients);

            //Set the items in the ComboBox
            selectPatient.setItems(patientNames);
            System.out.println("Patients loaded into ComboBox.");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error loading patients into ComboBox.");
        }
    }
    @FXML
    private void initialize() {
        System.out.println("Initialize Admission-Tab!");
        loadPatients();
    }

    /**
     * Creates a new case for the selected patient.
     */
    @FXML
    private void createCase() {
        System.out.println("Opening Fall/OP Window!");

        try {
            // Get the selected patient from the ComboBox
            patient = selectPatient.getSelectionModel().getSelectedItem();
            if (patient == null) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Fehler");
                alert.setHeaderText(null);
                alert.setContentText("Kein Patient ausgewählt!");
                alert.showAndWait();

                return;
            }

            // Load the new window for creating a case
            root = ControllerInjection.load("/fxml/PaneCaseTemp.fxml",
                    Map.of(CaseController.class, () -> new CaseController(patient.getPatientenId(),context))); // Pass the patient ID to the CaseController
            Stage stage = new Stage();
            stage.setTitle("Fall anlegen");
            stage.setScene(new Scene(root));
            Screen screen = Screen.getPrimary();
            Rectangle2D bounds = screen.getVisualBounds();
            stage.setX(bounds.getMinX());
            stage.setY(bounds.getMinY());
            stage.setWidth(bounds.getWidth());
            stage.setHeight(bounds.getHeight());
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (NumberFormatException e) {
            System.out.println("Error parsing patient ID from ComboBox selection.");
            e.printStackTrace();
        }
    }

    /**
     * Opens a diagnosis window for the selected patient.
     */
    @FXML
    private void createDiagnosis() {
        System.out.println("Diagnose Window!");
        patient = selectPatient.getSelectionModel().getSelectedItem();
        if (patient == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Fehler");
            alert.setHeaderText(null);
            alert.setContentText("Kein Patient ausgewählt!");
            alert.showAndWait();

            return;
        }

        try {

            root = ControllerInjection.load("/fxml/PaneDiagnoseTemp.fxml",
                    DiagnosisController.class, () -> new DiagnosisController(patient.getPatientenId(),context));
            Stage stage = new Stage();
            stage.setTitle("Diagnose");
            stage.setScene(new Scene(root));
            Screen screen = Screen.getPrimary();
            Rectangle2D bounds = screen.getVisualBounds();
            stage.setX(bounds.getMinX());
            stage.setY(bounds.getMinY());
            stage.setWidth(bounds.getWidth());
            stage.setHeight(bounds.getHeight());
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    /**
     * Opens an operation editing window for the selected patient.
     */
    @FXML
    void createOP() {
        System.out.println("Editing operation...");
        patient = selectPatient.getSelectionModel().getSelectedItem();
        try {
            if (patient == null) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Fehler");
                alert.setHeaderText(null);
                alert.setContentText("Kein Patient ausgewählt!");
                alert.showAndWait();

                return;
            }

            root = ControllerInjection.load("/fxml/PaneOpTemp.fxml",

                    OPController.class, () -> new OPController(this, patient.getPatientenId(), context)); // Pass Patient_ID to PatientController


            Stage stage = new Stage();
            stage.setTitle("OP anlegen");
            stage.setScene(new Scene(root));
            Screen screen = Screen.getPrimary();
            Rectangle2D bounds = screen.getVisualBounds();
            stage.setX(bounds.getMinX());
            stage.setY(bounds.getMinY());
            stage.setWidth(bounds.getWidth());
            stage.setHeight(bounds.getHeight());
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (NumberFormatException e) {
            System.out.println("Error parsing Patient_ID.");
            e.printStackTrace();
        }

    }
    /**
     * Opens a procedure creation window for the selected patient.
     */
    @FXML
    void createProcedure() {
        System.out.println("Create Procedure...");
        patient = selectPatient.getSelectionModel().getSelectedItem();
        try {
            if (patient == null) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Fehler");
                alert.setHeaderText(null);
                alert.setContentText("Kein Patient ausgewählt!");
                alert.showAndWait();

                return;
            }

            // Use ControllerInjection to load the FXML and pass the appropriate constructor
            root = ControllerInjection.load("/fxml/PaneProzedurTemp.fxml",
                    Map.of(ProcedureController.class,
                            () -> new ProcedureController(patient.getPatientenId(), context))
            );

            // Create and display the stage for the procedure
            Stage stage = new Stage();
            stage.setTitle("Prozedur anlegen");
            stage.setScene(new Scene(root));
            Screen screen = Screen.getPrimary();
            Rectangle2D bounds = screen.getVisualBounds();
            stage.setX(bounds.getMinX());
            stage.setY(bounds.getMinY());
            stage.setWidth(bounds.getWidth());
            stage.setHeight(bounds.getHeight());
            stage.show();
        } catch (IOException e) {
            System.out.println("Error loading the Procedure window.");
            e.printStackTrace();
        } catch (NumberFormatException e) {
            System.out.println("Error parsing Patient_ID.");
            e.printStackTrace();
        }
    }
    /**
     * Opens a patient editing window for the selected patient.
     */
    @FXML
    private void editPatient() {
        System.out.println("Editing patient...");
        patient = selectPatient.getSelectionModel().getSelectedItem();
        if (patient == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Fehler");
            alert.setHeaderText(null);
            alert.setContentText("Kein Patient ausgewählt!");
            alert.showAndWait();

            return;
        }
        try {

            root = ControllerInjection.load("/fxml/PanePatient.fxml",

                    PatientController.class, () -> new PatientController(patient.getPatientenId(), this, context )); // Pass Patient_ID to PatientController


            Stage stage = new Stage();
            stage.setTitle("Edit Patient");
            stage.setScene(new Scene(root));
            Screen screen = Screen.getPrimary();
            Rectangle2D bounds = screen.getVisualBounds();
            stage.setX(bounds.getMinX());
            stage.setY(bounds.getMinY());
            stage.setWidth(bounds.getWidth());
            stage.setHeight(bounds.getHeight());
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (NumberFormatException e) {
            System.out.println("Error parsing Patient_ID.");
            e.printStackTrace();
        }
    }
    /**
     * Updates the overview panel with the given case ID.
     * @param fallID the ID of the case to be updated
     */
    public void updateOverview(int fallID){
        overviewController.fetchAndSetAll(fallID);
    }


}
