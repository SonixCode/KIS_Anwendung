package controller.admission;
import javafx.fxml.FXML;
import javafx.scene.control.*;

@SuppressWarnings("unused")
public class CaseController{
	
    @FXML
    private ComboBox<?> caseStation;
    @FXML
    private ComboBox<?> caseDoctor;
    @FXML
    private ToggleGroup caseType;
    @FXML
    private RadioButton caseAmb;
    @FXML
    private RadioButton caseStat;
    @FXML
    private DatePicker caseDate;
   
    @FXML
	private void initialize() {
    	System.out.println("Initialize Case-Tab!");
	}

}
