package main;

import atlantafx.base.theme.*;
import controller.MainController;
import controller.admission.AdmissionController;
import controller.admission.CaseController;
import controller.admission.OPController;
import controller.communication.CommunicationsController;
import controller.overview.OverviewController;
import controller.overview.PatientOverviewController;
import controller.overview.op.OPOverviewController;
import controller.overview.cases.CaseOverviewController;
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
        OPOverviewController opOverviewController = new OPOverviewController();
        CaseOverviewController caseOverviewController = new CaseOverviewController(opOverviewController);
        PatientOverviewController patientOverviewController = new PatientOverviewController(caseOverviewController);

        root = ControllerInjection.load("/fxml/MainForm.fxml",
                Map.of(
                        MainController.class, () -> new MainController(),
                        AdmissionController.class, () -> new AdmissionController(),
                        CaseController.class, () -> new CaseController(),
                        OPController.class, () -> new OPController(),

                        OverviewController.class, () -> new OverviewController(patientOverviewController),


                        PatientOverviewController.class, () -> patientOverviewController,
                        CaseOverviewController.class, () -> caseOverviewController,
                        OPOverviewController.class, () -> opOverviewController,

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

    }


    @Override
    public void stop() {
    }

}