package controller.admission;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;

public class CaseControllerTemp {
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

    public void saveCase(ActionEvent actionEvent) {
    }
}
