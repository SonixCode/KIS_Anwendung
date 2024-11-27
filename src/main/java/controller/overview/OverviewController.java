package controller.overview;

import controller.Refreshable;
import controller.overview.caseop.CaseOverviewController;
import javafx.fxml.FXML;

@SuppressWarnings("unused")
public class OverviewController implements Refreshable {

    @FXML
    private PatientOverviewController patientOverviewController; //line 7 in TabOverview.fxml

    @FXML
    private CaseOverviewController caseOverviewController; //line 7 in TabOverview.fxml

    @FXML
    private OPOverviewController OPOverviewController; //line 7 in TabOverview.fxml
    
    @FXML
	private void initialize() {
    	System.out.println("Initialize OPlist-Tab!");
    }

    @Override
    public void fetchAndSetAll() {
        // TODO: fetch contents from db and set in UI
        /*
        patientOverviewController.fetchAndSetAll();
        caseOverviewController.fetchAndSetAll();
        stationOverviewController.fetchAndSetAll();
        */
    }
}
