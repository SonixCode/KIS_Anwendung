package controller.admission;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import model.db.jooq.tables.Operation;
import model.db.jooq.tables.Prozedur;
import model.db.jooq.tables.StammdatenOpsKatalog;
import model.db.jooq.tables.StammdatenPersonal;
import model.db.jooq.tables.records.ProzedurRecord;
import org.jooq.DSLContext;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static controller.LoginController.userID;
import static org.jooq.impl.DSL.max;


public class ProcedureController {

    @FXML
    private ComboBox<Integer> caseIdComboBox;

    @FXML
    private DatePicker prozedurDatum;

    @FXML
    private ComboBox<Integer> durchgefuehrtVon;

    @FXML
    private TextField freitext;

    @FXML
    private GridPane gridPane;

    @FXML
    private ComboBox<Integer> opId;

    @FXML
    private ComboBox<String> opsCode;

    @FXML
    private Label prozedurErstellername;
    @FXML
    private Label prozedurErstellungsdatum;
    @FXML
    private Label prozedurNutzer;
    @FXML
    private Label modificationDate;

    @FXML
    private Label prozedurId;

    private final DSLContext context;
    private Integer patID;

    /**
     Open connection to the Database
     */
    public ProcedureController(DSLContext context){
         this.context = context;
     }
    public ProcedureController(Integer patID, DSLContext context){
        this.context = context;
        this.patID = patID;
    }
    @FXML
    public void initialize() {
        System.out.println("Initialize Procedure Tab!");
        if (patID != null){
            loadNextProzedurID();
            loadOpIds();
            loadOpsCodes();
            caseIdComboBox.getItems().addAll(1, 2); //TODO: loadFallIDs();
            loadDurchgefuehrtVon();
            loadAenderung();
        }
        else{
            removeRow(8);
            removeRow(8);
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

    private void loadNextProzedurID() {
        try {

            Integer maxProzedurId = context.select(max(Prozedur.PROZEDUR.PROZEDUR_ID))
                    .from(Prozedur.PROZEDUR)
                    .fetchOneInto(Integer.class);


            int nextProzedurId = (maxProzedurId != null) ? maxProzedurId + 1 : 1;


            prozedurId.setText(String.valueOf(nextProzedurId));
            System.out.println("Next Prozedur_ID: " + nextProzedurId);
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to load next Prozedur_ID.");
        }
    }

    /**
     * Loads OP_IDs into the ComboBox.
     */
    private void loadOpIds() {
        try {
            List<Integer> opIds = context.select(Operation.OPERATION.OP_ID)
                    .from(Operation.OPERATION)
                    .fetchInto(Integer.class);
            opId.getItems().addAll(opIds);
            System.out.println("OP IDs loaded successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to load OP IDs.");
        }
    }


    /**
     * Loads OPS_CODEs into the ComboBox.
     */
    private void loadOpsCodes() {
        try {
            List<String> opsCodes = context.select(StammdatenOpsKatalog.STAMMDATEN_OPS_KATALOG.OPS_CODE)
                    .from(StammdatenOpsKatalog.STAMMDATEN_OPS_KATALOG)
                    .fetchInto(String.class);
            opsCode.getItems().addAll(opsCodes);
            System.out.println("OPS Codes loaded successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to load OPS Codes.");
        }
    }

    /**
     * Loads "Durchgeführt Von" IDs into the ComboBox.
     */
    private void loadDurchgefuehrtVon() {
        try {
            List<Integer> mitarbeiterIds = context.select(StammdatenPersonal.STAMMDATEN_PERSONAL.PERSONAL_ID)
                    .from(StammdatenPersonal.STAMMDATEN_PERSONAL)
                    .fetchInto(Integer.class);
            durchgefuehrtVon.getItems().addAll(mitarbeiterIds);
            System.out.println("Mitarbeiter IDs loaded successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to load Mitarbeiter IDs.");
        }
    }

    /**
     * Loads personnel IDs into the `opErstellername` ComboBox.
     */
    private void loadErstellung() {
        prozedurErstellername.setText(Integer.toString(userID));
        prozedurErstellungsdatum.setText(
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        );
    }


    private void loadAenderung() {
        prozedurNutzer.setText(Integer.toString(userID));
        modificationDate.setText(
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        );
    }



    @FXML
    public void saveProcedureDetails() {
        System.out.println("Creating procedure...");
        try {
            ProzedurRecord newProcedure = context.newRecord(Prozedur.PROZEDUR);
            newProcedure.setProzedurId(Integer.parseInt(prozedurId.getText()));
            newProcedure.setOpId(opId.getValue());
            newProcedure.setOpsCode(opsCode.getValue());
            newProcedure.setDurchgefuehrtVon(durchgefuehrtVon.getValue());
            newProcedure.setProzedurDatum(prozedurDatum.getValue().atStartOfDay());
            newProcedure.setFreitext(freitext.getText());
            newProcedure.setErstellername(Integer.parseInt(prozedurErstellername.getText()));
            newProcedure.setErstellungsdatum(prozedurErstellungsdatum.getText() != null && !prozedurErstellungsdatum.getText().isEmpty() ? LocalDateTime.parse(prozedurErstellungsdatum.getText()) : null);
            newProcedure.setNutzer(userID);
            newProcedure.setAenderungsdatum(LocalDateTime.now());
            newProcedure.store();

            System.out.println("Procedure created successfully.");

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error creating procedure.");
        }
    }

}