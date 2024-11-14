package controller.admission;
import com.sun.jna.platform.win32.WinDef;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import model.db.jooq.tables.Operation;
import model.db.jooq.tables.Patient;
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

@SuppressWarnings("unused")
public class OPController /*implements EditController<POJO>*/ {
    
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
    @FXML
    private Integer OP_ID;
    @FXML
    private Integer Fall_ID;
    @FXML
    private String Station_ID;
    @FXML
    private String Statustyp;
    @FXML
    private Integer OP_Saal;
    @FXML
    private String Hinweise;
    @FXML
    private Integer Anzahl_Bauchtuecher_Beginn;
    @FXML
    private Integer Anzahl_Bauchtuecher_Ende;
    @FXML
    private LocalDate Datum;
    @FXML
    private LocalDateTime Vorbereitungsbeginn;
    @FXML
    private LocalDateTime  Schnittzeitbeginn;
    @FXML
    private LocalDateTime  Nahtzeitbeginn;
    @FXML
    private LocalDateTime  Nachbereitungsbeginn;
    @FXML
    private LocalDateTime  OP_Ende;



    // Database connection details
    private static final String DB_URL = "jdbc:mariadb://dbstudents01.imi.uni-luebeck.de:3306/pmiw24ops_v01";
    private static final String DB_USER = "pmiw24ops";
    private static final String DB_PASSWORD = "]LGK)EnlV9vKzd63";

    private DSLContext context;



    @FXML
	public void initialize() {
    	System.out.println("Initialize OP-Tab!");
        try {
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            context = DSL.using(conn, SQLDialect.MARIADB);
            System.out.println("Database connection established successfully.");
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Failed to establish database connection.");
        }
	}
    @FXML
    public void createOP() {
        System.out.println("Creating operation!");

        try {
            Integer OP_ID = 1;
            Integer Fall_ID = 1;
            String Station = "11A";
            String Statustyp = "P";
            Integer OP_Saal = 1;
            String Hinweise = "Hallooo";
            Integer Anzahl_Bauchtuecher_Beginn = 2;
            Integer Anzahl_Bauchtuecher_Ende = 1;
            LocalDate Datum = LocalDate.of(2024,11,14);
            LocalDateTime Vorbereitungsbeginn = LocalDateTime.of(2024, 11, 14, 8, 30, 45);
            LocalDateTime Schnittzeitbeginn = LocalDateTime.of(2024, 11, 14, 9, 30, 45);
            LocalDateTime Nahtzeitbeginn = LocalDateTime.of(2024, 11, 14, 10, 30, 45);
            LocalDateTime Nachbereitungsbeginn = LocalDateTime.of(2024, 11, 11, 10, 30, 45);
            LocalDateTime OP_Ende = LocalDateTime.of(2024, 11, 14, 12, 30, 45);


            OperationRecord newOP = context.newRecord(Operation.OPERATION);
            newOP.setOpId(OP_ID);
            newOP.setFallId(Fall_ID);
            newOP.setStation(Station);
            newOP.setStatustyp(Statustyp);
            newOP.setOpSaal(OP_Saal);
            newOP.setHinweise(Hinweise);
            newOP.setAnzahlBauchtuecherBeginn(Anzahl_Bauchtuecher_Beginn);
            newOP.setAnzahlBauchtuecherEnde(Anzahl_Bauchtuecher_Ende);
            newOP.setDatum(Datum);
            newOP.setVorbereitungsbeginn(Vorbereitungsbeginn);
            newOP.setSchnittzeitbeginn(Schnittzeitbeginn);
            newOP.setNahtzeitbeginn(Nahtzeitbeginn);
            newOP.setNachbereitungsbeginn(Nachbereitungsbeginn);
            newOP.setOpEnde(OP_Ende);

            newOP.store();

            System.out.println("OP created successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error creating OP.");
        }
    }

}
