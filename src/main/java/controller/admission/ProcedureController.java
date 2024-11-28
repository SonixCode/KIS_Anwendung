package controller.admission;

import controller.DatabaseConnection;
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
            //Access to Singleton-DSLContext
            context = DatabaseConnection.getInstance().getContext();
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Failed to connect to database");
        }
    }

    /**
     * Creates a new procedure record in the database.
     */
    @FXML
    public void createProcedure() {
        System.out.println("Creating procedure!");
        try {

            Integer prozedurId = 7;
            //Integer prozedurId = Integer.parseInt(this.prozedurId.getText());

            Integer opId = 5;
            //Integer opId = Integer.parseInt(this.opId.getText());

            String opsCode = "1-207";
            //String opsCode = this.opsCode.getText();

            //LocalDate prozedurDatum = LocalDate.of(2024, 11, 14);
            LocalDate prozedurDatum = this.prozedurDatum.getValue();

            Integer durchgefuehrtVon = 104116;
            //Integer durchgefuehrtVon = Integer.parseInt(this.durchgefuehrtVon.getText());

            //String freitext = "Test procedure";
            String freitext = this.freitext.getText();

            Integer erstellername = 104116;
            Integer nutzer = 104116;
            byte geaendert = 0;
            byte storniert = 0;
            LocalDateTime erstellungsdatum = LocalDateTime.now();

            ProzedurRecord newProcedure = context.newRecord(Prozedur.PROZEDUR);
            newProcedure.setProzedurId(prozedurId);
            newProcedure.setOpId(opId);
            newProcedure.setOpsCode(opsCode);
            newProcedure.setProzedurDatum(prozedurDatum.atStartOfDay());
            newProcedure.setDurchgefuehrtVon(durchgefuehrtVon);
            newProcedure.setFreitext(freitext);

            newProcedure.setErstellername(erstellername);
            newProcedure.setNutzer(nutzer);
            newProcedure.setGeaendert(geaendert);
            newProcedure.setStorniert(storniert);
            newProcedure.setErstellungsdatum(erstellungsdatum);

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

                procedure.setNutzer(104116);
                procedure.setGeaendert((byte) 1);
                procedure.setAenderungsdatum(LocalDateTime.now());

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
            ProzedurRecord procedure = context.fetchOne(Prozedur.PROZEDUR, Prozedur.PROZEDUR.PROZEDUR_ID.eq(id));
            
            if (procedure != null) {
                procedure.setStorniert((byte) 1);
                procedure.setAenderungsdatum(LocalDateTime.now());
                procedure.setNutzer(104116);

                procedure.store();
                System.out.println("Procedure cancelled successfully.");
            } else {
                System.out.println("Procedure not found.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error deleting procedure.");
        }
    }
}