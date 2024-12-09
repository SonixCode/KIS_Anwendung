package controller;

import controller.admission.*;
import controller.communication.CommunicationsController;
import controller.overview.OverviewController;
import controller.overview.PatientOverviewController;
import controller.overview.cases.CaseOverviewController;
import controller.overview.op.OPOverviewController;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.db.jooq.tables.Fall;
import model.db.jooq.tables.Operation;
import model.db.jooq.tables.Patient;
import model.db.jooq.tables.StammdatenPersonal;
import model.db.jooq.tables.records.PatientRecord;
import model.db.jooq.tables.records.StammdatenPersonalRecord;
import org.jooq.DSLContext;
import util.ControllerInjection;

import javax.swing.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public class LoginController {
    private DSLContext context;
    private List<StammdatenPersonalRecord> personalIDs;

    @FXML
    private Button loginButton;
    @FXML
    private TextField usernameField;
    @FXML
    private TextField passwordField;

    public static LoginController loginController;
    public static Integer userID;          //TODO: globale Variable ggf ändern


    public LoginController(DSLContext context) {
        this.context = context;
    }

    public void initialize() {
        System.out.println("Initialize Login-Tab!");
        getPersonalData();
        loginButton.setDefaultButton(true);
    }


    public List<StammdatenPersonalRecord> getPersonalData() {
        personalIDs = context.selectFrom(StammdatenPersonal.STAMMDATEN_PERSONAL)
                .fetchInto(StammdatenPersonalRecord.class);
        System.out.println(personalIDs);
        return personalIDs;
    }

    public static LoginController getInstance() {
        return loginController;
    }

    public void setLoginButton() {
        userID = Integer.parseInt(usernameField.getText());
        try {
            for (StammdatenPersonalRecord personalID : personalIDs) {
                if (userID.equals(personalID.getPersonalId()) && passwordField.getText().equals(Integer.toString(personalID.getPasswort()))) {

                    OPOverviewController opOverviewController = new OPOverviewController(context);
                    CaseOverviewController caseOverviewController = new CaseOverviewController(opOverviewController, context);
                    PatientOverviewController patientOverviewController = new PatientOverviewController(caseOverviewController, context);
                    Map<Class<?>, Supplier<Object>> map = new HashMap<>();
                    map.put(MainController.class, () -> new MainController(context));
                    map.put(AdmissionController.class, () -> new AdmissionController(context));
                    map.put(CaseController.class, () -> new CaseController(context));
                    map.put(OPController.class, () -> new OPController(context));
                    map.put(PatientController.class, () -> new PatientController(context));
                    map.put(OverviewController.class, () -> new OverviewController(patientOverviewController, context));
                    map.put(PatientOverviewController.class, () -> patientOverviewController);
                    map.put(CaseOverviewController.class, () -> caseOverviewController);
                    map.put(OPOverviewController.class, () -> opOverviewController);
                    map.put(CommunicationsController.class, () -> new CommunicationsController(context));
                    map.put(ProcedureController.class, () -> new ProcedureController(context));
                    map.put(DiagnosisController.class, () -> new DiagnosisController(context));


                    Parent root = ControllerInjection.load("/fxml/MainForm.fxml",
                            map
                    );

                    Stage stage = (Stage) usernameField.getScene().getWindow();
                    stage.setScene(new Scene(root));
                    stage.setTitle("Hauptseite");
                    break;
                }
                else{
                    JOptionPane.showMessageDialog(null, "Benutzername oder Passwort nicht korrekt!", "ACHTUNG", JOptionPane.INFORMATION_MESSAGE);
                    break;
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
            //errorMessage.setText("Fehler beim Laden der Hauptseite.");
        }
    }

    public String getUser(){
        String username = usernameField.getText();
        return username;
    }
}
