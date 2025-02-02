package controller.admission;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import model.db.jooq.tables.Patient;
import model.db.jooq.tables.StammdatenGeschlecht;
import model.db.jooq.tables.StammdatenLand;
import model.db.jooq.tables.records.PatientRecord;
import org.jooq.DSLContext;
import util.DBComboBox;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static controller.LoginController.userID;
import static org.jooq.impl.DSL.max;

public class PatientController {

    @FXML
    private Label patId;

    @FXML
    private TextField Hints;

    @FXML
    private Label changeUser;

    @FXML
    private Label changeDate;

    @FXML
    private Label creatorName;

    @FXML
    private Label creationDate;

    @FXML
    private GridPane gridPane;

    @FXML
    private TextField insuranceNumber;

    @FXML
    private DatePicker patientBirthdate;

    @FXML
    private TextField patientCellphone;

    @FXML
    private TextField patientCity;

    @FXML
    private ComboBox<String> patientCountry;
    @FXML
    private TextField patientBirthplace;

    @FXML
    private ComboBox<String> genderComboBox;

    @FXML
    private TextField patientFirstname;

    @FXML
    private TextField patientLastname;

    @FXML
    private TextField patientPostcode;

    @FXML
    private TextField patientStreet;


    private AdmissionController admissionController;
    private Integer patientId;
    private final DSLContext context;


    /**
     * Constructor for editing patient´s data
     * @param patientId pat id
     * @param admissionController instance of admissionController to reload the window after changes
     * @param context same connection
     */
    public PatientController(int patientId, AdmissionController admissionController, DSLContext context) {
        this.patientId = patientId;
        this.admissionController = admissionController;
        this.context = context;
    }

    /**
     * to pass the connection after the log in window
     * @param context same connection
     */
    public PatientController(DSLContext context) {
        this.context = context;
    }

    /**
     * This Method get compiled before the class [objects] is compiled. It establishs the connection to the database before compiling the class
     */
    @FXML
    private void initialize() {

        loadGenderOptions();  // Load gender data from DB
        loadCountries();    // Load birthplace data from DB
        System.out.println("Initializing PatientController...");

        if (patientId != null) {
            loadPatientDetails();
        }
        else{
            loadNextPatientID();
            removeRow(15);
            removeRow(15);
            loadErstellung();
        }
    }
    /**
     * temporary remove a row from the grid
     * @param rowIndex index of the row in the grid
     */
    public void removeRow(int rowIndex) {
        gridPane.getChildren().removeIf(child -> {
            Integer row = GridPane.getRowIndex(child);
            return row != null && row == rowIndex;
        });

        for (Node child : gridPane.getChildren()) {
            Integer currentRow = GridPane.getRowIndex(child);
            if (currentRow != null && currentRow > rowIndex) {
                GridPane.setRowIndex(child, currentRow - 1);
            }
        }
    }
    /**
     * save the current time of creation
     */
    private void loadErstellung() {
        creatorName.setText(Integer.toString(userID));
        creationDate.setText(
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        );

    }
    /**
     * Loads gender options from "Stammdaten_Geschlecht" table.
     */
    private void loadGenderOptions() {
        try {
            List<String> genderList = context.select(StammdatenGeschlecht.STAMMDATEN_GESCHLECHT.GESCHLECHT_ID)
                    .from(model.db.jooq.tables.StammdatenGeschlecht.STAMMDATEN_GESCHLECHT)
                    .fetchInto(String.class);

            genderComboBox.setItems(FXCollections.observableArrayList(genderList));
            System.out.println("Genders loaded successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error loading gender options.");
        }
    }
    /**
     * Loads country list from "Stammdaten_Land" into ComboBox.
     */
    private void loadCountries() {
        try {
            List<String> countries = context.select(StammdatenLand.STAMMDATEN_LAND.LAND_ID)
                    .from(StammdatenLand.STAMMDATEN_LAND)
                    .fetchInto(String.class);

            patientCountry.setItems(FXCollections.observableArrayList(countries));
            System.out.println("Countries loaded successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error loading countries.");
        }
    }

    /**
     * load the pat id of the newly created patient
     */
    private void loadNextPatientID() {
        try {

            Integer maxPatientId = context.select(max(Patient.PATIENT.PATIENTEN_ID))
                    .from(Patient.PATIENT)
                    .fetchOneInto(Integer.class);


            int nextPatientId = (maxPatientId != null) ? maxPatientId + 1 : 1;


            patId.setText(String.valueOf(nextPatientId));
            System.out.println("Next Patient_ID: " + nextPatientId);
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to load next Patient_ID.");
        }
    }

    /**
     * Create a new patient record
     */
    @FXML
    private void createPatient() {
        if (patientId == null) {
            System.out.println("Creating patient!");
            try {
                String firstname = patientFirstname.getText();
                String lastname = patientLastname.getText();
                LocalDate birthdate = patientBirthdate.getValue();
                String birthplace = patientBirthplace.getText(); // Manual input
                String country = patientCountry.getValue(); // Selected from ComboBox
                String street = patientStreet.getText();
                String postcode = patientPostcode.getText();
                String cellphone = patientCellphone.getText();
                String gender = genderComboBox.getValue(); // Selected from ComboBox

                // Create a new patient record
                PatientRecord newPatient = context.newRecord(Patient.PATIENT);
                newPatient.setVorname(firstname);
                newPatient.setNachname(lastname);
                newPatient.setGeburtsdatum(birthdate);
                newPatient.setStadt(birthplace);
                newPatient.setLand(country);
                newPatient.setStrasse(street);
                newPatient.setPlz(postcode);
                newPatient.setTelefon(cellphone);
                newPatient.setGeschlecht(gender);
                newPatient.setErstellername(userID);
                newPatient.setErstellungsdatum(LocalDateTime.now());
                newPatient.store();
                System.out.println("Patient created successfully.");

                Stage stage = (Stage) patientFirstname.getScene().getWindow();
                stage.close();
            } catch (Exception e) {
                e.printStackTrace();
                System.out.println("Error creating patient.");
            }
        } else {
            savePatientChanges();
            Stage stage = (Stage) patientFirstname.getScene().getWindow();
            stage.close();
        }
    }

    /**
     * Load patient details into the form
     */
    private void loadPatientDetails() {
        try {
            PatientRecord patientRecord = context.selectFrom(Patient.PATIENT)
                    .where(Patient.PATIENT.PATIENTEN_ID.eq(patientId))
                    .fetchOne();

            if (patientRecord != null) {
                patId.setText(patientRecord.getPatientenId().toString());

                patientFirstname.setText(patientRecord.getVorname());
                patientLastname.setText(patientRecord.getNachname());
                if (patientRecord.getGeburtsdatum() != null) {
                    patientBirthdate.setValue(patientRecord.getGeburtsdatum());
                }

                patientBirthplace.setText(patientRecord.getStadt());
                patientCountry.setValue(patientRecord.getLand());
                genderComboBox.setValue(patientRecord.getGeschlecht());

                patientStreet.setText(patientRecord.getStrasse());
                patientPostcode.setText(patientRecord.getPlz());
                patientCellphone.setText(patientRecord.getTelefon());
                insuranceNumber.setText(patientRecord.getKrankenversichertennr());
                patientCity.setText(patientRecord.getStadt());

                creatorName.setText(patientRecord.getErstellername() != null ? patientRecord.getErstellername().toString() : "");
                creationDate.setText(patientRecord.getErstellungsdatum() != null ? patientRecord.getErstellungsdatum().toString() : "");
                changeUser.setText(Integer.toString(userID));
                changeDate.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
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

    /**
     * Save changes made to the patient details
     */
    @FXML
    private void savePatientChanges() {
        System.out.println("Saving patient changes...");
        try {
            // Fetch the existing patient record
            PatientRecord patientRecord = context.selectFrom(Patient.PATIENT)
                    .where(Patient.PATIENT.PATIENTEN_ID.eq(patientId))
                    .fetchOne();

            if (patientRecord != null && patientId != null) {
                // Update the patient record with new values
                patientRecord.setVorname(patientFirstname.getText());
                patientRecord.setNachname(patientLastname.getText());
                if (patientBirthdate.getValue() != null) {
                    patientRecord.setGeburtsdatum(patientBirthdate.getValue());
                }

                patientRecord.setStadt(patientBirthplace.getText()); // Save birthplace from TextField
                patientRecord.setLand(patientCountry.getValue()); // Save country from ComboBox
                patientRecord.setGeschlecht(genderComboBox.getValue());

                patientRecord.setStrasse(patientStreet.getText());
                patientRecord.setPlz(patientPostcode.getText());
                patientRecord.setTelefon(patientCellphone.getText());
                patientRecord.setKrankenversichertennr(insuranceNumber.getText());
                patientRecord.setStadt(patientCity.getText());

                patientRecord.setErstellername(creatorName.getText() != null && !creatorName.getText().isEmpty() ? Integer.valueOf(creatorName.getText()) : null);
                patientRecord.setErstellungsdatum(creationDate.getText() != null && !creationDate.getText().isEmpty() ? LocalDateTime.parse(creationDate.getText()) : null);
                patientRecord.setNutzer(userID);
                patientRecord.setAenderungsdatum(LocalDateTime.now());
                patientRecord.setHinweise(Hints.getText());

                // Store updated record
                patientRecord.store();

                // Update GUI
                admissionController.loadPatients();
                admissionController.updateOverview(0);

                // Close the window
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

