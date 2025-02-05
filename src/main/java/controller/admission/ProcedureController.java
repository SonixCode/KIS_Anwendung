package controller.admission;

import controller.overview.op.ProcedureOverviewController;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import model.db.jooq.tables.*;
import model.db.jooq.tables.records.*;
import org.jooq.DSLContext;
import util.DBComboBox;
import util.DateTimeSelector;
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
    private DateTimeSelector prozedurDatum;

    @FXML
    private DBComboBox<StammdatenPersonalRecord> durchgefuehrtVon;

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
    private Integer caseID;
    private Integer procedureID;
    private List<ProzedurRecord> procedures;
    private ProcedureOverviewController procedureOverviewController;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     Open connection to the Database
     */
    public ProcedureController(DSLContext context){
        this.context = context;
    }

    /**
     * constructor to create a new Procedure
     * @param patID
     * @param context
     */
    public ProcedureController(Integer patID, DSLContext context){
        this.context = context;
        this.patID = patID;
    }

    /**'
     * constructor to edit Procedure
     * @param procedureOverviewController to update after editing
     * @param context same connection
     * @param procedureID  id of the procedure to edite
     */
    public ProcedureController(ProcedureOverviewController procedureOverviewController, DSLContext context, Integer procedureID){
        this.context = context;
        this.procedureID = procedureID;
        this.procedureOverviewController = procedureOverviewController;

    }
    public ProcedureController(int opID, Integer patID, DSLContext context){
        this.context = context;
        this.patID = patID;
        this.opID = opID;
    }
    @FXML
    public void initialize() {
        System.out.println("Initialize Procedure Tab!");
        if(procedureID != null){                              //editing mode
            loadDataForEditing();
            loadOpsCodes();
            loadDurchgefuehrtVon();
            loadAenderung();
            setValues();
        }
        else if (patID != null){                              //new for patient X
            removeRow(8);
            removeRow(8);
            loadNextProcedureID();
            loadPatCaseAndOpIDs(patID);
            loadOpsCodes();
            loadDurchgefuehrtVon();
            loadErstellung();
        }
        else{
            removeRow(8);                           //new TODO:needed?
            removeRow(8);
            loadNextProcedureID();
            loadCaseAndOpIDs();
            loadOpsCodes();
            loadDurchgefuehrtVon();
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
     * load the id of the newly created Procedure
     */
    private void loadNextProcedureID() {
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
     * load the data for editing the procedure
     */
    private void loadDataForEditing(){
        procedures = context.selectFrom(Prozedur.PROZEDUR)
                .where(Prozedur.PROZEDUR.PROZEDUR_ID.eq(procedureID))
                .fetchInto(ProzedurRecord.class);
        System.out.println(procedures);

        int opID = procedures.get(0).getOpId();

        List<OperationRecord> operation = context.selectFrom(Operation.OPERATION)
                .where(Operation.OPERATION.OP_ID.eq(opID))
                .fetchInto(OperationRecord.class);

        caseID = operation.get(0).getFallId();

        List<FallRecord> cases = context.selectFrom(model.db.jooq.tables.Fall.FALL)
                .where(model.db.jooq.tables.Fall.FALL.FALL_ID.eq(caseID))
                .fetchInto(FallRecord.class);

        patID = cases.get(0).getPatientenId();
        loadPatCaseAndOpIDs(patID);
    }

    /**
     * load the case and op id comboBox
     */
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

    /**
     * load the pat and case id given a patID
     * @param patID given patID
     */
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
    public void loadDurchgefuehrtVon() {
        try {
            durchgefuehrtVon.setText(personal -> personal.getPersonalId()+ ": " +  personal.getVorname() + " " + personal.getNachname());
            List<StammdatenPersonalRecord> personal  = context
                    .selectFrom(StammdatenPersonal.STAMMDATEN_PERSONAL)
                    .fetchInto(StammdatenPersonalRecord.class);
            ObservableList<StammdatenPersonalRecord> mitarbeiterList = FXCollections.observableArrayList(personal);

            durchgefuehrtVon.setItems(mitarbeiterList);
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

    /**
     * load the time of change on case of editing
     */
    private void loadAenderung() {
        prozedurNutzer.setText(Integer.toString(userID));
        modificationDate.setText(
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        );
    }

    /**
     * Sets values in the procedure form based on the selected procedure.
     */
    private void setValues(){
        prozedurId.setText(String.valueOf(procedureID));
        caseIdComboBox.setValue(caseID);
        opId.setValue(procedures.get(0).getOpId());
        opsCode.setValue(procedures.get(0).getOpsCode());
        prozedurDatum.setLocalDateTime(procedures.get(0).getProzedurDatum());
        Integer personalID = procedures.get(0).getDurchgefuehrtVon();
        setValueDurchgefuehrtVon(personalID);
        freitext.setText(procedures.get(0).getFreitext());
        String formattedDate = procedures.get(0).getErstellungsdatum().format(formatter);
        prozedurErstellungsdatum.setText(formattedDate);
        prozedurErstellername.setText(procedures.get(0).getErstellername().toString());
    }

    /**
     * Sets the executor of the procedure based on the given personal ID.
     * @param personalID the ID of the staff member who performed the procedure
     */
    private void setValueDurchgefuehrtVon(Integer personalID) {
        durchgefuehrtVon.setText(personal -> personal.getPersonalId()+ ": " +  personal.getVorname() + " " + personal.getNachname());
        List<StammdatenPersonalRecord> personal  = context
                .selectFrom(StammdatenPersonal.STAMMDATEN_PERSONAL)
                .where(StammdatenPersonal.STAMMDATEN_PERSONAL.PERSONAL_ID.eq(personalID))
                .fetchInto(StammdatenPersonalRecord.class);
        ObservableList<StammdatenPersonalRecord> mitarbeiterList = FXCollections.observableArrayList(personal);

        durchgefuehrtVon.setValue(mitarbeiterList.get(0));
    }
    @FXML
    public void saveProcedureDetails() {
        System.out.println("Creating procedure...");

        ProzedurRecord prozedurRecord;
        if (procedureID != null) {
            prozedurRecord = context.selectFrom(Prozedur.PROZEDUR)
                    .where(Prozedur.PROZEDUR.PROZEDUR_ID.eq(procedureID))
                    .fetchOne();
        } else {
            prozedurRecord = context.newRecord(Prozedur.PROZEDUR);
        }

        try {
            // **Validation: Check for required values**
            if (opId.getValue() == null || caseIdComboBox.getValue() == null ||
                    prozedurDatum.getLocalDateTime() == null || durchgefuehrtVon.getValue() == null ||
                    opsCode.getValue() == null || opsCode.getValue().trim().isEmpty()) {

                showAlert("Felder mit * dürfen nicht leer sein!");
                return; // Stop execution if validation fails
            }

            prozedurRecord.setProzedurId(Integer.parseInt(prozedurId.getText()));
            prozedurRecord.setOpId(opId.getValue());
            prozedurRecord.setOpsCode(opsCode.getValue());

            StammdatenPersonalRecord person = durchgefuehrtVon.getValue();
            prozedurRecord.setDurchgefuehrtVon(person.getPersonalId());
            prozedurRecord.setProzedurDatum(prozedurDatum.getLocalDateTime());
            prozedurRecord.setFreitext(freitext.getText());
            prozedurRecord.setErstellername(Integer.parseInt(prozedurErstellername.getText()));

            String inputErstellungsdatum = prozedurErstellungsdatum.getText().replace(" ", "T");
            prozedurRecord.setErstellungsdatum(LocalDateTime.parse(inputErstellungsdatum));

            prozedurRecord.setNutzer(userID);
            prozedurRecord.setAenderungsdatum(LocalDateTime.now());

            System.out.println("Procedure created successfully.");
            prozedurRecord.store();

            Stage stage = (Stage) opId.getScene().getWindow();
            if (procedureOverviewController != null) {
                procedureOverviewController.loadData();
            }
            stage.close();

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error creating procedure.");
        }
    }
    /**
     * Displays an alert pop-up window with a custom message.
     * @param message The message to display.
     */
    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Ungültige Eingabe");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }



}