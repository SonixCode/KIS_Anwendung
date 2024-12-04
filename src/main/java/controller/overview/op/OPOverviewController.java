package controller.overview.op;

import controller.DatabaseConnection;
import controller.Refreshable;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.SelectionMode;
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

import javax.swing.*;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

@SuppressWarnings("unused")
public class OPOverviewController implements Refreshable {
    private DSLContext context;
    private int selectedFallID;
    private OperationRecord selectedOperation;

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
    private TableColumn<OperationRecord, String> planung;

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
        opTable.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
    }

    @FXML
    private void cancelOperation() {
        if (selectedOperation == null){
            JOptionPane.showMessageDialog(null, "Bitte wähle einen Fall aus!", "ACHTUNG", JOptionPane.INFORMATION_MESSAGE);
        }
        else{
            if (selectedOperation.getStorniert() == 0) {
                System.out.println("OP: " + selectedOperation.getOpId());
                selectedOperation.setStorniert((byte) 1);
                selectedOperation.store();
                System.out.println("storniert: " + selectedOperation.getStorniert());
                System.out.println("Cancel Operation!");
            }
            else{
                JOptionPane.showMessageDialog(null, "Der Fall ist bereits storniert!", "ACHTUNG", JOptionPane.INFORMATION_MESSAGE);
            };

        };
    }

    private void handleRowSelection(OperationRecord clickedOperation) {
        this.setSelectedOperation(clickedOperation);
        System.out.println("Ausgewählte OP: " + clickedOperation.getOpId());
    }

    private void setSelectedOperation(OperationRecord operation) {
        this.selectedOperation = operation;
    }


    public void fetchForFall(int fallID) {
        opTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                handleRowSelection(newValue);
            }
        });
        try {
            List<OperationRecord> op = context
                    .select(Operation.OPERATION.OP_ID, Operation.OPERATION.VORBEREITUNGSBEGINN, Operation.OPERATION.OP_ENDE, Operation.OPERATION.STATUSTYP, Operation.OPERATION.STORNIERT)
                    .from(Operation.OPERATION)
                    .where(Operation.OPERATION.FALL_ID.eq(fallID))
                    .fetchInto(OperationRecord.class);
            // Create an ObservableList to store PatientRecord objects
            ObservableList<OperationRecord> opList = FXCollections.observableArrayList(op);
            System.out.println(opList);

            // Bind TableColumn properties
            opId.setCellValueFactory(new PropertyValueFactory<>("opId"));
            vorbereitungsbeginn.setCellValueFactory(new PropertyValueFactory<>("vorbereitungsbeginn"));
            opEnde.setCellValueFactory(new PropertyValueFactory<>("opEnde"));
            statustyp.setCellValueFactory(new PropertyValueFactory<>("statustyp"));
            planung.setCellValueFactory(cellData -> {
                int wert = cellData.getValue().getStorniert(); // Annahme: getStorniert() liefert 0 oder 1
                String anzeigeWert = (wert == 0) ? "geplant" : "storniert";
                return new SimpleStringProperty(anzeigeWert);
            });

            opTable.setItems(opList);

            System.out.println("Daten erfolgreich in die Übersichtstabelle (ops) geladen.");

        } catch (Exception e) {
            e.printStackTrace();

        }
    }

    @Override
    public void fetchAndSetAll() {

    }
}
