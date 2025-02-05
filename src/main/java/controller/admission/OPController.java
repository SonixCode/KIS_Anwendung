package controller.admission;

import controller.overview.op.OPOverviewController;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import model.db.jooq.tables.*;
import model.db.jooq.tables.records.FallRecord;
import model.db.jooq.tables.records.OperationRecord;
import org.jooq.DSLContext;
import util.DateTimeSelector;

import javax.swing.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static controller.LoginController.userID;
import static org.jooq.impl.DSL.max;

@SuppressWarnings("unused")
public class OPController /*implements EditController<POJO>*/ {


    @FXML
    private TextField Anzahl_Bauchtuecher_Beginn;

    @FXML
    private TextField Anzahl_Bauchtuecher_Ende;

    @FXML
    private DatePicker Datum;

    @FXML
    private Label creationName;

    @FXML
    private Label creationDate;

    @FXML
    private Label changeUser;

    @FXML
    private Label changeDate;

    @FXML
    private ComboBox<Integer> Fall_ID;

    @FXML
    private TextArea Hinweise;

    @FXML
    private DateTimeSelector Nachbereitungsbeginn;

    @FXML
    private DateTimeSelector Nahtzeitbeginn;

    @FXML
    private DateTimeSelector OP_Ende;

    @FXML
    private ComboBox<Integer> OP_Saal;

    @FXML
    private TextArea OP_bericht;

    @FXML
    private DateTimeSelector Schnittzeitbeginn;

    @FXML
    private ComboBox<String> Station;


    @FXML
    private DateTimeSelector Vorbereitungsbeginn;

    @FXML
    private GridPane gridPane;

    @FXML
    private Label opID;


    private final DSLContext context;
    private Integer operationID;
    private Integer patID;
    private OPOverviewController opOverviewController;
    private AdmissionController admissionController;
    private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     *
     * @param opOverviewController instance of the overviewController to upade the table after making changes
     * @param context  pass the same connection
     */
    public OPController(OPOverviewController opOverviewController, DSLContext context) {
        this.opOverviewController = opOverviewController;
        this.context = context;
    }

    /**
     * pass the op id and the pat id to preform editing
     * @param opOverviewController overview instance to update the tables after changing
     * @param operationID op id o
     * @param patID selected pat id
     * @param context same connection
     */

    public OPController(OPOverviewController opOverviewController, Integer operationID, Integer patID, DSLContext context) {
        this.opOverviewController = opOverviewController;
        this.context = context;
        this.operationID = operationID;
        this.patID = patID;
    }

    /**
     * This constructor is for creating a new op for the patient
     * @param admissionController  pass the current instance of the controller to update after changes
     * @param patID selected pat
     * @param context same connection passed
     */
    public OPController(AdmissionController admissionController, Integer patID, DSLContext context) {
        this.admissionController = admissionController;
        this.context = context;
        this.patID = patID;
    }



    /**
     Open connection to the Database
     */
    @FXML
    public void initialize() {
        if (patID != null){
            if (operationID != null){
                loadAenderung();
                loadOpDetails(operationID);
                loadPatFallIDs(patID);
                loadStations();
                loadOpSaal();
            }
            else {
                loadNextOPID();
                loadPatFallIDs(patID);
                removeRow(16);
                removeRow(16);
                loadStations();
                loadOpSaal();
                loadErstellung();
            }
        }
        else{
            removeRow(16);
            removeRow(16);
            loadNextOPID();
            loadFallIDs();
            loadStations();
            loadOpSaal();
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
     * load the op details of the given op id
     * @param opId given op id
     */

    private void loadOpDetails (int opId) {
        try {
            // Fetch the case record from the database using the caseID
            OperationRecord opRecord = context.selectFrom(Operation.OPERATION)
                    .where(Operation.OPERATION.OP_ID.eq(opId))
                    .fetchOne();
            System.out.println(opRecord);

            if (opRecord != null) {
                opID.setText(String.valueOf(opRecord.getOpId()));
                Fall_ID.setValue(opRecord.getFallId());
                Station.setValue(opRecord.getStation());
                OP_Saal.setValue(Integer.valueOf(String.valueOf(opRecord.getOpSaal())));
                Anzahl_Bauchtuecher_Beginn.setText(opRecord.getAnzahlBauchtuecherBeginn() == null ? "nicht angegeben": String.valueOf(opRecord.getAnzahlBauchtuecherBeginn()));
                Anzahl_Bauchtuecher_Ende.setText(opRecord.getAnzahlBauchtuecherEnde() == null ? "nicht angegeben": String.valueOf(opRecord.getAnzahlBauchtuecherEnde()));
                Datum.setValue(opRecord.getDatum());
                Vorbereitungsbeginn.setLocalDateTime(opRecord.getVorbereitungsbeginn());
                Schnittzeitbeginn.setLocalDateTime(opRecord.getSchnittzeitbeginn());
                Nahtzeitbeginn.setLocalDateTime(opRecord.getNahtzeitbeginn());
                Nachbereitungsbeginn.setLocalDateTime(opRecord.getNachbereitungsbeginn());
                OP_Ende.setLocalDateTime(opRecord.getOpEnde());
                OP_bericht.setText(opRecord.getOpBericht());
                Hinweise.setText(opRecord.getHinweise());
                String formattedDate = opRecord.getErstellungsdatum().format(formatter);
                creationDate.setText(formattedDate);
                creationName.setText(opRecord.getErstellername().toString());

                System.out.println("op details loaded successfully for op ID: " + opId);
            } else {
                System.out.println("No data found for op id: " + opId);
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error loading case details for op ID: " + opId);
        }
    }

    /**
     * load the new id for the new created op
     */
    private void loadNextOPID() {
        try {
            Integer maxOPId = context.select(max(Operation.OPERATION.OP_ID))
                    .from(Operation.OPERATION)
                    .fetchOneInto(Integer.class);

            int nextOPId = (maxOPId != null) ? maxOPId + 1 : 1;

            opID.setText(String.valueOf(nextOPId));
            System.out.println("Next Fall_ID: " + nextOPId);
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to load next Fall_ID.");
        }
    }

    /**
     * load the cases given the patID
     * @param patId pat which the cases are required fpr
     */
    private void loadPatFallIDs(int patId) {
        try {
            // Fetch cases for the given Patient ID (patID) from the database
            List<FallRecord> fallRecords = context.selectFrom(Fall.FALL)
                    .where(Fall.FALL.PATIENTEN_ID.eq(patID)) // Filter by Patient ID
                    .fetchInto(FallRecord.class);

            // Clear existing items in the ComboBox (optional, for refreshing purposes)
            Fall_ID.getItems().clear();

            // Add the filtered Fall IDs to the ComboBox
            for (FallRecord fallRecord : fallRecords) {
                Fall_ID.getItems().add(fallRecord.getFallId());
            }

            System.out.println("Fall IDs loaded successfully");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to load Fall IDs");
        }
    }

    /**
     * Method to load the Fall-IDs from the database for selection in the ComboBox in GUI
     */
    private void loadFallIDs() {
        try {
            // Fetch cases for the given Patient ID (patID) from the database
            List<FallRecord> fallRecords = context.selectFrom(Fall.FALL)
                    .fetchInto(FallRecord.class);

            // Add the filtered Fall IDs to the ComboBox
            if (!fallRecords.isEmpty()) {
                for (FallRecord fallRecord : fallRecords) {
                    Fall_ID.getItems().add(fallRecord.getFallId());
                }}
            else{
                JOptionPane.showMessageDialog(null, "Keine Fälle für diesen Patienten vorhanden.", "ACHTUNG", JOptionPane.INFORMATION_MESSAGE);
            }

            System.out.println("Fall IDs loaded successfully");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to load Fall IDs");
        }
    }
    /**
     * Method to load the stations from the database for selection in the ComboBox in GUI
     */
    private void loadStations() {
        try {
            List<String> stationList = context.select(StammdatenStation.STAMMDATEN_STATION.STATION).from(StammdatenStation.STAMMDATEN_STATION).fetchInto(String.class);

            for (String station : stationList) {
                Station.getItems().add(station);
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to load stations.");
        }
    }

    /**
     * load the opSaal comboBox with the data from the  Stamm table
     */
    private void loadOpSaal() {
        try {
            List<Integer> opSaalList = context.select(StammdatenOpSaal.STAMMDATEN_OP_SAAL.OP_SAAL_ID).from(StammdatenOpSaal.STAMMDATEN_OP_SAAL).fetchInto(Integer.class);

            for (Integer opSaal : opSaalList) {
                OP_Saal.getItems().add(opSaal);
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to load stations.");
        }
    }

    /**
     * save the current time of creation
     */
    private void loadErstellung() {
        creationName.setText(Integer.toString(userID));
        creationDate.setText(
                LocalDateTime.now().format(formatter)
        );
        System.out.println("loadErstellung OPController");
    }

    /**
     * load the time of change on case of editing
     */
    private void loadAenderung() {
        changeUser.setText(Integer.toString(userID));
        changeDate.setText(
                LocalDateTime.now().format(formatter)
        );
    }

    @FXML
    public void saveOpDetails() {
        System.out.println("Creating operation!");

        OperationRecord operationRecord;
        if (operationID != null) {
            operationRecord = context.selectFrom(Operation.OPERATION)
                    .where(Operation.OPERATION.OP_ID.eq(operationID))
                    .fetchOne();
        } else {
            operationRecord = context.newRecord(Operation.OPERATION);
        }

        try {
            Integer opId = Integer.parseInt(opID.getText());
            Integer fall_ID = Fall_ID.getValue();
            String station = Station.getValue();
            Integer oP_Saal = OP_Saal.getValue();
            LocalDate datum = Datum.getValue();
            LocalDateTime nachbereitungsbeginn = Nachbereitungsbeginn.getLocalDateTime();
            LocalDateTime oP_Ende = OP_Ende.getLocalDateTime();

            // **Validation: Check for null or empty values**
            if (fall_ID == null || station == null || station.trim().isEmpty() ||
                    oP_Saal == null || datum == null || nachbereitungsbeginn == null || oP_Ende == null) {

                showErrorPopup("Pflicht Antrag ist leer !", "Felder mit * dürfen nicht leer sein!");
                return; // Stop execution if validation fails
            }

            Integer anzahl_Bauchtuecher_Beginn;
            Integer anzahl_Bauchtuecher_Ende;

            try {
                anzahl_Bauchtuecher_Beginn = (Anzahl_Bauchtuecher_Beginn.getText() != null &&
                        !Anzahl_Bauchtuecher_Beginn.getText().isEmpty() && !"null".equals(Anzahl_Bauchtuecher_Beginn.getText()))
                        ? Integer.parseInt(Anzahl_Bauchtuecher_Beginn.getText()) : null;

                anzahl_Bauchtuecher_Ende = (Anzahl_Bauchtuecher_Ende.getText() != null &&
                        !Anzahl_Bauchtuecher_Ende.getText().isEmpty() && !"null".equals(Anzahl_Bauchtuecher_Ende.getText()))
                        ? Integer.parseInt(Anzahl_Bauchtuecher_Ende.getText()) : null;

            } catch (NumberFormatException e) {
                showErrorPopup("Ungültiger Eintrag!", "Bitte geben Sie eine gültige Zahl für die Anzahl der Bauchtücher ein.");
                return; // Stop execution if invalid input
            }

            LocalDateTime vorbereitungsbeginn = (Vorbereitungsbeginn.getLocalDateTime() != null ? Vorbereitungsbeginn.getLocalDateTime() : null);
            LocalDateTime schnittzeitbeginn = (Schnittzeitbeginn.getLocalDateTime() != null ? Schnittzeitbeginn.getLocalDateTime() : null);
            LocalDateTime nahtzeitbeginn = (Nahtzeitbeginn.getLocalDateTime() != null ? Nahtzeitbeginn.getLocalDateTime() : null);

            Integer erstellername = Integer.parseInt(creationName.getText());
            String inputErstellungsdatum = creationDate.getText().replace(" ", "T");
            LocalDateTime erstellungsdatum = LocalDateTime.parse(inputErstellungsdatum);
            String hinweise = Hinweise.getText();
            String oP_Bericht = OP_bericht.getText();

            operationRecord.setOpId(opId);
            operationRecord.setFallId(fall_ID);
            operationRecord.setStation(station);
            operationRecord.setOpSaal(Integer.valueOf(oP_Saal));
            operationRecord.setHinweise(hinweise);
            operationRecord.setAnzahlBauchtuecherBeginn(String.valueOf(anzahl_Bauchtuecher_Beginn));
            operationRecord.setAnzahlBauchtuecherEnde(String.valueOf(anzahl_Bauchtuecher_Ende));
            operationRecord.setDatum(datum);
            operationRecord.setVorbereitungsbeginn(vorbereitungsbeginn);
            operationRecord.setSchnittzeitbeginn(schnittzeitbeginn);
            operationRecord.setNahtzeitbeginn(nahtzeitbeginn);
            operationRecord.setNachbereitungsbeginn(nachbereitungsbeginn);
            operationRecord.setOpEnde(oP_Ende);
            operationRecord.setErstellername(erstellername);
            operationRecord.setErstellungsdatum(erstellungsdatum);
            operationRecord.setOpBericht(oP_Bericht);
            operationRecord.setNutzer(userID);
            operationRecord.setAenderungsdatum(LocalDateTime.now());

            operationRecord.store();
            Stage stage = (Stage) Fall_ID.getScene().getWindow();

            if (opOverviewController != null) {
                opOverviewController.updateOperationTable(fall_ID);
            } else {
                admissionController.updateOverview(fall_ID);
            }
            stage.close();
            System.out.println("OP saved successfully.");

        } catch (NumberFormatException e) {
            showErrorPopup("Ungültiger Eintrag!", "Bitte geben Sie gültige Zahlenwerte ein.");
        }
    }

    /**
     * Displays an error popup with the given title and message.
     */
    private void showErrorPopup(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Fehler");
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.setHeight(400);
        alert.setWidth(600);
        alert.showAndWait();
    }
}
