package controller.admission;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.scene.layout.GridPane;
import model.db.jooq.tables.*;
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

    //das war schon vorher da
    @FXML
    private ComboBox<?> opCaseId;
	@FXML
    private DatePicker opDate;
    @FXML
    private ComboBox<?> opType;
    @FXML
    private ComboBox<?> opRoom;
    @FXML
    private ComboBox<?> opSurgeonId;

    //von mir hinzugefügt
    @FXML
    private ComboBox<Integer> Fall_ID;
    @FXML
    private ComboBox<String>  Station;
    @FXML
    private ComboBox<String>  Statustyp;
    @FXML
    private TextField OP_Saal;
    @FXML
    private TextField Hinweise;
    @FXML
    private TextField Anzahl_Bauchtuecher_Beginn;
    @FXML
    private TextField Anzahl_Bauchtuecher_Ende;
    @FXML
    private DatePicker Datum;
    @FXML
    private DateTimeSelector Vorbereitungsbeginn;
    @FXML
    private DateTimeSelector  Schnittzeitbeginn;
    @FXML
    private DateTimeSelector  Nahtzeitbeginn;
    @FXML
    private DateTimeSelector  Nachbereitungsbeginn;
    @FXML
    private DateTimeSelector  OP_Ende;
    @FXML
    private DateTimeSelector  Erstellungsdatum;
    @FXML
    private TextField OP_bericht;
    @FXML
    private Label creationName;
    @FXML
    private Label creationDate;
    @FXML
    private Label opID;
    @FXML
    private GridPane gridPane;

    @FXML
    private ComboBox<Integer> creatorName;
    @FXML
    private ComboBox<Integer> user;




    private DSLContext context;
    private Integer patID;

    public OPController(DSLContext context) {
        this.context = context;
    }
    public OPController(Integer patID, DSLContext context) {
        this.context = context;
        this.patID = patID;
    }




    /**
    Open connection to the Database
     */
    @FXML
	public void initialize() {
<<<<<<< src/main/java/controller/admission/OPController.java


        removeRow(17); //TODO: wenn über Button unterscheiden, ob "Bearbeiten" oder "Neu" (siehe PatientController)
        removeRow(17);
        removeRow(17);
        removeRow(17);
        loadNextOPID();
        //Fall-IDs for the ComboBox
        loadFallIDs();
        loadStations();
        loadStatustyp();
        loadErstellung();;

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
     * Method to load the Fall-IDs from the database for selection in the ComboBox in GUI
     */
    private void loadFallIDs() {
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

            System.out.println("Fall IDs loaded successfully for Patient ID: " + patID);
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to load Fall IDs for Patient ID: " + patID);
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
    private void loadStatustyp() {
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
    }

    private void loadErstellung() {
        creationName.setText(Integer.toString(userID));
        creationDate.setText(
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        );
    }

    /**
     * This method returns an Integer from the TextField
     * @param textField the TextField you want to extract a number from
     * @return Integer
     */
    private Integer getIntegerFromTextField(TextField textField) {
        try {
            return Integer.parseInt(textField.getText());
        } catch (NumberFormatException e) {
            // Fehlermeldung oder Standardwert, falls die Eingabe keine gültige Zahl ist
            System.out.println("Bitte eine gültige Zahl eingeben.");
            return null; // oder eine Standardzahl wie 0
        }
    }
    /**
     * Loads PERSONAL_IDs into the specified ComboBox from the StammdatenPersonal table.
     *
     * @param comboBox The ComboBox to populate with PERSONAL_IDs.
     */
    private void loadPersonalIDsForComboBox(ComboBox<Integer> comboBox) {
        try {

            List<Integer> personalIDs = context
                    .select(model.db.jooq.tables.StammdatenPersonal.STAMMDATEN_PERSONAL.PERSONAL_ID)
                    .from(model.db.jooq.tables.StammdatenPersonal.STAMMDATEN_PERSONAL)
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
     * Logik für den Speichern-Button in der GUI
     * @param actionEvent
     */
    public void saveOpDetails(ActionEvent actionEvent) {
        createOP();
    }

    /**
    Method to create a new OP
     */
    @FXML
    public void createOP() {
        System.out.println("Creating operation!");
        Integer fall_ID = Fall_ID.getValue();
         if (fall_ID != null) { // only if a case id is selected
             try {


<<<<<<< src/main/java/controller/admission/OPController.java
                 String station = Station.getValue();
                 String statustyp = Statustyp.getValue();
                 Integer oP_Saal = getIntegerFromTextField(OP_Saal);
                 String hinweise = Hinweise.getText();
                 Integer anzahl_Bauchtuecher_Beginn = getIntegerFromTextField(Anzahl_Bauchtuecher_Beginn);
                 Integer anzahl_Bauchtuecher_Ende = getIntegerFromTextField(Anzahl_Bauchtuecher_Ende);
                 LocalDate datum = Datum.getValue();
                 LocalDateTime vorbereitungsbeginn = Vorbereitungsbeginn.getLocalDateTime();
                 LocalDateTime schnittzeitbeginn = Schnittzeitbeginn.getLocalDateTime();
                 LocalDateTime nahtzeitbeginn = Nahtzeitbeginn.getLocalDateTime();
                 LocalDateTime nachbereitungsbeginn = Nachbereitungsbeginn.getLocalDateTime();
                 LocalDateTime oP_Ende = OP_Ende.getLocalDateTime();
                 Integer Erstellername = Integer.parseInt(creationName.getText());
                 LocalDateTime erstellungsdatum = LocalDateTime.parse(creationDate.getText());
                 String oP_Bericht = OP_bericht.getText();

                 OperationRecord newOP = context.newRecord(Operation.OPERATION);

<<<<<<< src/main/java/controller/admission/OPController.java
                 newOP.setFallId(fall_ID);
                 newOP.setStation(station);
                 newOP.setStatustyp(statustyp);
                 newOP.setOpSaal(oP_Saal);
                 newOP.setHinweise(hinweise);
                 newOP.setAnzahlBauchtuecherBeginn(anzahl_Bauchtuecher_Beginn);
                 newOP.setAnzahlBauchtuecherEnde(anzahl_Bauchtuecher_Ende);
                 newOP.setDatum(datum);
                 newOP.setVorbereitungsbeginn(vorbereitungsbeginn);
                 newOP.setSchnittzeitbeginn(schnittzeitbeginn);
                 newOP.setNahtzeitbeginn(nahtzeitbeginn);
                 newOP.setNachbereitungsbeginn(nachbereitungsbeginn);
                 newOP.setOpEnde(oP_Ende);
                 newOP.setErstellername(Erstellername);
                 newOP.setErstellungsdatum(erstellungsdatum);
                 newOP.setOpBericht(oP_Bericht);
                 newOP.setNutzer(userID);
                 newOP.setAenderungsdatum(LocalDateTime.now());

                 newOP.store();
                 Stage stage = (Stage) user.getScene().getWindow();
                 stage.close();

                 System.out.println("OP created successfully.");
             } catch (Exception e) {
                 e.printStackTrace();
                 System.out.println("Error creating OP.");
             }
         }
    }


}
