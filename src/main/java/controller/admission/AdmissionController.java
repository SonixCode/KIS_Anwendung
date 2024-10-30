package controller.admission;

import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.stage.Stage;
import util.ControllerInjection;

import java.io.IOException;

@SuppressWarnings({"Convert2MethodRef", "FieldCanBeLocal"})
public class AdmissionController {
	
	private Parent root;

	@FXML
    private ComboBox<?> selectPatient;
    
	/**
	 * For KIS System
	 */
    @FXML
    private CaseController caseController; //line 26-27 in TabAdmission.fxml
    
    /**
	 * For OPS System
	 */
    @FXML
    private OPController opController; //line 26-27 in TabAdmission.fxml
    

	@FXML
	private void initialize() {
    	System.out.println("Initialize Admission-Tab!");
    }	
	
    @FXML
	private void create() {
    	System.out.println("Creating Case/OP!");
    }
    
    @FXML
	private void createAndShowNewPatientWindow() {
    	System.out.println("New Patient Window!");
		try {
			root = ControllerInjection.load("/fxml/PanePatient.fxml",
					PatientController.class, () -> new PatientController());
			Stage stage = new Stage();
			stage.setTitle("Patient");
			stage.setScene(new Scene(root));
			stage.show();
		} catch (IOException e) {
			e.printStackTrace();
		}
    }
    
    
}
