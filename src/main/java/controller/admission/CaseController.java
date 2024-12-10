package controller.admission;

import controller.DatabaseConnection;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import model.db.jooq.tables.*;
import model.db.jooq.tables.records.FallRecord;
import org.jooq.DSLContext;
import util.DateTimeSelector;
import static org.jooq.impl.DSL.max;
import java.sql.SQLException;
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
    private TextField casePatientenId;
    @FXML
    private DateTimeSelector caseAufnahmedatum;

    @FXML
    private DateTimeSelector caseEntlassungsdatum;
    @FXML
    private ComboBox<String> caseStation;
    @FXML
    private ComboBox<Integer> caseErstellername;

    @FXML
    private DateTimeSelector caseErstellungsdatum;
    @FXML
    private ComboBox<Integer> caseNutzer;
    @FXML
    private DateTimeSelector caseAenderungsdatum;


    private Integer patientId;
    private Integer caseId;

    private DSLContext context;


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
    public CaseController(Integer caseId) {
        this.caseId = caseId;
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
        caseFallId.setEditable(false);
        casePatientenId.setEditable(false);

        try {
            context = DatabaseConnection.getInstance().getContext();

            // Load patient details if patientId is provided
            if (patientId != null) {
                loadPatientDetails(patientId);
            } else {
                System.out.println("Warning: patientId is null. Patient details will not be loaded.");
            }

            loadNextFallID();
            loadStations();
            loadErstellername();
            loadNutzer();

            // Load case details if caseId is provided (for editing)
            if (caseId != null) {
                loadCaseDetails();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Failed to connect to database");
        }
    }


    /**
     * Fetches and displays patient details (ID, first name, and last name) in the `casePatientenId` field.
     *
     * @param patientId The ID of the patient.
     */
    private void loadPatientDetails(int patientId) {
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
     * Called when the "Save" button is clicked. Creates a new case and clears the input fields.

     */
    public void saveCaseDetails() {
        createCase();
    }

    /**
     * Creates a new case record in the database.
     */
    @FXML
    public void createCase() {

        if (caseId == null) { // if we don´t have a case create one

            try {
                System.out.println("Creating cases...");
                String fallid = caseFallId.getText();
                Integer patientenid = patientId;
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


                newFall.store();
                Stage stage = (Stage) caseFallId.getScene().getWindow();
                stage.close();

                System.out.println("New case record created successfully.");
            } catch (Exception e) {
                e.printStackTrace();
                System.out.println("Failed to create new case record.");
            }
        } else {
            saveCaseChanges();
        }
    }

    /**
     * Loads the details of the case associated with the given case ID from the database.
     * Populates the UI fields (TextFields and ComboBoxes) with the data retrieved from the database.
     */
    private void loadCaseDetails() {
        try {
            // Fetch the case record from the database using the caseID
            FallRecord caseRecord = context.selectFrom(Fall.FALL)
                    .where(Fall.FALL.FALL_ID.eq(caseId))
                    .fetchOne();

            if (caseRecord != null) {
                // Populate the TextField and ComboBox with case data
                caseFallId.setText(String.valueOf(caseRecord.getFallId()));
                casePatientenId.setText(caseRecord.getPatientenId().toString());

                if (caseRecord.getAufnahmedatum() != null) {
                    caseAufnahmedatum.setLocalDateTime(caseRecord.getAufnahmedatum().toLocalDate().atStartOfDay());
                }
                if (caseRecord.getEntlassungsdatum() != null) {
                    caseEntlassungsdatum.setLocalDateTime(caseRecord.getEntlassungsdatum().toLocalDate().atStartOfDay());
                }

                caseStation.setValue(caseRecord.getStation());
                caseErstellername.setValue(caseRecord.getErstellername());
                if (caseRecord.getErstellungsdatum() != null) {
                    caseErstellungsdatum.setLocalDateTime(caseRecord.getErstellungsdatum().toLocalDate().atStartOfDay());
                }

                caseNutzer.setValue(caseRecord.getNutzer());
                if (caseRecord.getAenderungsdatum() != null) {
                    caseAenderungsdatum.setLocalDateTime(caseRecord.getAenderungsdatum().toLocalDate().atStartOfDay());
                }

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
    private void saveCaseChanges() {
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
                caseRecord.setErstellername(caseErstellername.getValue());
                if (caseErstellungsdatum.getLocalDateTime() != null) {
                    caseRecord.setErstellungsdatum(caseErstellungsdatum.getLocalDateTime());
                }
                caseRecord.setNutzer(caseNutzer.getValue());
                if (caseAenderungsdatum.getLocalDateTime() != null) {
                    caseRecord.setAenderungsdatum(caseAenderungsdatum.getLocalDateTime());
                }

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