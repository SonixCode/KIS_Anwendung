package controller.admission;


import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import org.jooq.DSLContext;

public class DiagnosisController {

    @FXML
    private TextField canceled;

    @FXML
    private TextField changed;

    @FXML
    private DatePicker creationDate;

    @FXML
    private TextField creatorName;

    @FXML
    private DatePicker diagnosisDate;

    @FXML
    private TextField diagnosisIssuerId;

    @FXML
    private TextField freeText;

    @FXML
    private TextField icd10Code;

    @FXML
    private DatePicker modificationDate;

    @FXML
    private TextField statusType;

    @FXML
    private TextField user;
    @FXML
    private ComboBox<Integer> caseIDComboBox;

    @FXML
    private ComboBox<Integer> opIDComboBox;

    private DSLContext context;
    private Integer patientId;

    public DiagnosisController(DSLContext context) {
        this.context = context;
    }
    public DiagnosisController(Integer patientId, DSLContext context) {
        this.context = context;
        this.patientId = patientId;
    }


    @FXML
    void saveDiagnosis(ActionEvent event) {

    }

}
