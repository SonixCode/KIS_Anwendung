package controller.admission;

import javafx.fxml.FXML;
import javafx.scene.control.*;

import javafx.scene.control.DatePicker;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import model.db.jooq.tables.Patient;
import model.db.jooq.tables.records.PatientRecord;
import org.jooq.DSLContext;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import model.db.jooq.tables.Fall;
import model.db.jooq.tables.records.FallRecord;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;


public class CaseController {

    @FXML
    private ComboBox<?> caseFallId;
    @FXML
    private ComboBox<?> casePatientenId;
    @FXML
    private DatePicker caseAufnahmedatum;
    @FXML
    private DatePicker caseEntlassungsdatum;
    @FXML
    private ComboBox<?> caseStation;
    @FXML
    private TextField caseErstellername;
    @FXML
    private DatePicker caseErstellungsdatum;
    @FXML
    private TextField caseNutzer;
    @FXML
    private DatePicker caseAenderungsdatum;
    @FXML
    private TextField caseGeaendert;
    @FXML
    private TextField caseStorniert;

    private Integer patientId;

    // Database connection parameters
    private static final String DB_URL = "jdbc:mariadb://dbstudents01.imi.uni-luebeck.de:3306/pmiw24ops_v01";
    private static final String DB_USER = "pmiw24ops";
    private static final String DB_PASSWORD = "]LGK)EnlV9vKzd63";

    private DSLContext context;


    public CaseController(int patientId) {
        this.patientId = patientId;
    }
    public CaseController() {

    }
    @FXML
    public void initialize() {
        System.out.println("Initialize Case-Tab!");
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
     * Creates a new case record in the database.
     */
    @FXML
    public void createCase() {
        System.out.println("Creating cases...");

        try {
            Integer fallid = 6;

            LocalDate aufnahmedatum = LocalDate.of(2024,11,14);
            LocalDate entlassungsdatum = LocalDate.of(2024,11,15);
            String station = "HNO";
            Integer erstellername = 104116;
            LocalDate erstellungsdatum = LocalDate.of(2024,11,14);
            Integer nutzer = 104116;
            LocalDate aenderungsdatum = null;
            Byte geaendert = 0;
            Byte storniert = 0;


            // Validate required fields
            if (fallid == 0 || patientId == 0 || aufnahmedatum == null || erstellername == 0) {
                System.out.println("Required fields are missing.");
                return;
            }

            FallRecord newFall = context.newRecord(Fall.FALL);

            newFall.setFallId(fallid);
            newFall.setPatientenId(patientId);
            newFall.setAufnahmedatum(aufnahmedatum.atStartOfDay());
            newFall.setEntlassungsdatum(entlassungsdatum.atStartOfDay());
            newFall.setStation(String.valueOf(station));
            newFall.setErstellername(Integer.valueOf(erstellername)); // Ensure this field matches database type
            newFall.setErstellungsdatum(erstellungsdatum.atStartOfDay());
            newFall.setNutzer(Integer.valueOf(nutzer));
            newFall.setGeaendert(Byte.valueOf(geaendert));
            newFall.setStorniert(Byte.valueOf(storniert));

            newFall.store();
            System.out.println("New case record created successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to create new case record.");
        }
    }
    /**
     * Reads all case records from the database.
     */
    @FXML
    public void readCase() {
        System.out.println("Reading cases...");

        try {
            List<FallRecord> fall = context.selectFrom(Fall.FALL).fetchInto(FallRecord.class);
            for (FallRecord FallRecord : fall) {
                System.out.println("Case ID: " + FallRecord.getFallId() +
                        ", Geaendert: " + FallRecord.getGeaendert() +
                        ", Storniert: " + FallRecord.getStorniert());
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error reading cases.");
        }
    }
    /**
     * Updates an existing case record in the database by its ID.
     */
    @FXML
    public void updateCase(int fallId, byte newGeaendert, byte newStorniert) {
        System.out.println("Updating cases...");

        try {
            FallRecord fall = context.fetchOne(Fall.FALL, Fall.FALL.FALL_ID.eq(fallId));
            if (fall != null) {
                fall.setGeaendert(newGeaendert);
                fall.setStorniert(newStorniert);

                fall.store();

                System.out.println("Case updated successfully.");
            } else {
                System.out.println("Case not found.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error updating case.");
        }
    }

    /**
     * Deletes an existing case record in the database by its ID.
     */
    @FXML
    public void deleteCase(int fallid) {
        System.out.println("Deleting cases...");

        try {
            int rowsDeleted = context.deleteFrom(Fall.FALL)
                    .where(Fall.FALL.FALL_ID.eq(fallid))
                    .execute();
            if (rowsDeleted > 0) {
                System.out.println("Case deleted successfully.");
            } else {
                System.out.println("Case not found.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error deleting case.");
        }
    }
}
