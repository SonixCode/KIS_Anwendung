package controller.admission;

import controller.DatabaseConnection;
import controller.overview.OverviewController;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.stage.Stage;
import org.jooq.DSLContext;
import util.ControllerInjection;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import model.db.jooq.tables.Patient;
import model.db.jooq.tables.records.PatientRecord;
import util.DBComboBox;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;


import java.io.IOException;
import java.util.Map;

@SuppressWarnings({"Convert2MethodRef", "FieldCanBeLocal"})
public class AdmissionController {
    private DSLContext context;


    private Parent root;

    @FXML
    private DBComboBox<PatExample> selectPatient;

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

    // Database connection details
    //private static final String DB_URL = "jdbc:mariadb://dbstudents01.imi.uni-luebeck.de:3306/pmiw24ops_v01"; //TODO: soll rausgelöscht werden
    //private static final String DB_USER = "pmiw24ops";
    //private static final String DB_PASSWORD = "]LGK)EnlV9vKzd63";



    public AdmissionController(OverviewController overviewController, DSLContext context) {
        this.overviewController = overviewController;
        this.context = context;
    }

    public void loadPatients() {
		try {
            selectPatient.setText(patExample -> patExample.id()+ ": " +  patExample.vorname() + " " + patExample.nachname());

			// Fetch patients from the database
			List<PatientRecord> patients = context.selectFrom(Patient.PATIENT).fetchInto(PatientRecord.class);

			// Create an ObservableList to store full names
			ObservableList<PatExample> patientNames = FXCollections.observableArrayList();

			for (PatientRecord patient : patients) {
				patientNames.add(new PatExample(patient.getPatientenId(),patient.getVorname(), patient.getNachname()));
			}

			// Set the items in the ComboBox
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


    @FXML
    private void createCase() {
        System.out.println("Opening Fall/OP Window!");

        try {
            // Get the selected patient from the ComboBox
            PatExample selectedPatient = selectPatient.getSelectionModel().getSelectedItem();
            if (selectedPatient == null) {
                System.out.println("No patient selected!");
                return;
            }

            // Load the new window for creating a case
            root = ControllerInjection.load("/fxml/PaneCaseTemp.fxml",
                    Map.of(CaseController.class, () -> new CaseController(selectedPatient.id(),context))); // Pass the patient ID to the CaseController
            Stage stage = new Stage();
            stage.setTitle("Fall anlegen");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (NumberFormatException e) {
            System.out.println("Error parsing patient ID from ComboBox selection.");
            e.printStackTrace();
        }
    }

    @FXML
    private void createDiagnosis() {
        System.out.println("Diagnose Window!");
        PatExample selectedPatient = selectPatient.getSelectionModel().getSelectedItem();
        try {
            root = ControllerInjection.load("/fxml/PaneDiagnoseTemp.fxml",
                    DiagnosisController.class, () -> new DiagnosisController(selectedPatient.id(),context));
            Stage stage = new Stage();
            stage.setTitle("Diagnose");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void createOP() {
        System.out.println("Editing operation...");

        try {
            PatExample selectedPatient = selectPatient.getSelectionModel().getSelectedItem();
            if (selectedPatient == null) {
                System.out.println("No patient selected!");
                return;
            }

            root = ControllerInjection.load("/fxml/PaneOpTemp.fxml",

                    OPController.class, () -> new OPController(selectedPatient.id(), context)); // Pass Patient_ID to PatientController


            Stage stage = new Stage();
            stage.setTitle("OP anlegen");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (NumberFormatException e) {
            System.out.println("Error parsing Patient_ID.");
            e.printStackTrace();
        }

    }
    @FXML
    void createProcedure() {
        System.out.println("Create Procedure...");

        try {
            // Get the selected patient from the ComboBox
            PatExample selectedPatient = selectPatient.getSelectionModel().getSelectedItem();
            if (selectedPatient == null) {
                System.out.println("No patient selected!");
                return;
            }

            // Use ControllerInjection to load the FXML and pass the appropriate constructor
            root = ControllerInjection.load("/fxml/PaneProzedurTemp.fxml",
                    Map.of(ProcedureController.class,
                            () -> new ProcedureController(selectedPatient.id(), context))
            );

            // Create and display the stage for the procedure
            Stage stage = new Stage();
            stage.setTitle("Prozedur anlegen");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            System.out.println("Error loading the Procedure window.");
            e.printStackTrace();
        } catch (NumberFormatException e) {
            System.out.println("Error parsing Patient_ID.");
            e.printStackTrace();
        }
    }

    @FXML
    private void editPatient() {
        System.out.println("Editing patient...");

        try {
            // Get the selected patient from the ComboBox
            PatExample selectedPatient = selectPatient.getSelectionModel().getSelectedItem();
            if (selectedPatient == null) {
                System.out.println("No patient selected!");
                return;
            }

            root = ControllerInjection.load("/fxml/PanePatient.fxml",

                    PatientController.class, () -> new PatientController(selectedPatient.id(), this, context )); // Pass Patient_ID to PatientController


            Stage stage = new Stage();
            stage.setTitle("Edit Patient");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (NumberFormatException e) {
            System.out.println("Error parsing Patient_ID.");
            e.printStackTrace();
        }
    }

    public void updateOverview(){
        overviewController.fetchAndSetAll();
    }


}
