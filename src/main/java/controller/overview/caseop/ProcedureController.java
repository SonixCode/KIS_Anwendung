package controller.overview.caseop;
import controller.Refreshable;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;

@SuppressWarnings("unused")
public class ProcedureController implements Refreshable /*, EditController<POJO>*/ {
	
	@FXML
	private TableView<?> procedureTable;
	@FXML
	private ComboBox<?> procedureOp;
	@FXML
	private ComboBox<?> procedureOpsCode;
	
	
    @FXML
	private void initialize() {
    	System.out.println("Initialize Procedure-Tab!");
    }
	
	@FXML
	private void createProcedure() {
		System.out.println("Create procedure!");
	}

	@Override
	public void fetchAndSetAll() {
		// TODO: fetch contents from db and set in UI
	}
}
