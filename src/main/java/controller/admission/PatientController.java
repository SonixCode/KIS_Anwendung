package controller.admission;

import controller.DatabaseConnection;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.stage.Stage;
import model.db.jooq.tables.Patient;
import model.db.jooq.tables.records.PatientRecord;
import org.jooq.DSLContext;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;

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

    private Integer patientId;
    private AdmissionController admissionController;


    // Database connection details
    private static final String DB_URL = "jdbc:mariadb://dbstudents01.imi.uni-luebeck.de:3306/pmiw24ops_v01";
    private static final String DB_USER = "pmiw24ops";
    private static final String DB_PASSWORD = "]LGK)EnlV9vKzd63";

    private DSLContext context;




    public PatientController(int patientId, AdmissionController admissionController) {
        this.patientId = patientId;
        this.admissionController = admissionController;

        try {
            // Access the database connection (Singleton)
            context = DatabaseConnection.getInstance().getContext();
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Failed to connect to database.");
        }
    }
    public PatientController() {

    }

    /**
     * This Method get compiled before the class [objects] is compiled. It establishs the connection to the database before compiling the class
     */
    @FXML
    private void initialize() {
        System.out.println("Initializing PatientController...");
        try {
            // Access the database connection
            context = DatabaseConnection.getInstance().getContext();

            // Load patient details after FXML components are initialized
            if (patientId != null) {
                loadPatientDetails();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Failed to connect to database.");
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
        if (patientId == null) { // wenn eine PatId nicht vorhanden ist --> erstellen neues Record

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
        else {
            savePatientChanges(); // save changes if only data edited
            Stage stage = (Stage) patientFirstname.getScene().getWindow();
            stage.close();
        }
    }

    /**
     * the  rest of the methodes is needs to be adjusted later as well. For now only focus on creating
     */


    private void loadPatientDetails() {
        try {
            // Fetch the patient's details from the database
            PatientRecord patientRecord = context.selectFrom(Patient.PATIENT)
                    .where(Patient.PATIENT.PATIENTEN_ID.eq(patientId))
                    .fetchOne();

            if (patientRecord != null) {
                // Populate the fields with the patient's data
                patientFirstname.setText(patientRecord.getVorname());
                patientLastname.setText(patientRecord.getNachname());
                if (patientRecord.getGeburtsdatum() != null) {
                    patientBirthdate.setValue(patientRecord.getGeburtsdatum());
                }
                patientBirthplace.setText(patientRecord.getLand());

                // Set gender
                if ("w".equals(patientRecord.getGeschlecht())) {
                    patientFemale.setSelected(true);
                } else if ("m".equals(patientRecord.getGeschlecht())) {
                    patientMale.setSelected(true);
                } else if ("d".equals(patientRecord.getGeschlecht())) {
                    patientDiv.setSelected(true);
                }

                patientStreet.setText(patientRecord.getStrasse());
                patientPostcode.setText(patientRecord.getPlz());
                patientCellphone.setText(patientRecord.getTelefon());
                insuranceNumber.setText(patientRecord.getKrankenversichertennr());
                patientCity.setText(patientRecord.getStadt());
                patientCountry.setText(patientRecord.getLand());
                user.setText(patientRecord.getNutzer() != null ? patientRecord.getNutzer().toString() : "");
                creatorName.setText(patientRecord.getErstellername() != null ? patientRecord.getErstellername().toString() : "");
                creationDate.setText(patientRecord.getErstellungsdatum() != null ? patientRecord.getErstellungsdatum().toString() : "");
                Hints.setText(patientRecord.getHinweise());
                System.out.println("Patient data loaded successfully.");
            } else {
                System.out.println("Patient not found in the database.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error loading patient details.");
        }
    }
    @FXML
    private void savePatientChanges() {
        System.out.println("Saving patient changes...");
        try {
            // Fetch the existing patient record
            PatientRecord patientRecord = context.selectFrom(Patient.PATIENT)
                    .where(Patient.PATIENT.PATIENTEN_ID.eq(patientId))
                    .fetchOne();

            if (patientRecord != null && patientId != null) {
                // Update the patient record with new values from the input fields
                patientRecord.setVorname(patientFirstname.getText());
                patientRecord.setNachname(patientLastname.getText());
                if (patientBirthdate.getValue() != null) {
                    patientRecord.setGeburtsdatum(patientBirthdate.getValue());
                }
                patientRecord.setLand(patientBirthplace.getText());

                // Update gender
                if (patientFemale.isSelected()) {
                    patientRecord.setGeschlecht("w");
                } else if (patientMale.isSelected()) {
                    patientRecord.setGeschlecht("m");
                } else if (patientDiv.isSelected()) {
                    patientRecord.setGeschlecht("d");
                }

                patientRecord.setStrasse(patientStreet.getText());
                patientRecord.setPlz(patientPostcode.getText());
                patientRecord.setTelefon(patientCellphone.getText());
                patientRecord.setKrankenversichertennr(insuranceNumber.getText());
                patientRecord.setStadt(patientCity.getText());
                patientRecord.setLand(patientCountry.getText());
                patientRecord.setNutzer(user.getText() != null && !user.getText().isEmpty() ? Integer.valueOf(user.getText()) : null);
                patientRecord.setErstellername(creatorName.getText() != null && !creatorName.getText().isEmpty() ? Integer.valueOf(creatorName.getText()) : null);
                patientRecord.setErstellungsdatum(creationDate.getText() != null && !creationDate.getText().isEmpty() ? java.time.LocalDateTime.parse(creationDate.getText()) : null);
                patientRecord.setHinweise(Hints.getText());

                // Save the changes to the database
                patientRecord.store();
                //update the GUI
                admissionController.loadPatients();
                // TODO:update the gui with the loadpatient method from the AdmissionController
                // Close the stage
                Stage stage = (Stage) patientFirstname.getScene().getWindow();
                stage.close();
                System.out.println("Patient data updated successfully.");
            } else {
                System.out.println("Patient not found in the database.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error saving patient changes.");
        }
    }

}

