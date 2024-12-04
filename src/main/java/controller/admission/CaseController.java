package controller.admission;

import controller.DatabaseConnection;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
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

    private DSLContext context;

    /**
     * Constructor that initializes the controller with a patient ID.
     *
     * @param patientId The ID of the patient.
     */
    public CaseController(int patientId) {
        this.patientId = patientId;
    }

    /**
     * Default constructor.
     */
    public CaseController() {
    }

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
        System.out.println("Creating cases...");
        try {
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

    /**
     * Reads and prints all case records from the database.
     */
    @FXML
    public void readCase() {
        System.out.println("Reading cases...");
        try {
            List<FallRecord> fall = context.selectFrom(Fall.FALL).fetchInto(FallRecord.class);
            for (FallRecord FallRecord : fall) {
                System.out.println("Case ID: " + FallRecord.getFallId() +
                        ", Geaendert: " + FallRecord.getGeaendert() +
                        ", Storniert: " + FallRecord.getStorniert());
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error reading cases.");
        }
    }

    /**
     * Updates an existing case record in the database by its ID.
     *
     * @param fallId        The ID of the case to update.
     * @param newGeaendert  The new value for the "Geaendert" field.
     * @param newStorniert  The new value for the "Storniert" field.
     */
    @FXML
    public void updateCase(int fallId, byte newGeaendert, byte newStorniert) {
        System.out.println("Updating cases...");
        try {
            FallRecord fall = context.fetchOne(Fall.FALL, Fall.FALL.FALL_ID.eq(fallId));
            if (fall != null) {
                fall.setGeaendert(newGeaendert);
                fall.setStorniert(newStorniert);
                fall.store();
                System.out.println("Case updated successfully.");
            } else {
                System.out.println("Case not found.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error updating case.");
        }
    }

    /**
     * Deletes an existing case record from the database.
     *
     * @param fallid The ID of the case to delete.
     */
    @FXML
    public void deleteCase(int fallid) {
        System.out.println("Deleting cases...");
        try {
            int rowsDeleted = context.deleteFrom(Fall.FALL)
                    .where(Fall.FALL.FALL_ID.eq(fallid))
                    .execute();
            if (rowsDeleted > 0) {
                System.out.println("Case deleted successfully.");
            } else {
                System.out.println("Case not found.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error deleting case.");
        }
    }
}
