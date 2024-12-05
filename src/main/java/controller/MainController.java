package controller;

import controller.admission.AdmissionController;
import controller.communication.CommunicationsController;
import controller.overview.OverviewController;
import controller.overview.PatientOverviewController;
import controller.overview.cases.CaseOverviewController;
import controller.overview.op.OPOverviewController;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import org.jooq.DSLContext;

@SuppressWarnings("unused")
public class MainController {

	// UI Elements
	@FXML
	private Label systemMessage;
	@FXML
	private ComboBox<?> employeeId;
	@FXML
	private Button btnLogout;
	// Controllers
	@FXML
	private AdmissionController admissionController; //line 17 in MainForm.fxml
	@FXML
	private OverviewController overviewController; //line 22 in MainForm.fxml
	@FXML
	private CommunicationsController communicationsController; //line 27 in MainForm.fxml

	public MainController(DSLContext context) {
	}

	//TODO: log out button

	@FXML
	private void initialize() {

	}
}
