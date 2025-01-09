package main;

import atlantafx.base.theme.*;
import controller.DatabaseConnection;
import controller.LoginController;
import controller.MainController;
import controller.admission.AdmissionController;
import controller.admission.CaseController;
import controller.admission.OPController;
import controller.communication.CommunicationsController;
import controller.communication.HL7Server;
import controller.overview.OverviewController;
import controller.overview.PatientOverviewController;
import controller.overview.op.OPOverviewController;
import controller.overview.cases.CaseOverviewController;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.jooq.DSLContext;
import util.ControllerInjection;

import java.sql.SQLException;
import java.util.Map;


@SuppressWarnings("Convert2MethodRef")
public class Main extends Application {
    public DSLContext context;
    private HL7Server hl7Server;
    private Parent root;
    private static final String DB_URL = "jdbc:mariadb://dbstudents01.imi.uni-luebeck.de:3306/pmiw24ops_v01";
    private static final String DB_USER = "pmiw24ops";
    private static final String DB_PASSWORD = "]LGK)EnlV9vKzd63";
    private static Main main;


    public static void main(String[] args) {

        Application.launch(Main.class, args);
    }

    @Override
    public void init() throws Exception {
        main = this;
        try {
            context = DatabaseConnection.getInstance().getContext();
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Failed to connect to database");
        }

        hl7Server = new HL7Server();
        hl7Server.startServer();

    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        root = ControllerInjection.load("/fxml/LoginForm.fxml",
                Map.of(
                        LoginController.class, () -> new LoginController(context)

                )
        );
        // All the predefined themes
//        Theme theme = new PrimerLight();
//        Theme theme = new PrimerDark();
//        Theme theme = new NordLight();
//        Theme theme = new NordDark();
//        Theme theme = new Dracula();
        Theme theme = new CupertinoLight();
//        Theme theme = new CupertinoDark();
        Application.setUserAgentStylesheet(theme.getUserAgentStylesheet());

        CommunicationsController communicationsController = new CommunicationsController(
                context,
                hl7Server.getServerAddress(),
                hl7Server.getServerPort()
        );

        root = ControllerInjection.load("/fxml/LoginForm.fxml",
                Map.of(
                        LoginController.class, () -> new LoginController(context, hl7Server),
                        CommunicationsController.class, () -> communicationsController
                )
        );

        primaryStage.setTitle("eHealth Praktikum GUI");
        primaryStage.setScene(new Scene(root));
        primaryStage.show();

    }

    @Override
    public void stop() {
        System.out.println("stage: " + LoginController.getInstance().getStage());
        LoginController.getInstance().getStage().close();
    }

    public static Main getInstance() {
        return main;
        System.out.println("Closing app");

        // Остановка HL7 сервера перед закрытием приложения
        if (hl7Server != null) {
            hl7Server.stopServer();
        }
    }
}