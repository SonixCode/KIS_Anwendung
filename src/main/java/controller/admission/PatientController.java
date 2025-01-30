package controller.admission;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import model.db.jooq.tables.Patient;
import model.db.jooq.tables.records.PatientRecord;
import org.jooq.DSLContext;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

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

    private ToggleGroup genderGroup;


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

        genderGroup = new ToggleGroup();
        patientDiv.setToggleGroup(genderGroup);
        patientFemale.setToggleGroup(genderGroup);
        patientMale.setToggleGroup(genderGroup);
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
     * create a new patient record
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
                // create a new row in the Dataset with the saved values
                PatientRecord newPatient = context.newRecord(Patient.PATIENT);
                newPatient.setVorname(firstname);
                newPatient.setNachname(lastname);
                newPatient.setGeburtsdatum(birthdate);
                newPatient.setStadt(birthplace);
                newPatient.setStrasse(street);
                newPatient.setPlz(postcode);
                newPatient.setTelefon(cellphone);
                newPatient.setGeschlecht(geschlechtId);
                // static value here
                newPatient.setErstellername(userID);
                newPatient.setErstellungsdatum(LocalDateTime.now());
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
                patId.setText(patientRecord.getPatientenId().toString());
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
     *  save the changes made after editing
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
                patientRecord.setErstellername(creatorName.getText() != null && !creatorName.getText().isEmpty() ? Integer.valueOf(creatorName.getText()) : null);
                patientRecord.setErstellungsdatum(creationDate.getText() != null && !creationDate.getText().isEmpty() ? LocalDateTime.parse(creationDate.getText()) : null);
                patientRecord.setNutzer(userID);
                patientRecord.setAenderungsdatum(LocalDateTime.now());
                patientRecord.setHinweise(Hints.getText());

                // Save the changes to the database
                patientRecord.store();
                //update the GUI
                admissionController.loadPatients();
                admissionController.updateOverview(0);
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

