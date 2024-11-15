package controller.admission;

import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import model.db.jooq.tables.Prozedur;
import model.db.jooq.tables.records.ProzedurRecord;
import org.jooq.DSLContext;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class ProcedureController {

    @FXML
    private TextField prozedurId;
    @FXML
    private TextField opsCode;
    @FXML
    private DatePicker prozedurDatum;
    @FXML
    private TextField durchgefuehrtVon;
    @FXML
    private TextField opId;
    @FXML
    private TextField freitext;

    // Database connection parameters
    private static final String DB_URL = "jdbc:mariadb://dbstudents01.imi.uni-luebeck.de:3306/pmiw24ops_v01";
    private static final String DB_USER = "pmiw24ops";
    private static final String DB_PASSWORD = "]LGK)EnlV9vKzd63";

    private DSLContext context;

    @FXML
    public void initialize() {
        System.out.println("Initialize Procedure-Tab!");
        try {
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            context = DSL.using(conn, SQLDialect.MARIADB);
            System.out.println("Database connection established successfully.");
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Failed to establish database connection.");
        }
    }

    /**
     * Creates a new procedure record in the database.
     */
    @FXML
    public void createProcedure() {
        System.out.println("Creating procedure!");
        try {

            Integer fixedProzedurID = 6;
            String fixedOpsCode = "1-207";
            LocalDate fixedProzedurDatum = LocalDate.of(2024, 11, 14);
            Integer fixedDurchgefuehrtVon = 104116;
            Integer fixedOpId = 5;
            String fixedFreitext = "Test procedure";

            ProzedurRecord newProcedure = context.newRecord(Prozedur.PROZEDUR);
            newProcedure.setProzedurId(Integer.parseInt(prozedurId.getText()));
            newProcedure.setOpsCode(opsCode.getText());
            newProcedure.setProzedurDatum(prozedurDatum.getValue().atStartOfDay());
            newProcedure.setDurchgefuehrtVon(Integer.parseInt(durchgefuehrtVon.getText()));
            newProcedure.setOpId(Integer.parseInt(opId.getText()));
            newProcedure.setFreitext(freitext.getText());

            newProcedure.store();
            System.out.println("Procedure created successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error creating procedure.");
        }
    }

    /**
     * Reads all procedure records from the database.
     */
    @FXML
    public void readProcedures() {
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
    public void updateProcedure() {
        System.out.println("Updating procedure...");
        try {
            int id = Integer.parseInt(prozedurId.getText());
            ProzedurRecord procedure = context.fetchOne(Prozedur.PROZEDUR, Prozedur.PROZEDUR.PROZEDUR_ID.eq(id));
            if (procedure != null) {
                procedure.setOpsCode(opsCode.getText());
                procedure.setProzedurDatum(prozedurDatum.getValue().atStartOfDay());
                procedure.setDurchgefuehrtVon(Integer.parseInt(durchgefuehrtVon.getText()));
                procedure.setOpId(Integer.parseInt(opId.getText()));
                procedure.setFreitext(freitext.getText());
                procedure.store();
                System.out.println("Procedure updated successfully.");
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
    public void deleteProcedure() {
        System.out.println("Deleting procedure...");
        try {
            int id = Integer.parseInt(prozedurId.getText());
            int rowsDeleted = context.deleteFrom(Prozedur.PROZEDUR)
                    .where(Prozedur.PROZEDUR.PROZEDUR_ID.eq(id))
                    .execute();
            if (rowsDeleted > 0) {
                System.out.println("Procedure deleted successfully.");
            } else {
                System.out.println("Procedure not found.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error deleting procedure.");
        }
    }
}