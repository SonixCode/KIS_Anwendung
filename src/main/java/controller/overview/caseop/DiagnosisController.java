package controller.overview.caseop;
import controller.Refreshable;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

@SuppressWarnings("unused")
public class DiagnosisController implements Refreshable /*, EditController<POJO>*/{
	
	@FXML
	private ComboBox<?> diagnosisOpId;
	@FXML
	private ComboBox<?> diagnosisIcdCode;
	@FXML
	private ComboBox<?> diagnosisType;
	@FXML
	private TextField diagnosisFreetext;	
	@FXML
	private TableView<?> diagnosisTable;

	@FXML
	private void initialize() {
    	System.out.println("Initialize Diagnosis-Tab!");
	}
	
	@FXML
	private void createDiagnosis(ActionEvent event){
		System.out.println("Create diagnosis!");
	}

	@Override
	public void fetchAndSetAll() {
		// TODO: fetch contents from db and set in UI
	}
}
