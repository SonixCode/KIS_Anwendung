package controller.admission;

import controller.DatabaseConnection;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import model.db.jooq.tables.*;
import model.db.jooq.tables.records.FallRecord;
import model.db.jooq.tables.records.PatientRecord;
import org.jooq.DSLContext;
import static org.jooq.impl.DSL.max;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Controller for managing case data in the application.
 * This controller handles interactions for creating, reading, updating, and deleting case records.
 */
public class CaseController {

    @FXML
    private TextField caseFallId;
    @FXML
    private ComboBox<Integer> casePatientenId;
    @FXML
    private DatePicker caseAufnahmedatum;
    @FXML
    private DatePicker caseEntlassungsdatum;
    @FXML
    private ComboBox<String> caseStation;
    @FXML
    private ComboBox<Integer> caseErstellername;
    @FXML
    private DatePicker caseErstellungsdatum;
    @FXML
    private ComboBox<Integer> caseNutzer;
    @FXML
    private DatePicker caseAenderungsdatum;
    @FXML
    private TextField caseGeaendert;
    @FXML
    private TextField caseStorniert;

    private Integer patientId;
    private Integer caseId;

    private DSLContext context;


    public CaseController(int patientId, DSLContext context) {
        this.patientId = patientId;
    }

    /**
     * this one for editing the case
     * @param caseId clicked case to edit in the overview Table
     */
    public CaseController(Integer caseId) {
        this.caseId = caseId;
    }
    public CaseController(DSLContext context) {}

    /**
     * Initializes the controller. Loads data into the ComboBox fields.
     */
    @FXML
    public void initialize() {
        System.out.println("Initialize Case-Tab!");

        try {
            context = DatabaseConnection.getInstance().getContext();
            loadNextFallID();
            //loadFallIDs();
            loadPatientenIDs();
            loadStations();
            loadErstellername();
            loadNutzer();
            // if we have a given ID that means we want to edit the case.
            if (caseId != null){
                loadCaseDetails();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Failed to connect to database");
        }
    }
    /**
     * Loads the next available case ID and places it in the input field.
     */
    private void loadNextFallID() {
        try {
            Integer maxFallId = context.select(max(Fall.FALL.FALL_ID))
                    .from(Fall.FALL)
                    .fetchOneInto(Integer.class);

            int nextFallId = (maxFallId != null) ? maxFallId + 1 : 1;

            caseFallId.setText(String.valueOf(nextFallId));
            System.out.println("Next Fall_ID: " + nextFallId);
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to load next Fall_ID.");
        }
    }

    /*private void loadFallIDs() {
        try {
            // Lade alle Fälle aus der Fall-Tabelle
            List<FallRecord> fallRecords = context.selectFrom(Fall.FALL).fetchInto(FallRecord.class);

            // Füge die Fall-IDs der ComboBox hinzu
            for (FallRecord fallRecord : fallRecords) {
                caseFallId.getItems().add(fallRecord.getFallId());
            }
            System.out.println("Fall IDs loaded successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to load Fall IDs.");
        }
    }*/
    /**
     * Loads patient IDs into the `casePatientenId` ComboBox.
     */
    private void loadPatientenIDs() {
        try {
            List<Integer> patientenIds = context.select(Patient.PATIENT.PATIENTEN_ID)
                    .from(Patient.PATIENT)
                    .fetchInto(Integer.class);
            casePatientenId.getItems().addAll(patientenIds);
            System.out.println("Patient IDs loaded successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to load Patient IDs.");
        }
    }

    /**
     * Loads available stations into the `caseStation` ComboBox.
     */
    private void loadStations() {
        try {
            List<String> stationList = context.select(StammdatenStation.STAMMDATEN_STATION.STATION)
                    .from(StammdatenStation.STAMMDATEN_STATION)
                    .fetchInto(String.class);
            caseStation.getItems().addAll(stationList);
            System.out.println("Stations loaded successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to load stations.");
        }
    }

    /**
     * Loads personnel IDs into the `caseErstellername` ComboBox.
     */
    private void loadErstellername() {
        try {
            List<Integer> personalIdList = context.select(StammdatenPersonal.STAMMDATEN_PERSONAL.PERSONAL_ID)
                    .from(StammdatenPersonal.STAMMDATEN_PERSONAL)
                    .fetchInto(Integer.class);
            caseErstellername.getItems().addAll(personalIdList);
            System.out.println("Personal IDs loaded successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to load Personal IDs.");
        }
    }

    /**
     * Loads personnel IDs into the `caseNutzer` ComboBox.
     */
    private void loadNutzer() {
        try {
            List<Integer> personalIdList = context.select(StammdatenPersonal.STAMMDATEN_PERSONAL.PERSONAL_ID)
                    .from(StammdatenPersonal.STAMMDATEN_PERSONAL)
                    .fetchInto(Integer.class);
            caseNutzer.getItems().addAll(personalIdList);
            System.out.println("Personal IDs loaded successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to load Personal IDs.");
        }
    }

    /**
     * Extracts an integer value from a TextField. Returns null if the value is invalid.
     *
     * @param textField The TextField to read from.
     * @return The extracted integer or null.
     */
    private Integer getIntegerFromTextField(TextField textField) {
        try {
            return Integer.parseInt(textField.getText());
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
            return null;
        }
    }

    /**
     * Clears all input fields in the GUI.
     */
    private void clearFields() {
        caseFallId.clear();
        caseGeaendert.clear();
        caseStorniert.clear();
        casePatientenId.setValue(null);
        caseStation.setValue(null);
        caseErstellername.setValue(null);
        caseNutzer.setValue(null);
        caseAufnahmedatum.setValue(null);
        caseEntlassungsdatum.setValue(null);
        caseErstellungsdatum.setValue(null);
        caseAenderungsdatum.setValue(null);
    }

    /**
     * Called when the "Save" button is clicked. Creates a new case and clears the input fields.
     *
     * @param actionEvent The ActionEvent triggered by the button.
     */
    public void saveCaseDetails(ActionEvent actionEvent) {
        createCase();
        clearFields();
    }

    /**
     * Creates a new case record in the database.
     */
    @FXML
    public void createCase() {

        if(caseId == null){ // if we don´t have a case create one

        try {
            System.out.println("Creating cases...");
            String fallid = caseFallId.getText();
            Integer patientenid = casePatientenId.getValue();
            LocalDateTime aufnahmedatum = LocalDateTime.now();
            //LocalDateTime aufnahmedatum = caseAufnahmedatum.getValue().atTime(14, 30);
            LocalDateTime entlassungsdatum = LocalDateTime.now();
            //LocalDateTime entlassungsdatum = caseEntlassungsdatum.getValue().atTime(15, 30);
            String station = caseStation.getValue();
            Integer erstellername = caseErstellername.getValue();
            LocalDateTime erstellungsdatum = LocalDateTime.now();
            //LocalDateTime erstellungsdatum = caseEntlassungsdatum.getValue().atTime(15, 30);
            Integer nutzer = caseNutzer.getValue();
            LocalDateTime aenderungsdatum = LocalDateTime.now();
            //LocalDateTime aenderungsdatum = caseAenderungsdatum.getValue().atTime(15, 30);
            Byte geaendert = getByteFromTextField(caseGeaendert, (byte) 0);
            Byte storniert = getByteFromTextField(caseStorniert, (byte) 0);

            /*if (fallid == null || patientenid == null || aufnahmedatum == null || erstellername == null) {
                System.out.println("Required fields are missing.");
                return;
            }*/

            FallRecord newFall = context.newRecord(Fall.FALL);
            newFall.setFallId(Integer.valueOf(fallid));
            newFall.setPatientenId(patientenid);
            newFall.setAufnahmedatum(aufnahmedatum);
            newFall.setEntlassungsdatum(entlassungsdatum);
            newFall.setStation(station);
            newFall.setErstellername(erstellername);
            newFall.setErstellungsdatum(erstellungsdatum);
            newFall.setNutzer(nutzer);
            newFall.setAenderungsdatum(aenderungsdatum);
            newFall.setGeaendert(geaendert);
            newFall.setStorniert(storniert);

            newFall.store();
            System.out.println("New case record created successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to create new case record.");
        }
        }
        else{
            saveCaseChanges();
        }
    }

    private void loadCaseDetails() {
        try {
            // Fetch the case record from the database using the caseID
            FallRecord caseRecord = context.selectFrom(Fall.FALL)
                    .where(Fall.FALL.FALL_ID.eq(caseId))
                    .fetchOne();

            if (caseRecord != null) {
                // Populate the TextField and ComboBox with case data
                caseFallId.setText(String.valueOf(caseRecord.getFallId()));
                casePatientenId.setValue(caseRecord.getPatientenId());

                if (caseRecord.getAufnahmedatum() != null) {
                    caseAufnahmedatum.setValue(caseRecord.getAufnahmedatum().toLocalDate());
                }
                if (caseRecord.getEntlassungsdatum() != null) {
                    caseEntlassungsdatum.setValue(caseRecord.getEntlassungsdatum().toLocalDate());
                }

                caseStation.setValue(caseRecord.getStation());
                caseErstellername.setValue(caseRecord.getErstellername());
                if (caseRecord.getErstellungsdatum() != null) {
                    caseErstellungsdatum.setValue(caseRecord.getErstellungsdatum().toLocalDate());
                }

                caseNutzer.setValue(caseRecord.getNutzer());
                if (caseRecord.getAenderungsdatum() != null) {
                    caseAenderungsdatum.setValue(caseRecord.getAenderungsdatum().toLocalDate());
                }

                caseGeaendert.setText(caseRecord.getGeaendert() != null ? caseRecord.getGeaendert().toString() : "");
                caseStorniert.setText(caseRecord.getStorniert() != null ? caseRecord.getStorniert().toString() : "");

                System.out.println("Case details loaded successfully for Case ID: " + caseId);
            } else {
                System.out.println("No data found for Case ID: " + caseId);
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error loading case details for Case ID: " + caseId);
        }
    }

        private void saveCaseChanges() {
            System.out.println("Saving changes for Case ID: " + caseId);
            try {
                // Fetch the existing case record
                FallRecord caseRecord = context.selectFrom(Fall.FALL)
                        .where(Fall.FALL.FALL_ID.eq(caseId))
                        .fetchOne();

                if (caseRecord != null) {
                    // Update the case record with values from the UI
                    caseRecord.setPatientenId(casePatientenId.getValue());
                    if (caseAufnahmedatum.getValue() != null) {
                        caseRecord.setAufnahmedatum(caseAufnahmedatum.getValue().atStartOfDay());
                    }
                    if (caseEntlassungsdatum.getValue() != null) {
                        caseRecord.setEntlassungsdatum(caseEntlassungsdatum.getValue().atStartOfDay());
                    }
                    caseRecord.setStation(caseStation.getValue());
                    caseRecord.setErstellername(caseErstellername.getValue());
                    if (caseErstellungsdatum.getValue() != null) {
                        caseRecord.setErstellungsdatum(caseErstellungsdatum.getValue().atStartOfDay());
                    }
                    caseRecord.setNutzer(caseNutzer.getValue());
                    if (caseAenderungsdatum.getValue() != null) {
                        caseRecord.setAenderungsdatum(caseAenderungsdatum.getValue().atStartOfDay());
                    }
                    caseRecord.setGeaendert(caseGeaendert.getText() != null && !caseGeaendert.getText().isEmpty() ?
                            Byte.valueOf(caseGeaendert.getText()) : null);
                    caseRecord.setStorniert(caseStorniert.getText() != null && !caseStorniert.getText().isEmpty() ?
                            Byte.valueOf(caseStorniert.getText()) : null);

                    // Store the changes in the database
                    caseRecord.store();
                    // Close the stage
                    Stage stage = (Stage) caseFallId.getScene().getWindow();
                    stage.close();
                    System.out.println("Patient data updated successfully.");

                    System.out.println("Case changes saved successfully for Case ID: " + caseId);
                } else {
                    System.out.println("No case record found for Case ID: " + caseId);
                }
            } catch (Exception e) {
                e.printStackTrace();
                System.out.println("Error saving case changes for Case ID: " + caseId);
            }
        }



    /**
     * Extracts a Byte value from a TextField. Returns a default value if invalid.
     *
     * @param textField    The TextField to read from.
     * @param defaultValue The default value to return if the field is empty or invalid.
     * @return The Byte value or the default value.
     */
    private Byte getByteFromTextField(TextField textField, Byte defaultValue) {
        try {
            String text = textField.getText();
            if (text == null || text.trim().isEmpty()) {
                return defaultValue;
            }
            return Byte.valueOf(text);
        } catch (NumberFormatException e) {
            System.out.println("Invalid number format for field: " + textField.getId());
            return defaultValue;
        }
    }

}
