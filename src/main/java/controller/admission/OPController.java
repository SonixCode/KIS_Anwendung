package controller.admission;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import model.db.jooq.tables.Fall;
import model.db.jooq.tables.Operation;
import model.db.jooq.tables.StammdatenPersonal;
import model.db.jooq.tables.StammdatenStation;
import model.db.jooq.tables.records.FallRecord;
import model.db.jooq.tables.records.OperationRecord;
import org.jooq.DSLContext;
import util.DateTimeSelector;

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
    private TextField OP_Saal;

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

    public OPController(DSLContext context) {
        this.context = context;
    }

    public OPController(Integer operationID, DSLContext context) {
        this.context = context;
        this.operationID = operationID;
    }
    public OPController(Integer patID, DSLContext context, String description) {
        this.context = context;
        this.patID = patID;
    }



    /**
    Open connection to the Database
     */
    @FXML
	public void initialize() {

        if (operationID != null){
            loadAenderung();
            loadOpDetails(operationID);
        }
        if (patID != null){
            loadNextOPID();
            loadPatFallIDs(patID);
            removeRow(15);
            removeRow(15);
            loadStations();
            loadErstellung();
        }
        else{
            removeRow(15);
            removeRow(15);
            loadNextOPID();
            loadFallIDs();
            loadStations();
            //loadStatustyp();
            loadErstellung();
        }


	}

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

    private void loadOpDetails (int opId) {
        try {
            // Fetch the case record from the database using the caseID
            OperationRecord opRecord = context.selectFrom(Operation.OPERATION)
                    .where(Operation.OPERATION.OP_ID.eq(opId))
                    .fetchOne();

            if (opRecord != null) {
                // Populate the TextField and ComboBox with case data
                opID.setText(String.valueOf(opRecord.getOpId()));
                Fall_ID.setValue(opRecord.getFallId());
                Station.setValue(opRecord.getStation());
                OP_Saal.setText(String.valueOf(opRecord.getOpSaal()));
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
                creationDate.setText(opRecord.getErstellungsdatum().toString());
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
                    //.where(Fall.FALL.PATIENTEN_ID.eq(patID)) // Filter by Patient ID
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
     * Method to load the stations from the database for selection in the ComboBox in GUI
     */
    private void loadStations() {
        try {
            // Hole alle Stationen aus der Station-Tabelle
            List<String> stationList = context.select(StammdatenStation.STAMMDATEN_STATION.STATION).from(StammdatenStation.STAMMDATEN_STATION).fetchInto(String.class);

            // Füge die Stationen der ComboBox hinzu
            for (String station : stationList) {
                Station.getItems().add(station);
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to load stations.");
        }
    }
    /**
     * Method to load the Statustypen from the database for selection in the ComboBox in GUI
     */
    /*private void loadStatustyp() {
        try {
            // Hole alle Statustypen aus der Statustyp-Tabelle
            List<String> statustypNames = context.select(StammtabelleStatustyp.STAMMTABELLE_STATUSTYP.STATUSTYP_ID)
                    .from(StammtabelleStatustyp.STAMMTABELLE_STATUSTYP)
                    .fetchInto(String.class);

            // Füge die Statustypen der ComboBox hinzu
            Statustyp.getItems().addAll(statustypNames);

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to load statustyp.");
        }
    }*/

    private void loadErstellung() {
        creationName.setText(Integer.toString(userID));
        creationDate.setText(
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        );
        System.out.println("loadErstellung OPController");
    }

    private void loadAenderung() {
        changeUser.setText(Integer.toString(userID));
        changeDate.setText(
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        );
    }

    /**
     * Loads PERSONAL_IDs into the specified ComboBox from the StammdatenPersonal table.
     *
     * @param comboBox The ComboBox to populate with PERSONAL_IDs.
     */
    private void loadPersonalIDsForComboBox(ComboBox<Integer> comboBox) {
        try {
            List<Integer> personalIDs = context
                    .select(StammdatenPersonal.STAMMDATEN_PERSONAL.PERSONAL_ID)
                    .from(StammdatenPersonal.STAMMDATEN_PERSONAL)
                    .fetchInto(Integer.class);


            ObservableList<Integer> observablePersonalIDs = FXCollections.observableArrayList(personalIDs);
            comboBox.setItems(observablePersonalIDs);
            comboBox.setItems(observablePersonalIDs);

            System.out.println("PERSONAL_IDs loaded into ComboBox.");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to load PERSONAL_IDs into ComboBox.");
        }
    }
    /**
    Method to create a new OP
     */
    @FXML
    public void saveOpDetails() {
        System.out.println("Saving operation details!");
        Integer fall_ID = Fall_ID.getValue();

         if (fall_ID != null) { // only if a case id is selected
             try {
                 String station = Station.getValue();
                 String statustyp = Statustyp.getValue();
                 String oP_Saal = OP_Saal.getText();
                 String hinweise = Hinweise.getText();
                 String anzahl_Bauchtuecher_Beginn = Anzahl_Bauchtuecher_Beginn.getText();
                 String anzahl_Bauchtuecher_Ende = Anzahl_Bauchtuecher_Ende.getText();
                 LocalDate datum = Datum.getValue();
                 LocalDateTime vorbereitungsbeginn = Vorbereitungsbeginn.getLocalDateTime();
                 LocalDateTime schnittzeitbeginn = Schnittzeitbeginn.getLocalDateTime();
                 LocalDateTime nahtzeitbeginn = Nahtzeitbeginn.getLocalDateTime();
                 LocalDateTime nachbereitungsbeginn = Nachbereitungsbeginn.getLocalDateTime();
                 LocalDateTime oP_Ende = OP_Ende.getLocalDateTime();
                 Integer erstellername = Integer.parseInt(creationName.getText());
                 LocalDateTime erstellungsdatum = LocalDateTime.parse(creationDate.getText());

        if (fall_ID != null) { // Ensure a case ID is selected
            try {
                String station = Station.getValue();
                Integer oP_Saal = Integer.parseInt(OP_Saal.getText());
                String hinweise = Hinweise.getText();
                String anzahl_Bauchtuecher_Beginn = Anzahl_Bauchtuecher_Beginn.getText() == null ? "Nicht abgegeben" : Anzahl_Bauchtuecher_Beginn.getText();
                String anzahl_Bauchtuecher_Ende = Anzahl_Bauchtuecher_Ende.getText() == null ? "Nicht abgegeben" : Anzahl_Bauchtuecher_Ende.getText();
                LocalDate datum = Datum.getValue();
                LocalDateTime vorbereitungsbeginn = Vorbereitungsbeginn.getLocalDateTime();
                LocalDateTime schnittzeitbeginn = Schnittzeitbeginn.getLocalDateTime();
                LocalDateTime nahtzeitbeginn = Nahtzeitbeginn.getLocalDateTime();
                LocalDateTime nachbereitungsbeginn = Nachbereitungsbeginn.getLocalDateTime();
                LocalDateTime oP_Ende = OP_Ende.getLocalDateTime();
                Integer erstellername = Integer.parseInt(creationName.getText());
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                LocalDateTime erstellungsdatum = LocalDateTime.parse(creationDate.getText(), formatter);
                String oP_Bericht = OP_bericht.getText();

                // Check if operationID exists (edit mode)
                if (operationID != null) {
                    // Fetch the existing record
                    OperationRecord existingOP = context.selectFrom(Operation.OPERATION)
                            .where(Operation.OPERATION.OP_ID.eq(operationID))
                            .fetchOne();

                    if (existingOP != null) {
                        // Update the existing record
                        existingOP.setFallId(fall_ID);
                        existingOP.setStation(station);
                        existingOP.setOpSaal(String.valueOf(oP_Saal));
                        existingOP.setHinweise(hinweise);
                        existingOP.setAnzahlBauchtuecherBeginn(anzahl_Bauchtuecher_Beginn);
                        existingOP.setAnzahlBauchtuecherEnde(anzahl_Bauchtuecher_Ende);
                        existingOP.setDatum(datum);
                        existingOP.setVorbereitungsbeginn(vorbereitungsbeginn);
                        existingOP.setSchnittzeitbeginn(schnittzeitbeginn);
                        existingOP.setNahtzeitbeginn(nahtzeitbeginn);
                        existingOP.setNachbereitungsbeginn(nachbereitungsbeginn);
                        existingOP.setOpEnde(oP_Ende);
                        existingOP.setErstellername(erstellername);
                        existingOP.setErstellungsdatum(erstellungsdatum);
                        existingOP.setOpBericht(oP_Bericht);
                        existingOP.setNutzer(userID);
                        existingOP.setAenderungsdatum(LocalDateTime.now());

                        existingOP.store(); // Save changes
                        System.out.println("OP updated successfully.");
                    } else {
                        System.out.println("No existing operation found with ID: " + operationID);
                    }
                } else {
                    // Create a new operation record
                    OperationRecord newOP = context.newRecord(Operation.OPERATION);

                    newOP.setFallId(fall_ID);
                    newOP.setStation(station);
                    newOP.setOpSaal(String.valueOf(oP_Saal));
                    newOP.setHinweise(hinweise);
                    newOP.setAnzahlBauchtuecherBeginn(anzahl_Bauchtuecher_Beginn);
                    newOP.setAnzahlBauchtuecherEnde(anzahl_Bauchtuecher_Ende);
                    newOP.setDatum(datum);
                    newOP.setVorbereitungsbeginn(vorbereitungsbeginn);
                    newOP.setSchnittzeitbeginn(schnittzeitbeginn);
                    newOP.setNahtzeitbeginn(nahtzeitbeginn);
                    newOP.setNachbereitungsbeginn(nachbereitungsbeginn);
                    newOP.setOpEnde(oP_Ende);
                    newOP.setErstellername(erstellername);
                    newOP.setErstellungsdatum(erstellungsdatum);
                    newOP.setOpBericht(oP_Bericht);
                    newOP.setNutzer(userID);
                    newOP.setAenderungsdatum(LocalDateTime.now());

                    newOP.store(); // Save new operation
                    System.out.println("OP created successfully.");
                }

                // Close the stage
                Stage stage = (Stage) Station.getScene().getWindow();
                stage.close();

            } catch (Exception e) {
                e.printStackTrace();
                System.out.println("Error saving operation details.");
            }
        }
    }

}
