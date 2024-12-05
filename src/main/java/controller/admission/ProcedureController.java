package controller.admission;

import controller.DatabaseConnection;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import model.db.jooq.tables.Operation;
import model.db.jooq.tables.Prozedur;
import model.db.jooq.tables.StammdatenPersonal;
import model.db.jooq.tables.StammdatenOpsKatalog;
import model.db.jooq.tables.records.ProzedurRecord;
import org.jooq.DSLContext;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import static org.jooq.impl.DSL.max;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;
import java.time.LocalDate;
import java.time.LocalDateTime;



public class ProcedureController {

    @FXML
    private ComboBox<Integer> opId;
    @FXML
    private ComboBox<String> opsCode;
    @FXML
    private ComboBox<Integer> durchgefuehrtVon;
    @FXML
    private TextField prozedurId;
    @FXML
    private DatePicker prozedurDatum;
    @FXML
    private TextField freitext;
    @FXML
    private ComboBox<Integer> prozedurErstellername;
    @FXML
    private ComboBox<Integer> prozedurNutzer;

    private DSLContext context;

    /**
     Open connection to the Database
     */
    @FXML
    public void initialize() {
        System.out.println("Initialize Procedure Tab!");
        try {
            context = DatabaseConnection.getInstance().getContext();
            loadNextProzedurID();
            loadOpIds();
            loadOpsCodes();
            loadDurchgefuehrtVon();
            loadErstellername();
            loadNutzer();
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Failed to connect to database");
        }
    }

    private void loadNextProzedurID() {
        try {

            Integer maxProzedurId = context.select(max(Prozedur.PROZEDUR.PROZEDUR_ID))
                    .from(Prozedur.PROZEDUR)
                    .fetchOneInto(Integer.class);


            int nextProzedurId = (maxProzedurId != null) ? maxProzedurId + 1 : 1;


            prozedurId.setText(String.valueOf(nextProzedurId));
            prozedurId.setEditable(false);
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
    private void loadErstellername() {
        try {
            List<Integer> personalIdList = context.select(StammdatenPersonal.STAMMDATEN_PERSONAL.PERSONAL_ID)
                    .from(StammdatenPersonal.STAMMDATEN_PERSONAL)
                    .fetchInto(Integer.class);
            prozedurErstellername.getItems().addAll(personalIdList);
            System.out.println("Personal IDs loaded successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to load Personal IDs.");
        }
    }

    /**
     * Loads personnel IDs into the `opNutzer` ComboBox.
     */
    private void loadNutzer() {
        try {
            List<Integer> personalIdList = context.select(StammdatenPersonal.STAMMDATEN_PERSONAL.PERSONAL_ID)
                    .from(StammdatenPersonal.STAMMDATEN_PERSONAL)
                    .fetchInto(Integer.class);
            prozedurNutzer.getItems().addAll(personalIdList);
            System.out.println("Personal IDs loaded successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to load Personal IDs.");
        }
    }

    /**
     * Clears all fields in the GUI.
     */
    private void clearFields() {
        prozedurId.clear();
        opId.setValue(null);
        opsCode.setValue(null);
        durchgefuehrtVon.setValue(null);
        prozedurDatum.setValue(null);
        freitext.clear();
        prozedurErstellername.setValue(null);
        prozedurNutzer.setValue(null);
    }

    public void saveProcedureDetails(ActionEvent actionEvent) {
        createProcedure();
        clearFields();
    }

    /**
     * Creates a new procedure record in the database.
     */
    @FXML
    public void createProcedure() {
        System.out.println("Creating procedure...");
        try {
            ProzedurRecord newProcedure = context.newRecord(Prozedur.PROZEDUR);
            newProcedure.setProzedurId(Integer.parseInt(prozedurId.getText()));
            newProcedure.setOpId(opId.getValue());
            newProcedure.setOpsCode(opsCode.getValue());
            newProcedure.setDurchgefuehrtVon(durchgefuehrtVon.getValue());
            newProcedure.setProzedurDatum(prozedurDatum.getValue().atStartOfDay());
            newProcedure.setFreitext(freitext.getText());
            newProcedure.setErstellername(prozedurErstellername.getValue());
            newProcedure.setNutzer(prozedurNutzer.getValue());
            newProcedure.setGeaendert((byte) 0);
            newProcedure.setStorniert((byte) 0);
            newProcedure.setErstellungsdatum(LocalDateTime.now());
            newProcedure.store();

            System.out.println("Procedure created successfully.");
            clearFields();
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error creating procedure.");
        }
    }

    /**
     * Reads all procedure records from the database.
     */
    @FXML
    public void readProcedures(ActionEvent actionEvent) {
        System.out.println("Reading procedures...");
        try {
            List<ProzedurRecord> procedures = context.selectFrom(Prozedur.PROZEDUR).fetchInto(ProzedurRecord.class);
            for (ProzedurRecord procedure : procedures) {
                System.out.println("Procedure ID: " + procedure.getProzedurId() + ", OPS Code: " + procedure.getOpsCode());
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error reading procedures.");
        }
    }

    /**
     * Updates an existing procedure record in the database by its ID.
     */
    @FXML
    public void updateProcedure(ActionEvent actionEvent) {
        System.out.println("Updating procedure...");
        try {
            int id = Integer.parseInt(prozedurId.getText());
            ProzedurRecord procedure = context.fetchOne(Prozedur.PROZEDUR, Prozedur.PROZEDUR.PROZEDUR_ID.eq(id));
            if (procedure != null) {
                procedure.setOpsCode(opsCode.getValue());
                procedure.setDurchgefuehrtVon(durchgefuehrtVon.getValue());
                procedure.setProzedurDatum(prozedurDatum.getValue().atStartOfDay());
                procedure.setFreitext(freitext.getText());
                procedure.setNutzer(prozedurNutzer.getValue());
                procedure.setGeaendert((byte) 1);
                procedure.setAenderungsdatum(LocalDateTime.now());
                procedure.store();
                System.out.println("Procedure updated successfully.");
                clearFields();
            } else {
                System.out.println("Procedure not found.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error updating procedure.");
        }
    }

    /**
     * Deletes a procedure record from the database by its ID.
     */
    @FXML
    public void deleteProcedure(ActionEvent actionEvent) {
        System.out.println("Deleting procedure...");
        try {
            int id = Integer.parseInt(prozedurId.getText());
            ProzedurRecord procedure = context.fetchOne(Prozedur.PROZEDUR, Prozedur.PROZEDUR.PROZEDUR_ID.eq(id));
            if (procedure != null) {
                procedure.setStorniert((byte) 1);
                procedure.setAenderungsdatum(LocalDateTime.now());
                procedure.setNutzer(prozedurNutzer.getValue());
                procedure.store();
                System.out.println("Procedure cancelled successfully.");
                clearFields();
            } else {
                System.out.println("Procedure not found.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error deleting procedure.");
        }
    }
}