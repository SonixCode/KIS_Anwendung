package controller.overview.op;

import controller.DatabaseConnection;
import controller.Refreshable;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import model.db.jooq.tables.Fall;
import model.db.jooq.tables.Operation;
import model.db.jooq.tables.Patient;
import model.db.jooq.tables.records.FallRecord;
import model.db.jooq.tables.records.OperationRecord;
import model.db.jooq.tables.records.PatientRecord;
import org.jooq.DSLContext;
import util.ControllerInjection;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

@SuppressWarnings("unused")
public class OPOverviewController implements Refreshable {
    private DSLContext context;
    private int selectedFallID;

    @FXML
    private TableView<OperationRecord> opTable;
    @FXML
    private TableColumn<OperationRecord, Integer> opId;
    @FXML
    private TableColumn<OperationRecord, LocalDateTime> vorbereitungsbeginn;
    @FXML
    private TableColumn<OperationRecord, LocalDateTime> opEnde;
    @FXML
    private TableColumn<OperationRecord, String> statustyp;

    @FXML
    private void initialize() {
        System.out.println("Initialize OpOverviewController!");
        try {
            context = DatabaseConnection.getInstance().getContext();
            System.out.println("Connection successful");
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Failed to connect to database");
        }

        fetchAndSetAll();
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
        System.out.println("selectedFallID: " + selectedFallID);
        try {
            List<OperationRecord> op = context
                    .select(Operation.OPERATION.OP_ID, Operation.OPERATION.VORBEREITUNGSBEGINN, Operation.OPERATION.OP_ENDE, Operation.OPERATION.STATUSTYP)
                    .from(Operation.OPERATION)
                    .where(Operation.OPERATION.FALL_ID.eq(5))
                    .fetchInto(OperationRecord.class);
            // Create an ObservableList to store PatientRecord objects
            ObservableList<OperationRecord> opList = FXCollections.observableArrayList(op);
            System.out.println(opList);

            // Bind TableColumn properties
            opId.setCellValueFactory(new PropertyValueFactory<>("opId"));
            vorbereitungsbeginn.setCellValueFactory(new PropertyValueFactory<>("vorbereitungsbeginn"));
            opEnde.setCellValueFactory(new PropertyValueFactory<>("opEnde"));
            statustyp.setCellValueFactory(new PropertyValueFactory<>("statustyp"));

            opTable.setItems(opList);

            System.out.println("Daten erfolgreich in die Übersichtstabelle (cases) geladen.");

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error loading patients into ComboBox.");
        }
    }
}
