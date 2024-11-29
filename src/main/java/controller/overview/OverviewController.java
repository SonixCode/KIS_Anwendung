package controller.overview;

import controller.DatabaseConnection;
import controller.Refreshable;
import controller.overview.cases.CaseOverviewController;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import model.db.jooq.tables.records.PatientRecord;
import model.db.jooq.tables.records.StammdatenStationRecord;
import model.db.jooq.tables.StammdatenStation;
import org.jooq.DSLContext;



import java.sql.SQLException;
import java.util.List;

@SuppressWarnings("unused")
public class OverviewController implements Refreshable {
    private DSLContext context;

    @FXML
    private PatientOverviewController patientOverviewController; //line 7 in TabOverview.fxml

    @FXML
    private controller.overview.cases.CaseOverviewController caseOverviewController; //line 7 in TabOverview.fxml

    @FXML
    private controller.overview.op.OPOverviewController OPOverviewController; //line 7 in TabOverview.fxml

    @FXML
    private ComboBox<String> selectStation;

    @FXML
    private void initialize() {

        System.out.println("Initialize OPlist-Tab!");
        try {
            context = DatabaseConnection.getInstance().getContext();
            System.out.println("Connection successful");
            loadStations();
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Failed to connect to database");
        }
    }

    private void loadStations() {
        try {
            // Fetch patients from the database
            List<StammdatenStationRecord> stationList = context.selectFrom(StammdatenStation.STAMMDATEN_STATION).fetchInto(StammdatenStationRecord.class);

            // Create an ObservableList to store full names
            ObservableList<String> stationNames = FXCollections.observableArrayList();

            // Populate the list with full names (Firstname + Lastname)
            for (StammdatenStationRecord station : stationList) {
                String fullName = station.getStation()+ ": " + station.getBezeichnung();
                stationNames.add(fullName);
            }

            // Set the items in the ComboBox
            selectStation.setItems(stationNames);
            System.out.println("Patients loaded into ComboBox.");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error loading patients into ComboBox.");
        }
    }

    @Override
    public void fetchAndSetAll() {
        //patientOverviewController.fetchAndSetAll();
        //caseOverviewController.fetchAndSetAll();
        //OPOverviewController.fetchAndSetAll();
    }
}
