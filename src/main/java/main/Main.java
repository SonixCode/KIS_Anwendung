package main;

import atlantafx.base.theme.*;
import controller.MainController;
import controller.admission.AdmissionController;
import controller.admission.CaseController;
import controller.admission.OPController;
import controller.admission.ProcedureController;
import controller.communication.CommunicationsController;
import controller.overview.OverviewController;
import controller.overview.PatientOverviewController;
import controller.overview.StationOverviewController;
import controller.overview.caseop.CaseOPOverviewController;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import util.ControllerInjection;

import java.util.Map;


@SuppressWarnings("Convert2MethodRef")
public class Main extends Application {

    private Parent root;

    public static void main(String[] args) {
        Application.launch(Main.class, args);
    }

    @Override
    public void init() throws Exception {
        root = ControllerInjection.load("/fxml/MainForm.fxml",
                Map.of(
                        MainController.class, () -> new MainController(),
                        AdmissionController.class, () -> new AdmissionController(),
                        CaseController.class, () -> new CaseController(),
                        OPController.class, () -> new OPController(),

                        OverviewController.class, () -> new OverviewController(),
                        PatientOverviewController.class, () -> new PatientOverviewController(),
                        CaseOPOverviewController.class, () -> new CaseOPOverviewController(),
                        StationOverviewController.class, () -> new StationOverviewController(),

                        CommunicationsController.class, () -> new CommunicationsController()
                )
        );
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        // All the predefined themes
//        Theme theme = new PrimerLight();
//        Theme theme = new PrimerDark();
//        Theme theme = new NordLight();
//        Theme theme = new NordDark();
//        Theme theme = new Dracula();
        Theme theme = new CupertinoLight();
//        Theme theme = new CupertinoDark();
        Application.setUserAgentStylesheet(theme.getUserAgentStylesheet());

        primaryStage.setTitle("eHealth Praktikum GUI");
        primaryStage.setScene(new Scene(root));
        primaryStage.show();
        OPController opController = new OPController();
        opController.initialize();
        opController.createOP();

        ProcedureController procedureController = new ProcedureController();
        procedureController.initialize();
        procedureController.createProcedure();
    }

    @Override
    public void stop() {
    }

}