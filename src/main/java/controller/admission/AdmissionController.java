package controller.admission;

import controller.DatabaseConnection;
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
    private ComboBox<String> selectPatient;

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

    // Database connection details
    private static final String DB_URL = "jdbc:mariadb://dbstudents01.imi.uni-luebeck.de:3306/pmiw24ops_v01";
    private static final String DB_USER = "pmiw24ops";
    private static final String DB_PASSWORD = "]LGK)EnlV9vKzd63";


	@FXML
	private void initialize() {
		System.out.println("Initialize Admission-Tab!");
		try {
			//Access to Singleton-DSLContext
			context = DatabaseConnection.getInstance().getContext();
		} catch (SQLException e) {
			e.printStackTrace();
			System.out.println("Failed to connect to database");
		}
	}
	private void loadPatients() {
		try {
			// Fetch patients from the database
			List<PatientRecord> patients = context.selectFrom(Patient.PATIENT).fetchInto(PatientRecord.class);

			// Create an ObservableList to store full names
			ObservableList<String> patientNames = FXCollections.observableArrayList();

			// Populate the list with full names (Firstname + Lastname)
			for (PatientRecord patient : patients) {
				String fullName = patient.getPatientenId()+ ": " + patient.getNachname()+ "," + patient.getVorname();
				patientNames.add(fullName);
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
        try {
            // Establish database connection and initialize DSLContext
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            context = DSL.using(conn, SQLDialect.MARIADB);
            System.out.println("Database connection established successfully.");

            // Populate the ComboBox with patient data
            loadPatients();
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Failed to establish database connection.");
        }
    }

    private void loadPatients() {
        try {
            // Fetch patients from the database
            List<PatientRecord> patients = context.selectFrom(Patient.PATIENT).fetchInto(PatientRecord.class);

            // Create an ObservableList to store full names
            ObservableList<String> patientNames = FXCollections.observableArrayList();

            // Populate the list with full names (Firstname + Lastname)
            for (PatientRecord patient : patients) {
                String fullName = patient.getPatientenId() + ": " + patient.getNachname() + "," + patient.getVorname();
                patientNames.add(fullName);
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
    private void createCase() {
        System.out.println("Opening Fall/OP Window!");

        try {
            // Get the selected patient from the ComboBox
            String selectedPatient = selectPatient.getSelectionModel().getSelectedItem();
            if (selectedPatient == null) {
                System.out.println("No patient selected!");
                return;
            }

            // Extract the patient ID from the selected item (format: "ID: Lastname,Firstname")
            int patientId = Integer.parseInt(selectedPatient.split(":")[0].trim());

            // Load the new window for creating a case
            root = ControllerInjection.load("/fxml/PaneCaseTemp.fxml",
                    Map.of(CaseController.class, () -> new CaseController(patientId))
			); // Pass the patient ID to the CaseController
            Stage stage = new Stage();
            stage.setTitle("Fall/OP");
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
        try {
            root = ControllerInjection.load("/fxml/PaneDiagnoseTemp.fxml",
                    PatientController.class, () -> new PatientController());
            Stage stage = new Stage();
            stage.setTitle("Diagnose");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    @FXML
    private void editPatient() {
        System.out.println("Editing patient...");

        try {
            // Get the selected patient from the ComboBox
            String selectedPatient = selectPatient.getSelectionModel().getSelectedItem();
            if (selectedPatient == null) {
                System.out.println("No patient selected!");
                return;
            }

            // Extract Patient_ID from the selected item (e.g., "ID: Lastname, Firstname")
            Integer patientId = Integer.parseInt(selectedPatient.split(":")[0].trim());

            // Load the patient editing window, passing the selected Patient_ID
            root = ControllerInjection.load("/fxml/PanePatient.fxml",
                    PatientController.class, () -> new PatientController(patientId)); // Pass Patient_ID to PatientController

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




}
