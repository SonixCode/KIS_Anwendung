package controller.overview;

import controller.DatabaseConnection;
import controller.Refreshable;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import model.db.jooq.tables.Patient;
import model.db.jooq.tables.records.PatientRecord;
import org.joda.time.DateTime;
import org.jooq.DSLContext;

import java.sql.SQLException;
import java.util.List;

@SuppressWarnings("unused")
public class PatientOverviewController implements Refreshable {
    private DSLContext context;

    @FXML
    private ComboBox<?> stations;
    @FXML
    private TableView<PatientRecord> opListPatients;
    @FXML
    private TableColumn<PatientRecord, Integer> pat_ID;
    @FXML
    private TableColumn<PatientRecord, String> nachname;
    @FXML
    private TableColumn<PatientRecord, String> vorname;
    @FXML
    private TableColumn<PatientRecord, DateTime> geburtsdatum;
    @FXML
    private CheckBox opListFilterPostOp;

    @FXML
    private void initialize() {
        System.out.println("Initialize PatientOverviewController!");
        try {
            //Access to Singleton-DSLContext
            context = DatabaseConnection.getInstance().getContext();
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Failed to connect to database");
        }
        fetchAndSetAll();

    }

    @Override
    public void fetchAndSetAll() {
        try {
            // Fetch patients from the database
            List<PatientRecord> patients = context.selectFrom(Patient.PATIENT).fetchInto(PatientRecord.class);

            // Create an ObservableList to store PatientRecord objects
            ObservableList<PatientRecord> patientList = FXCollections.observableArrayList(patients);

            // Bind TableColumn properties
            pat_ID.setCellValueFactory(new PropertyValueFactory<>("patientenId"));
            nachname.setCellValueFactory(new PropertyValueFactory<>("nachname"));
            vorname.setCellValueFactory(new PropertyValueFactory<>("vorname"));
            geburtsdatum.setCellValueFactory(new PropertyValueFactory<>("geburtsdatum"));

            // Set the items in the TableView
            opListPatients.setItems(patientList);

            System.out.println("Daten erfolgreich in die Übersichtstabelle geladen.");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error loading patients into ComboBox.");
        }
    }

}
