package controller;

import controller.admission.AdmissionController;
import controller.communication.CommunicationsController;
import controller.overview.OverviewController;
import controller.LoginController;
import controller.overview.PatientOverviewController;
import controller.overview.cases.CaseOverviewController;
import controller.overview.op.OPOverviewController;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import org.jooq.DSLContext;

import static controller.LoginController.userID;

@SuppressWarnings("unused")
public class MainController {

	// UI Elements
	@FXML
	private Label systemMessage;
	@FXML
	private Label employeeId;
	@FXML
	private Button btnLogout;
	// Controllers
	@FXML
	private AdmissionController admissionController; //line 17 in MainForm.fxml
	@FXML
	private OverviewController overviewController; //line 22 in MainForm.fxml
	@FXML
	private CommunicationsController communicationsController; //line 27 in MainForm.fxml

	private LoginController loginController;
	private DSLContext context;

	public MainController(DSLContext context) {
		this.context = context;
	}

	//TODO: log out button

	@FXML
	private void initialize() {
		setUser();
	}

	public void setUser() {
		employeeId.setText(Integer.toString(userID));
	}
}
