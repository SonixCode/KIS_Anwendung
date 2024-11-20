package controller.admission;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.stage.Stage;
import org.jooq.DSLContext;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import model.db.jooq.tables.Patient;
import model.db.jooq.tables.records.PatientRecord;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class PatientController {

    @FXML
    private TextField Hints;

    @FXML
    private TextField creationDate;

    @FXML
    private TextField creatorName;

    @FXML
    private TextField insuranceNumber;

    @FXML
    private DatePicker patientBirthdate;

    @FXML
    private TextField patientBirthplace;

    @FXML
    private TextField patientCellphone;

    @FXML
    private TextField patientCity;

    @FXML
    private TextField patientCountry;

    @FXML
    private RadioButton patientDiv;

    @FXML
    private RadioButton patientFemale;

    @FXML
    private TextField patientFirstname;

    @FXML
    private TextField patientLastname;

    @FXML
    private RadioButton patientMale;

    @FXML
    private TextField patientPostcode;

    @FXML
    private TextField patientStreet;

    @FXML
    private TextField user;


    // Database connection details
    private static final String DB_URL = "jdbc:mariadb://dbstudents01.imi.uni-luebeck.de:3306/pmiw24ops_v01";
    private static final String DB_USER = "pmiw24ops";
    private static final String DB_PASSWORD = "]LGK)EnlV9vKzd63";

    private DSLContext context;

    /**
     * This Method get compiled before the class [objects] is compiled. It establishs the connection to the database before compiling the class
     */
    @FXML
    private void initialize() {
        System.out.println("Initialize Patient-Tab!");
        try {
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            context = DSL.using(conn, SQLDialect.MARIADB);
            System.out.println("Database connection established successfully.");
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Failed to establish database connection.");
        }
    }

    /**
     * if you click in the button "Patientenanliegen" you can type the Data for the patient which is then been extacted and
     * saved in the String below
     * Careful the data should match the format of what is defined in the Database !!
     * Since we also have more attributes in our data than we can add in the GUI like "Erstellername" , we also need to add that as
     * a variable. Otherwise, we get an error since we defined this values to not be null. Use a static values fpr those data
     * we will adjust it to be dynamic later
     */
    @FXML
    private void createPatient() {
        System.out.println("Creating patient!");

        try {
            String firstname = patientFirstname.getText();
            String lastname = patientLastname.getText();
            LocalDate birthdate = patientBirthdate.getValue();
            String birthplace = patientBirthplace.getText();
            String street = patientStreet.getText();
            String postcode = patientPostcode.getText();
            String cellphone = patientCellphone.getText();
            String geschlechtId = null;

            if (patientMale.isSelected()) {
                geschlechtId = "m";
            } else if (patientFemale.isSelected()) {
                geschlechtId = "w";
            } else if (patientDiv.isSelected()) {
                geschlechtId = "d";
            }

            if (geschlechtId == null) {
                throw new IllegalArgumentException("Invalid gender selection.");
            }
            // create a new row in the Dataset with the saved vlues
            PatientRecord newPatient = context.newRecord(Patient.PATIENT);
            newPatient.setVorname(firstname);
            newPatient.setNachname(lastname);
            newPatient.setGeburtsdatum(birthdate);
            newPatient.setStadt(birthplace);
            newPatient.setStrasse(street);
            newPatient.setPlz(postcode);
            newPatient.setTelefon(cellphone);
            newPatient.setGeschlecht(geschlechtId);
            // static value herer
            newPatient.setErstellername(101040);
            // store the row in the database
            newPatient.store();
            System.out.println("Patient created successfully.");
            // Close the stage
            Stage stage = (Stage) patientFirstname.getScene().getWindow();
            stage.close();
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error creating patient.");
        }
    }

    /**
     * the  rest of the methodes is needs to be adjusted later as well. For now only focus on creating
     */
    @FXML
    private void readPatients() {
        System.out.println("Reading patients...");

        try {
            List<PatientRecord> patients = context.selectFrom(Patient.PATIENT).fetchInto(PatientRecord.class);
            for (PatientRecord patient : patients) {
                System.out.println("Patient ID: " + patient.getPatientenId() + ", Name: " + patient.getVorname() + " " + patient.getNachname());
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error reading patients.");
        }
    }

    @FXML
    private void updatePatient(int patientId, String newFirstname) {
        System.out.println("Updating patient...");

        try {
            PatientRecord patient = context.fetchOne(Patient.PATIENT, Patient.PATIENT.PATIENTEN_ID.eq(patientId));
            if (patient != null) {
                patient.setVorname(newFirstname);
                patient.store();
                System.out.println("Patient updated successfully.");
            } else {
                System.out.println("Patient not found.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error updating patient.");
        }
    }

    @FXML
    private void deletePatient(int patientId) {
        System.out.println("Deleting patient...");

        try {
            int rowsDeleted = context.deleteFrom(Patient.PATIENT)
                    .where(Patient.PATIENT.PATIENTEN_ID.eq(patientId))
                    .execute();
            if (rowsDeleted > 0) {
                System.out.println("Patient deleted successfully.");
            } else {
                System.out.println("Patient not found.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error deleting patient.");
        }
    }
}

