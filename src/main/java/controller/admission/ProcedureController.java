package controller.admission;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import model.db.jooq.tables.Operation;
import model.db.jooq.tables.Prozedur;
import model.db.jooq.tables.StammdatenOpsKatalog;
import model.db.jooq.tables.StammdatenPersonal;
import model.db.jooq.tables.records.FallRecord;
import model.db.jooq.tables.records.OperationRecord;
import model.db.jooq.tables.records.ProzedurRecord;
import org.jooq.DSLContext;
import org.jooq.Record1;
import org.jooq.SelectConditionStep;

import javax.swing.*;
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
    private TextArea freitext;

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
    private Integer opID;
    private Integer procedureID;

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
    public ProcedureController(DSLContext context, Integer procedureID){
        this.context = context;
        this.procedureID = procedureID;
    }
    public ProcedureController(int opID, Integer patID, DSLContext context){
        this.context = context;
        this.patID = patID;
        this.opID = opID;
    }
    @FXML
    public void initialize() {
        System.out.println("Initialize Procedure Tab!");
        if(procedureID != null){
            prozedurId.setText(String.valueOf(procedureID));
            loadDataForEditing();
            loadOpsCodes();
            loadDurchgefuehrtVon();
            loadErstellung();
            loadAenderung();
        }
        else if (patID != null){
                removeRow(8);
                removeRow(8);
                loadNextProzedurID();
                loadPatCaseAndOpIDs(patID);
                loadOpsCodes();
                loadDurchgefuehrtVon();
                loadErstellung();
        }
        else{
            removeRow(8);
            removeRow(8);
            loadNextProzedurID();
            loadCaseAndOpIDs();
            loadOpsCodes();
            loadDurchgefuehrtVon();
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

    private void loadDataForEditing(){
        List<ProzedurRecord> procedures = context.select(Prozedur.PROZEDUR)
                .from(model.db.jooq.tables.Prozedur.PROZEDUR)
                .where(Prozedur.PROZEDUR.PROZEDUR_ID.eq(procedureID))
                .fetchInto(ProzedurRecord.class);
        System.out.println(procedures); //TODO: ist iwie leer....

        int opID = procedures.get(0).getOpId();

        List<OperationRecord> operation = context.select(Operation.OPERATION)
                .from(model.db.jooq.tables.Operation.OPERATION)
                .where(Operation.OPERATION.OP_ID.eq(opID))
                .fetchInto(OperationRecord.class);

        int caseID = operation.get(0).getFallId();

        List<FallRecord> cases = context.select(model.db.jooq.tables.Fall.FALL)
                .from(model.db.jooq.tables.Fall.FALL)
                .where(model.db.jooq.tables.Fall.FALL.FALL_ID.eq(caseID))
                .fetchInto(FallRecord.class);

        patID = cases.get(0).getPatientenId();
        loadPatCaseAndOpIDs(patID);
    }

    private void loadCaseAndOpIDs() {
        try {
            caseIdComboBox.getItems().clear();
            opId.getItems().clear();

            List<Integer> caseIDs = context.select(model.db.jooq.tables.Fall.FALL.FALL_ID)
                    .from(model.db.jooq.tables.Fall.FALL)
                    .fetchInto(Integer.class);


            caseIdComboBox.getItems().addAll(caseIDs);


            caseIdComboBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
                if (!caseIDs.isEmpty()) {
                    loadOpIDsForCase(newValue);
                }
                else{
                    JOptionPane.showMessageDialog(null, "Keine Fälle für diesen Patienten vorhanden.", "ACHTUNG", JOptionPane.INFORMATION_MESSAGE);
                    caseIdComboBox.getSelectionModel().clearSelection();
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadPatCaseAndOpIDs(int patID) {
        try {
            caseIdComboBox.getItems().clear();
            opId.getItems().clear();

            List<Integer> caseIDs = context.select(model.db.jooq.tables.Fall.FALL.FALL_ID)
                    .from(model.db.jooq.tables.Fall.FALL)
                    .where(model.db.jooq.tables.Fall.FALL.PATIENTEN_ID.eq(patID))
                    .fetchInto(Integer.class);


            caseIdComboBox.getItems().addAll(caseIDs);


            caseIdComboBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
                if (!caseIDs.isEmpty()) {
                    loadOpIDsForCase(newValue);
                }
                else{
                    JOptionPane.showMessageDialog(null, "Keine Fälle für diesen Patienten vorhanden.", "ACHTUNG", JOptionPane.INFORMATION_MESSAGE);
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    /**
     * Loads operation IDs into opIDComboBox based on the selected case ID.
     *
     * @param caseID The selected case ID to fetch operation IDs for.
     */
    private void loadOpIDsForCase(int caseID) {
        try {

            opId.getItems().clear();


            List<Integer> opIDs = context.select(Operation.OPERATION.OP_ID)
                    .from(Operation.OPERATION)
                    .where(Operation.OPERATION.FALL_ID.eq(caseID))
                    .fetchInto(Integer.class);

            if (!opIDs.isEmpty()) {
                opId.getItems().addAll(opIDs);
            }
            else{
                JOptionPane.showMessageDialog(null, "Keine OPs für diesen Fall vorhanden.", "ACHTUNG", JOptionPane.INFORMATION_MESSAGE);
                caseIdComboBox.getSelectionModel().clearSelection();
            }
            System.out.println("OP IDs loaded successfully for Case ID: " + caseID);
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to load OP IDs for Case ID: " + caseID);
        }
    }



    /**
     * Loads OPS_CODEs into the ComboBox.
     */
    private void loadOpsCodes() {
        try {
            List<String> opsCodes = context.select(StammdatenOpsKatalog.STAMMDATEN_OPS_KATALOG.OPS_CODE)
                    .from(StammdatenOpsKatalog.STAMMDATEN_OPS_KATALOG)
                    .where(StammdatenOpsKatalog.STAMMDATEN_OPS_KATALOG.ENDSTAENDIG.eq((byte) 1))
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
            if (opId.getValue() != null) {
                newProcedure.setOpId(opId.getValue()); //TODO: theoretisch müsste man hier bei jedem Wert ein Alert schalten, damit die Speicherung eines leeren Wertes unterbunden wird, aber laut Handels reicht es so?
                newProcedure.setOpsCode(opsCode.getValue());
                newProcedure.setDurchgefuehrtVon(durchgefuehrtVon.getValue());
                newProcedure.setProzedurDatum(prozedurDatum.getValue().atStartOfDay());
                newProcedure.setFreitext(freitext.getText());
                newProcedure.setErstellername(Integer.parseInt(prozedurErstellername.getText()));
                String inputErstellungsdatum= prozedurErstellungsdatum.getText().replace ( " " , "T" );
                newProcedure.setErstellungsdatum(LocalDateTime.parse(inputErstellungsdatum));
                newProcedure.setNutzer(userID);
                newProcedure.setAenderungsdatum(LocalDateTime.now());
                newProcedure.store();

                System.out.println("Procedure created successfully.");;
                Stage stage = (Stage) opId.getScene().getWindow();
                //TODO: den zugehörigen Fall für opId.getValue() herausfinden für die updatefunktion
                //opOverviewController.updateOperationTable(fall_ID);
                stage.close();
            }
            else{
                JOptionPane.showMessageDialog(null, "Es ist keine OP-ID ausgewählt! Wenn keine vorhanden ist, muss eine Operation angelegt werden!", "ACHTUNG", JOptionPane.INFORMATION_MESSAGE);

            }


        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error creating procedure.");
        }
    }

}