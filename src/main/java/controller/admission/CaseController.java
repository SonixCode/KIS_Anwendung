package controller.admission;

import controller.overview.cases.CaseOverviewController;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import model.db.jooq.tables.*;
import model.db.jooq.tables.records.FallRecord;
import org.jooq.DSLContext;
import util.DateTimeSelector;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static controller.LoginController.userID;
import static org.jooq.impl.DSL.max;

/**
 * Controller for managing case data in the application.
 * This controller handles interactions for creating, reading, updating, and deleting case records.
 */
public class CaseController {

    @FXML
    private DateTimeSelector caseAufnahmedatum;

    @FXML
    private DateTimeSelector caseEntlassungsdatum;

    @FXML
    private Label caseErstellerID;

    @FXML
    private Label caseErstellungsdatum;

    @FXML
    private Label caseNutzer;

    @FXML
    private Label caseAenderungsdatum;

    @FXML
    private Label caseFallId;

    @FXML
    private Label casePatientenId;

    @FXML
    private ComboBox<String> caseStation;

    @FXML
    private ComboBox<String> caseType;

    @FXML
    private GridPane gridPane;


    private Integer patientId;
    private Integer caseId;

    private DSLContext context;
    private CaseOverviewController caseOverviewController;
    private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");


    /**
     * Constructor to initialize the controller with a patient ID and database context.
     *
     * @param patientId The ID of the patient.
     * @param context   The DSLContext for database interaction.
     */
    public CaseController(int patientId, DSLContext context) {

        this.patientId = patientId;
        this.context = context;
    }

    /**
     * Constructor for editing a specific case.
     *
     * @param caseId The ID of the case to edit.
     */
    public CaseController(CaseOverviewController caseOverviewController, int patientId, Integer caseId, DSLContext context) {
        this.caseId = caseId;
        this.patientId = patientId; //TODO: needed?
        this.context = context;
        this.caseOverviewController = caseOverviewController;
    }

    /**
     * Default constructor for dependency injection.
     *
     * @param context The DSLContext for database interaction.
     */
    public CaseController(DSLContext context) {
        this.context = context;
    }

    /**
     * Initializes the controller. Loads data into the ComboBox fields and handles
     * pre-filled data if a caseId or patientId is provided.
     */
    @FXML
    public void initialize() {

        System.out.println("Initialize Case-Tab!");
        // Load patient details if patientId is provided
        if (patientId != null) {
            loadPatientDetails(patientId);

            // Load case details if caseId is provided (for editing)
            if (caseId != null) {
                loadCaseDetails(caseId);
                loadAenderung();
            }
            else{
                loadNextFallID();
                loadErstellung();
                loadStations();
                removeRow(7);
                removeRow(7);
            if (patientId != null) {
                loadPatientDetails(patientId);
                loadStations();
                loadFallTypes();
                // Load case details if caseId is provided (for editing)
                if (caseId != null) {
                    loadCaseDetails(caseId);
                    loadAenderung();
                }
                else{
                    loadNextFallID();
                    loadErstellung();
                    removeRow(8);
                    removeRow(8);
                }
            } else {
                loadNextFallID();
                loadStations();
                loadFallTypes();
                loadErstellung();
                removeRow(8);
                removeRow(8);
            }
        } else {
            loadNextFallID();
            loadStations();
            loadErstellung();
            removeRow(7);
            removeRow(7);
        }

    }
    /**
     * temporary remove a row from the grid
     * @param rowIndex index of the row in the grid
     */
    public void removeRow ( int rowIndex){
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
     * Fetches and displays patient details (ID, first name, and last name) in the `casePatientenId` field.
     *
     * @param patientId The ID of the patient.
     */
    private void loadPatientDetails ( int patientId){
        try {
            // Fetch the patient details from the database
            var patientRecord = context.select(Patient.PATIENT.PATIENTEN_ID, Patient.PATIENT.VORNAME, Patient.PATIENT.NACHNAME)
                    .from(Patient.PATIENT)
                    .where(Patient.PATIENT.PATIENTEN_ID.eq(patientId))
                    .fetchOne();

            if (patientRecord != null) {
                String patientDetails = String.format("%d: %s %s",
                        patientRecord.get(Patient.PATIENT.PATIENTEN_ID),
                        patientRecord.get(Patient.PATIENT.VORNAME),
                        patientRecord.get(Patient.PATIENT.NACHNAME));
                casePatientenId.setText(patientDetails);
                System.out.println("Patient details loaded successfully.");
            } else {
                System.out.println("Patient with ID " + patientId + " not found.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to load patient details.");
        }
    }
    /**
     * Loads the next available case ID and places it in the input field.
     */
    private void loadNextFallID () {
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
    /**
     * Loads available stations into the `caseStation` ComboBox.
     */
    private void loadStations () {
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


        /*/**
         * Loads types into the statusTypeComboBox from the StammdatenTypFall table.
         */
        private void loadFallTypes() {
            try {

                List<String> types = context
                        .select(StammdatenTypFall.STAMMDATEN_TYP_FALL.STATUSTYP_ID)
                        .from(model.db.jooq.tables.StammdatenTypFall.STAMMDATEN_TYP_FALL)
                        .fetchInto(String.class);

                ObservableList<String> observableTypes = FXCollections.observableArrayList(types);
                caseType.setItems(observableTypes);

                System.out.println("Types loaded into ComboBox.");
            } catch (Exception e) {
                e.printStackTrace();
                System.out.println("Failed to load Types into ComboBox.");
            }
        }
        /**
         * Loads personnel IDs into the `caseErstellername` ComboBox.
         */
        private void loadErstellung () {
            caseErstellerID.setText(Integer.toString(userID));
            caseErstellungsdatum.setText(
                    LocalDateTime.now().format(formatter)
            );

    }

    /**
     * load user ID in case of editing
     */

    private void loadAenderung() {
        caseNutzer.setText(Integer.toString(userID));
        caseAenderungsdatum.setText(
                LocalDateTime.now().format(formatter)
        );
    }


        /**
         * Creates a new case record in the database.
         */
        @FXML
        public void saveCase() {
            System.out.println("Creating cases...");
            try {
                String fallid = caseFallId.getText(); //TODO: wenn Langeweile kann man das kürzen
                String patientText = casePatientenId.getText();
                Integer patientenid = Integer.parseInt(patientText.split(":")[0].trim());
                LocalDateTime aufnahmedatum = caseAufnahmedatum.getLocalDateTime();
                LocalDateTime entlassungsdatum = caseEntlassungsdatum.getLocalDateTime();
                String station = caseStation.getValue();
                Integer ersteller_ID = Integer.parseInt(caseErstellerID.getText());
                String type = caseType.getValue();

                // Correct parsing for erstellungsdatum
                String erstellungsdatumText = caseErstellungsdatum.getText().replace(" ", "T");
                LocalDateTime erstellungsdatum = LocalDateTime.parse(erstellungsdatumText);

                if (caseId == null) { // if we don´t have a case, create one
                    FallRecord newFall = context.newRecord(Fall.FALL);
                    newFall.setFallId(Integer.valueOf(fallid));
                    newFall.setPatientenId(patientenid);
                    newFall.setAufnahmedatum(aufnahmedatum);
                    newFall.setEntlassungsdatum(entlassungsdatum);
                    newFall.setStation(station);
                    newFall.setErstellername(ersteller_ID);
                    newFall.setErstellungsdatum(erstellungsdatum);
                    newFall.setNutzer(userID);
                    newFall.setAenderungsdatum(LocalDateTime.now());
                    newFall.setTyp(type);

                    newFall.store();
                    Stage stage = (Stage) caseFallId.getScene().getWindow();
                    stage.close();
                    System.out.println("New case record created successfully.");
                } else {
                    saveCaseChanges();
                    Stage stage = (Stage) caseFallId.getScene().getWindow();
                    stage.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
                System.out.println("Error creating case.");
            }
        }


    /**
     * Called when the "Save" button is clicked. Creates a new case and clears the input fields.

     */
    public void saveCaseDetails () {
        createCase();
    }

    /**
     * Creates a new case record in the database.
     */
    @FXML
    public void createCase() {
        System.out.println("Creating cases...");
        try {
            String fallid = caseFallId.getText();
            String patientText = casePatientenId.getText();
            Integer patientenid = Integer.parseInt(patientText.split(":")[0].trim());
            LocalDateTime aufnahmedatum = caseAufnahmedatum.getLocalDateTime();
            LocalDateTime entlassungsdatum = caseEntlassungsdatum.getLocalDateTime();
            String station = caseStation.getValue();
            Integer ersteller_ID = Integer.parseInt(caseErstellerID.getText());

            // Correct parsing for erstellungsdatum
            String erstellungsdatumText = caseErstellungsdatum.getText().replace(" ", "T");
            LocalDateTime erstellungsdatum = LocalDateTime.parse(erstellungsdatumText);

            if (caseId == null) { // if we don´t have a case, create one
                FallRecord newFall = context.newRecord(Fall.FALL);
                newFall.setFallId(Integer.valueOf(fallid));
                newFall.setPatientenId(patientenid);
                newFall.setAufnahmedatum(aufnahmedatum);
                newFall.setEntlassungsdatum(entlassungsdatum);
                newFall.setStation(station);
                newFall.setErstellername(ersteller_ID);
                newFall.setErstellungsdatum(erstellungsdatum);
                newFall.setNutzer(userID);
                newFall.setAenderungsdatum(LocalDateTime.now());

                newFall.store();
                Stage stage = (Stage) caseFallId.getScene().getWindow();
                stage.close();
                System.out.println("New case record created successfully.");
            } else {
                saveCaseChanges();
                Stage stage = (Stage) caseFallId.getScene().getWindow();
                stage.close();
                    if (caseRecord.getAufnahmedatum() != null) {
                        caseAufnahmedatum.setLocalDateTime(caseRecord.getAufnahmedatum().toLocalDate().atStartOfDay());
                    }
                    if (caseRecord.getEntlassungsdatum() != null) {
                        caseEntlassungsdatum.setLocalDateTime(caseRecord.getEntlassungsdatum().toLocalDate().atStartOfDay());
                    }
                    loadStations(); // TODO: check why null exception
                    caseStation.setValue(caseRecord.getStation());
                    caseType.setValue(caseRecord.getTyp());
                    caseErstellerID.setText(caseRecord.getErstellername().toString());
                    String formattedDate = caseRecord.getErstellungsdatum().format(formatter);
                    caseErstellungsdatum.setText(formattedDate);
                    System.out.println("Case details loaded successfully for Case ID: " + caseId);
                } else {
                    System.out.println("No data found for Case ID: " + caseId);
                }
            } catch (Exception e) {
                e.printStackTrace();
                System.out.println("Error loading case details for Case ID: " + caseId);
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error creating case.");
        }
    }


    /**
     * Loads the details of the case associated with the given case ID from the database.
     * Populates the UI fields (TextFields and ComboBoxes) with the data retrieved from the database.
     */
    private void loadCaseDetails (int caseId) {
        try {
            // Fetch the case record from the database using the caseID
            FallRecord caseRecord = context.selectFrom(Fall.FALL)
                    .where(Fall.FALL.FALL_ID.eq(caseId))
                    .fetchOne();

            if (caseRecord != null) {
                // Populate the TextField and ComboBox with case data
                caseFallId.setText(String.valueOf(caseRecord.getFallId()));

                if (caseRecord.getAufnahmedatum() != null) {
                    caseAufnahmedatum.setLocalDateTime(caseRecord.getAufnahmedatum().toLocalDate().atStartOfDay());
                }
                if (caseRecord.getEntlassungsdatum() != null) {
                    caseEntlassungsdatum.setLocalDateTime(caseRecord.getEntlassungsdatum().toLocalDate().atStartOfDay());
                }
                loadStations(); // TODO: check why null exception
                caseStation.setValue(caseRecord.getStation());

                caseErstellerID.setText(caseRecord.getErstellername().toString());
                String formattedDate = caseRecord.getErstellungsdatum().format(formatter);
                caseErstellungsdatum.setText(formattedDate);
                System.out.println("Case details loaded successfully for Case ID: " + caseId);
            } else {
                System.out.println("No data found for Case ID: " + caseId);
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error loading case details for Case ID: " + caseId);
        }
    }

    /**
     * Saves the changes made in the UI for the current case to the database.
     * Updates the database record with new values from the UI fields (TextFields and ComboBoxes).
     */
    private void saveCaseChanges () {
        System.out.println("Saving changes for Case ID: " + caseId);
        try {
            // Fetch the existing case record
            FallRecord caseRecord = context.selectFrom(Fall.FALL)
                    .where(Fall.FALL.FALL_ID.eq(caseId))
                    .fetchOne();

            if (caseRecord != null) {
                // Update the case record with values from the UI
                caseRecord.setPatientenId(patientId);
                if (caseAufnahmedatum.getLocalDateTime() != null) {
                    caseRecord.setAufnahmedatum(caseAufnahmedatum.getLocalDateTime());
                }
                if (caseEntlassungsdatum.getLocalDateTime() != null) {
                    caseRecord.setEntlassungsdatum(caseEntlassungsdatum.getLocalDateTime());
                }
                caseRecord.setStation(caseStation.getValue());
                caseRecord.setErstellername(Integer.valueOf(caseErstellerID.getText()));

                String inputErstellungsdatum = caseErstellungsdatum.getText().replace(" ", "T");
                LocalDateTime erstellungsdatum = LocalDateTime.parse(inputErstellungsdatum);
                caseRecord.setErstellungsdatum(erstellungsdatum);

                caseRecord.setNutzer(userID);
                String inputAenderungsdatum = caseAenderungsdatum.getText().replace(" ", "T");
                LocalDateTime aenderungsdatum = LocalDateTime.parse(inputAenderungsdatum);
                caseRecord.setAenderungsdatum(aenderungsdatum);

                // Store the changes in the database
                caseRecord.store();
                // Close the stage
                Stage stage = (Stage) caseFallId.getScene().getWindow();
                stage.close();
                System.out.println("Case changes saved successfully for Case ID: " + caseId);
            } else {
                System.out.println("No case record found for Case ID: " + caseId);
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error saving case changes for Case ID: " + caseId);
        }
    }
}