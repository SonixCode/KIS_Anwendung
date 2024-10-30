package controller.overview.caseop;

import controller.Refreshable;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.stage.Stage;
import util.ControllerInjection;

import java.io.IOException;

@SuppressWarnings({"unused", "Convert2MethodRef"})
public class CaseOPOverviewController implements Refreshable {

    @FXML
    private TableView<?> caseOPTable;
    @FXML
    private Button btnDiag;
    @FXML
    private Button btnProc;

    @FXML
    private void initialize() {

    }

    @FXML
    private void createAndShowDiagnosisWindow(ActionEvent actionEvent) {
        System.out.println("New Patient Window!");

        try {
            Parent root = ControllerInjection.load("/fxml/PaneDiagnosis.fxml",
                    DiagnosisController.class, () -> new DiagnosisController());
            Stage stage = new Stage();
            stage.setTitle("Diagnosen");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void createAndShowProcedureWindow(ActionEvent actionEvent) {
        System.out.println("New Patient Window!");
        try {
            Parent root = ControllerInjection.load("/fxml/PaneProcedure.fxml",
                    ProcedureController.class, () -> new ProcedureController());
            Stage stage = new Stage();
            stage.setTitle("Prozeduren");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void fetchAndSetAll() {
        // TODO: fetch contents from db and set in UI
    }
}
