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

    public OverviewController(PatientOverviewController patientOverviewController) {
        this.patientOverviewController = patientOverviewController;
    }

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
        patientOverviewController.fetchForPatient(null);
        selectStation.setOnAction(event -> {
            String beforeColon;
            String selectedStation = selectStation.getValue();
            if (selectedStation != null) {
                String[] parts = selectedStation.split(":");
                beforeColon = parts[0].trim();
            }
            else{
                beforeColon = null;
            }
            patientOverviewController.fetchForPatient(beforeColon);

            if ("Alle".equals(selectedStation)) {
                System.out.println("Keine Einschränkung: Alle Stationen werden berücksichtigt.");
            } else {
                System.out.println("Ausgewählte Station: " + selectedStation);
            }
        });
    }

    @FXML
    private void clearSelection() {
        selectStation.setValue(null);
        System.out.println("ComboBox-Auswahl wurde zurückgesetzt.");
    }

    private void loadStations() {
        try {
            List<StammdatenStationRecord> stationList = context.selectFrom(StammdatenStation.STAMMDATEN_STATION).fetchInto(StammdatenStationRecord.class);

            ObservableList<String> stationNames = FXCollections.observableArrayList();

            for (StammdatenStationRecord station : stationList) {
                String fullName = station.getStation()+ ": " + station.getBezeichnung();
                stationNames.add(fullName);
            }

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
