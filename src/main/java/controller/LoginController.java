package controller;

import controller.admission.*;
import controller.communication.CommunicationsController;
import controller.communication.HL7Server;
import controller.dicom.DICOMViewerController;
import controller.overview.OverviewController;
import controller.overview.PatientOverviewController;
import controller.overview.cases.CaseOverviewController;
import controller.overview.op.OPOverviewController;
import controller.overview.op.ProcedureOverviewController;
import javafx.fxml.FXML;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Screen;
import javafx.stage.Stage;
import model.db.jooq.tables.StammdatenPersonal;
import model.db.jooq.tables.records.StammdatenPersonalRecord;
import org.jooq.DSLContext;
import util.ControllerInjection;

import javax.swing.*;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * log in controller for the log in window
 */
public class LoginController {
    private final CommunicationsController communicationsController;
    private DSLContext context;
    private HL7Server hl7Server;
    private List<StammdatenPersonalRecord> personalIDs;

    @FXML
    private Button loginButton;
    @FXML
    private TextField usernameField;
    @FXML
    private TextField passwordField;

    public static LoginController loginController;
    public static Integer userID;          //TODO: globale Variable ggf ändern
    public boolean loginSuccess;
    public Stage stage;


    public LoginController(DSLContext context, HL7Server hl7Server, CommunicationsController communicationsController) {
        this.communicationsController = communicationsController;
        this.context = context;
        this.hl7Server = hl7Server;
    }

    public void initialize() {
        loginSuccess = false;
        System.out.println("Initialize Login-Tab!");
        getPersonalData();
        loginButton.setDefaultButton(true);
        loginController = this;
    }

    /**
     * get the personal ID from the data base
     */
    public void getPersonalData() {
        personalIDs = context.selectFrom(StammdatenPersonal.STAMMDATEN_PERSONAL)
                .fetchInto(StammdatenPersonalRecord.class);
    }

    /**
     * get the current instance of the controller
     * @return this
     */
    public static LoginController getInstance() {
        return loginController;
    }

    public void setLoginButton() throws IOException {
        userID = Integer.parseInt(usernameField.getText());
        String password = passwordField.getText();
        for (StammdatenPersonalRecord personalID : personalIDs) {
            if (userID.equals(personalID.getPersonalId()) && password.equals(Integer.toString(personalID.getPasswort()))) {
                loginSuccess = true;
                OPOverviewController opOverviewController = new OPOverviewController(context);
                CaseOverviewController caseOverviewController = new CaseOverviewController(opOverviewController, context);
                PatientOverviewController patientOverviewController = new PatientOverviewController(caseOverviewController, context);
                OverviewController overviewController = new OverviewController(patientOverviewController, caseOverviewController, opOverviewController, context);
                Map<Class<?>, Supplier<Object>> map = new HashMap<>();
                map.put(MainController.class, () -> new MainController(context));
                map.put(CaseController.class, () -> new CaseController(context));
                map.put(OPController.class, () -> new OPController(opOverviewController, context));
                map.put(OverviewController.class, () -> overviewController);
                AdmissionController admissionController = new AdmissionController(overviewController, context);
                map.put(AdmissionController.class, () -> admissionController);
                map.put(PatientController.class, () -> new PatientController(context,admissionController ));

                map.put(PatientOverviewController.class, () -> patientOverviewController);
                map.put(CaseOverviewController.class, () -> caseOverviewController);
                map.put(OPOverviewController.class, () -> opOverviewController);
                map.put(CommunicationsController.class, () -> communicationsController);
                map.put(ProcedureController.class, () -> new ProcedureController(context));
                map.put(DiagnosisController.class, () -> new DiagnosisController(context));
                map.put(ProcedureOverviewController.class, () -> new ProcedureOverviewController(context));
                map.put(DICOMViewerController.class, () -> new DICOMViewerController(context));

                Parent root = ControllerInjection.load("/fxml/MainForm.fxml",
                        map
                );
                stage = (Stage) usernameField.getScene().getWindow();
                stage.setScene(new Scene(root));
                Screen screen = Screen.getPrimary();
                Rectangle2D bounds = screen.getVisualBounds();
                stage.setX(bounds.getMinX());
                stage.setY(bounds.getMinY());
                stage.setWidth(bounds.getWidth());
                stage.setHeight(bounds.getHeight());
                stage.setTitle("OPS");
                break;
            }
        }
        if (!loginSuccess) {
            JOptionPane.showMessageDialog(null, "Benutzername oder Passwort nicht korrekt!", "ACHTUNG", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    /**
     * get the stage of the current running window
     * @return stage
     */
    public Stage getStage() {
        return stage;
    }
}
