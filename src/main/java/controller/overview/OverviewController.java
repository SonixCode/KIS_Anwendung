package controller.overview;

import controller.Refreshable;
import controller.overview.cases.CaseOverviewController;
import javafx.fxml.FXML;

@SuppressWarnings("unused")
public class OverviewController implements Refreshable {

    @FXML
    private PatientOverviewController patientOverviewController; //line 7 in TabOverview.fxml

    @FXML
    private controller.overview.cases.CaseOverviewController caseOverviewController; //line 7 in TabOverview.fxml

    @FXML
    private controller.overview.op.OPOverviewController OPOverviewController; //line 7 in TabOverview.fxml
    
    @FXML
	private void initialize() {
        System.out.println("Initialize OPlist-Tab!");
    }

    @Override
    public void fetchAndSetAll() {
        //patientOverviewController.fetchAndSetAll();
        //caseOverviewController.fetchAndSetAll();
        //OPOverviewController.fetchAndSetAll();
    }
}
