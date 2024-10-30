package controller.admission;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;

@SuppressWarnings("unused")
public class OPController /*implements EditController<POJO>*/ {
    
    @FXML
    private ComboBox<?> opCaseId;
	@FXML
    private DatePicker opDate;
    @FXML
    private ComboBox<?> opType;
    @FXML
    private ComboBox<?> opRoom;
    @FXML
    private ComboBox<?> opSurgeonId;
	
    @FXML
	private void initialize() {
    	System.out.println("Initialize OP-Tab!");
	}

}
