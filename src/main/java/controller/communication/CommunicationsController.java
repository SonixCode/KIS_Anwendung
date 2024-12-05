package controller.communication;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import org.jooq.DSLContext;

@SuppressWarnings("unused")
public class CommunicationsController {
	
    @FXML
    private TextField communicationsIpAddress;
    @FXML
    private TextField communicationsPort;    
    @FXML
    private ComboBox<?> communicationsObject;
    @FXML
    private TableView<?> ts;

    public CommunicationsController(DSLContext context) {
    }

    @FXML
	private void initialize() {
    	System.out.println("Initialize Communications-Tab!");        
    }	
	
    @FXML
	private void send() {
    	System.out.println("Sending something!");
    }
    

}

