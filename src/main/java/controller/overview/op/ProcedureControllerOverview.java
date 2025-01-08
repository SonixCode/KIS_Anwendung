package controller.overview.op;
import controller.Refreshable;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import org.jooq.DSLContext;

@SuppressWarnings("unused")
public class ProcedureControllerOverview implements Refreshable /*, EditController<POJO>*/ {
	private DSLContext context;
	private int opID;
	@FXML
	private TableView<?> procedureTable;
	@FXML
	private ComboBox<?> procedureOp;
	@FXML
	private ComboBox<?> procedureOpsCode;


	public ProcedureControllerOverview(Integer opID, DSLContext context) {
		this.opID = opID;
		this.context = context;
	}
	public ProcedureControllerOverview(DSLContext context) {
		this.context = context;
	}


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
