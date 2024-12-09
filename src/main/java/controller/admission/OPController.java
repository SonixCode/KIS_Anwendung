package controller.admission;
import com.sun.jna.platform.win32.WinDef;
import controller.DatabaseConnection;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import model.db.jooq.tables.*;
import model.db.jooq.tables.records.FallRecord;
import model.db.jooq.tables.records.OperationRecord;
import model.db.jooq.tables.records.PatientRecord;
import org.jooq.DSLContext;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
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
    private DatePicker Vorbereitungsbeginn;
    @FXML
    private DatePicker  Schnittzeitbeginn;
    @FXML
    private DatePicker  Nahtzeitbeginn;
    @FXML
    private DatePicker  Nachbereitungsbeginn;
    @FXML
    private DatePicker  OP_Ende;
    @FXML
    private DatePicker  Erstellungsdatum;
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


    private DSLContext context;

    public OPController(DSLContext context) {
        this.context = context;
    }


    /**
    Open connection to the Database
     */
    @FXML
	public void initialize() {
        removeRow(17); //TODO: wenn über Button unterscheiden, ob "Bearbeiten" oder "Neu" (siehe PatientController)
        removeRow(17);
        removeRow(17);
        removeRow(17);
        loadNextOPID();
        //Fall-IDs for the ComboBox
        loadFallIDs();
        //Stationen for the ComboBox
        loadStations();
        //Statustypen for ComboBox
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
            // Hole alle Fälle aus der Fall-Tabelle
            List<FallRecord> fallRecords = context.selectFrom(Fall.FALL).fetchInto(FallRecord.class);

            // Füge die Fall-IDs der ComboBox hinzu
            for (FallRecord fallRecord : fallRecords) {
                Fall_ID.getItems().add(fallRecord.getFallId());
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to load Fall IDs.");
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
     * Method for clearing the fields in the GUI if the Speichern-Button is clicked
     */
    private void clearFields() {
        // Textfelder leeren
        OP_Saal.clear();
        Hinweise.clear();
        Anzahl_Bauchtuecher_Beginn.clear();
        Anzahl_Bauchtuecher_Ende.clear();
        OP_bericht.clear();

        // ComboBoxen zurücksetzen
        Fall_ID.setValue(null);
        Station.setValue(null);
        Statustyp.setValue(null);

        // DatePicker zurücksetzen
        Datum.setValue(null);
        Vorbereitungsbeginn.setValue(null);
        Schnittzeitbeginn.setValue(null);
        Nahtzeitbeginn.setValue(null);
        Nachbereitungsbeginn.setValue(null);
        OP_Ende.setValue(null);
    }

    /**
     * Logik für den Speichern-Button in der GUI
     * @param actionEvent
     */
    public void saveOpDetails(ActionEvent actionEvent) {
        createOP();
        clearFields();
    }

    /**
    Method to create a new OP
     */
    @FXML
    public void createOP() {
        System.out.println("Creating operation!");

        try {

            Integer fall_ID = Fall_ID.getValue();
            String station = Station.getValue();
            String statustyp = Statustyp.getValue();
            Integer oP_Saal = getIntegerFromTextField(OP_Saal);
            String hinweise = Hinweise.getText();
            Integer anzahl_Bauchtuecher_Beginn = getIntegerFromTextField(Anzahl_Bauchtuecher_Beginn);
            Integer anzahl_Bauchtuecher_Ende = getIntegerFromTextField(Anzahl_Bauchtuecher_Ende);
            LocalDate datum = Datum.getValue();
            LocalDate vorbereitungsbeginn = Vorbereitungsbeginn.getValue();
            LocalDate schnittzeitbeginn = Schnittzeitbeginn.getValue();
            LocalDate nahtzeitbeginn = Nahtzeitbeginn.getValue();
            LocalDate nachbereitungsbeginn = Nachbereitungsbeginn.getValue();
            LocalDate oP_Ende = OP_Ende.getValue();
            Integer Erstellername = Integer.parseInt(creationName.getText());
            LocalDateTime erstellungsdatum = LocalDateTime.parse(creationDate.getText());
            Integer Nutzer = null; //TODO: Nutzer einpflegen
            LocalDateTime Aenderungsdatum = LocalDateTime.of(2024, 11, 14, 12, 30, 45);
            Byte Geaendert = 0;
            Byte Storniert = 0;
            String oP_Bericht = OP_bericht.getText();
            if (oP_Bericht == null || oP_Bericht.trim().isEmpty()) {
                oP_Bericht = "Kein Bericht vorhanden";
            }

            OperationRecord newOP = context.newRecord(Operation.OPERATION);

            newOP.setFallId(fall_ID);
            newOP.setStation(station);
            newOP.setStatustyp(statustyp);
            newOP.setOpSaal(oP_Saal);
            newOP.setHinweise(hinweise);
            newOP.setAnzahlBauchtuecherBeginn(anzahl_Bauchtuecher_Beginn);
            newOP.setAnzahlBauchtuecherEnde(anzahl_Bauchtuecher_Ende);
            newOP.setDatum(datum);
            newOP.setVorbereitungsbeginn(vorbereitungsbeginn.atStartOfDay());
            newOP.setSchnittzeitbeginn(schnittzeitbeginn.atStartOfDay());
            newOP.setNahtzeitbeginn(nahtzeitbeginn.atStartOfDay());
            newOP.setNachbereitungsbeginn(nachbereitungsbeginn.atStartOfDay());
            newOP.setOpEnde(oP_Ende.atStartOfDay());
            newOP.setErstellername(Erstellername);
            newOP.setErstellungsdatum(erstellungsdatum);
            newOP.setNutzer(userID);
            newOP.setAenderungsdatum(LocalDateTime.now());
            newOP.setGeaendert(Geaendert);
            newOP.setStorniert(Storniert);
            newOP.setOpBericht(oP_Bericht);

            newOP.store();

            System.out.println("OP created successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error creating OP.");
        }
    }

    /**
     * Method for reading data from the table
     */
    @FXML
    public void readOP() {
        System.out.println("Reading OPs...");

        try {
            List<OperationRecord> OPs = context.selectFrom(Operation.OPERATION).fetchInto(OperationRecord.class);
            for (OperationRecord OP : OPs) {
                System.out.println("OP-ID: " + OP.getOpId() + ", Stationsname: " + OP.getStation() + ", OP-Bericht: " + OP.getOpBericht());
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error reading operations.");
        }
    }

    /**
     * Method for updating data
     * @param OP_ID the ID of the operation in which data is supposed to be changed
     * @param newHinweise here comes the new value of the column you want to change, in this case the method updates the column Hinweise
     */
    @FXML
    public void updateOP(int OP_ID, String newHinweise) {
        System.out.println("Updating operation...");

        try {
            OperationRecord OP = context.fetchOne(Operation.OPERATION, Operation.OPERATION.OP_ID.eq(OP_ID));
            if (OP != null) {
                OP.setHinweise(newHinweise);
                OP.store();
                System.out.println("OP updated successfully.");
            } else {
                System.out.println("OP not found.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error updating operation.");
        }
    }

    /**
     * Method for deleting an OP
     * @param OP_ID the ID of the operation that is supposed to be deleted
     */
    @FXML
    public void deleteOP(int OP_ID) {
        System.out.println("Deleting OP...");

        try {
            int rowsDeleted = context.deleteFrom(Operation.OPERATION)
                    .where(Operation.OPERATION.OP_ID.eq(OP_ID))
                    .execute();
            if (rowsDeleted > 0) {
                System.out.println("OP deleted successfully.");
            } else {
                System.out.println("OP not found.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error deleting operation.");
        }
    }


}
