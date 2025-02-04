package controller.overview.op;

import controller.Refreshable;
import controller.admission.OPController;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Callback;
import model.db.jooq.tables.Fall;
import model.db.jooq.tables.Operation;
import model.db.jooq.tables.Prozedur;
import model.db.jooq.tables.records.FallRecord;
import model.db.jooq.tables.records.OperationRecord;
import model.db.jooq.tables.records.ProzedurRecord;
import org.jooq.DSLContext;
import util.ControllerInjection;

import javax.swing.*;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@SuppressWarnings("unused")
public class OPOverviewController  {
    @FXML
    public Button op_cancel;
    @FXML
    public Button btnProc;

    private DSLContext context;
    private int selectedFallID = 0;
    private OperationRecord selectedOperation;
    public int selectedPatId;

    @FXML
    private TableView<OperationRecord> opTable;
    @FXML
    private TableColumn<OperationRecord, Integer> opId;
    @FXML
    private TableColumn<OperationRecord, LocalDateTime> vorbereitungsbeginn;
    @FXML
    private TableColumn<OperationRecord, LocalDateTime> opEnde;
    @FXML
    private TableColumn<OperationRecord, String> planung;

    public OPOverviewController(DSLContext context) {
        this.context = context;
    }

    @FXML
    private void initialize() {
        opTable.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        System.out.println("Initialize OpOverviewController!");
    }

    private Callback<TableColumn<OperationRecord, LocalDateTime>, TableCell<OperationRecord, LocalDateTime>> createDateTimeCellFactory(String pattern) {
        return column -> new TableCell<>() {
            private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);

            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.format(formatter));
                }
            }
        };
    }
    @FXML
    private void createAndShowProcedureWindow(ActionEvent actionEvent) {
        System.out.println("New Procedure Window!");
        try {
            Parent root = ControllerInjection.load("/fxml/PaneProzedurOverview.fxml",
                    ProcedureOverviewController.class, () -> new ProcedureOverviewController(selectedOperation.getOpId(), context));
            Stage stage = new Stage();
            stage.setTitle("Prozeduren");
            stage.setScene(new Scene(root));
            Screen screen = Screen.getPrimary();
            Rectangle2D bounds = screen.getVisualBounds();
            stage.setX(bounds.getMinX());
            stage.setY(bounds.getMinY());
            stage.setWidth(bounds.getWidth());
            stage.setHeight(bounds.getHeight());
            stage.show();
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void cancelOperation() {
        if (selectedOperation == null){
            JOptionPane.showMessageDialog(null, "Bitte wähle eine OP aus!", "ACHTUNG", JOptionPane.INFORMATION_MESSAGE);
        }
        else{
            int result = JOptionPane.showConfirmDialog(
                    null,
                    "Beim Stornieren dieser OP werden auch alle Prozeduren dieser OP storniert.\nFortfahren?",
                    "Bestätigung",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );
            if (result == JOptionPane.YES_OPTION) {
                if (selectedOperation.getStorniert() == 0) {
                    System.out.println("OP: " + selectedOperation.getOpId());
                    selectedOperation.setStorniert((byte) 1);
                    selectedOperation.store();

                    List<ProzedurRecord> procedures = context.select(Prozedur.PROZEDUR)
                            .from(model.db.jooq.tables.Prozedur.PROZEDUR)
                            .where(Prozedur.PROZEDUR.OP_ID.eq(selectedOperation.getOpId()))
                            .fetchInto(ProzedurRecord.class);
                    //cancel all procedures related to the to be canceled operation
                    ObservableList<ProzedurRecord> procedureList = FXCollections.observableArrayList(procedures);
                    for (ProzedurRecord prozedurRecord : procedureList) {
                        prozedurRecord.setStorniert((byte) 1);
                        prozedurRecord.store();
                    }
                    System.out.println("storniert: " + selectedOperation.getStorniert());
                    System.out.println("Cancel Operation!");
                    updateOperationTable(selectedOperation.getFallId());
                }
                else{
                    JOptionPane.showMessageDialog(null, "Die OP ist bereits storniert!", "ACHTUNG", JOptionPane.INFORMATION_MESSAGE);
                };
            }


        };
    }

    @FXML
    public void updateOperationTable(Integer fallID){
        opTable.getItems().clear();
        fetchForFall(fallID);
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
                    .select(Operation.OPERATION.OP_ID, Operation.OPERATION.FALL_ID, Operation.OPERATION.VORBEREITUNGSBEGINN, Operation.OPERATION.OP_ENDE, Operation.OPERATION.STORNIERT)
                    .from(Operation.OPERATION)
                    .where(Operation.OPERATION.FALL_ID.eq(fallID))
                    .fetchInto(OperationRecord.class);

            ObservableList<OperationRecord> opList = FXCollections.observableArrayList(op);
            System.out.println(opList);

            // Bind TableColumn properties
            opId.setCellValueFactory(new PropertyValueFactory<>("opId"));
            vorbereitungsbeginn.setCellValueFactory(new PropertyValueFactory<>("vorbereitungsbeginn"));
            vorbereitungsbeginn.setCellFactory(createDateTimeCellFactory("yyyy-MM-dd HH:mm:ss"));

            opEnde.setCellValueFactory(new PropertyValueFactory<>("opEnde"));
            opEnde.setCellFactory(createDateTimeCellFactory("yyyy-MM-dd HH:mm:ss"));

            planung.setCellValueFactory(cellData -> {
                int value = cellData.getValue().getStorniert();
                System.out.println("Storniert: " + value);
                String displayedValue = (value == 0) ? "planmäßig" : "storniert";
                return new SimpleStringProperty(displayedValue);
            });

            opTable.setItems(opList);

            System.out.println("Daten erfolgreich in die Übersichtstabelle (ops) geladen.");

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Daten nicht erfolgreich in die Übersichtstabelle (ops) geladen.");
        }
    }

    @FXML
    void op_editing() {
        System.out.println("Editing OP Window!");

        try {
            OperationRecord selectedOpTable = opTable.getSelectionModel().getSelectedItem();
            int opId = selectedOpTable.getOpId();
            System.out.println("opId: " + opId);
            List<OperationRecord> operations = context
                    .selectFrom(Operation.OPERATION)
                    .where(Operation.OPERATION.OP_ID.eq(opId))
                    .fetchInto(OperationRecord.class);

            Integer fallID = operations.get(0).getFallId();
            List<FallRecord> cases = context
                    .selectFrom(Fall.FALL)
                    .where(Fall.FALL.FALL_ID.eq(fallID))
                    .fetchInto(FallRecord.class);
            Integer patID = cases.get(0).getPatientenId();

            if (selectedOpTable == null) {
                System.out.println("No op selected!");
                return;
            }
            OperationRecord selectedOp = operations.get(0);
            System.out.println("Clicked op to edit: " + selectedOp);

            // Load the new window for creating a case
            Parent root = ControllerInjection.load("/fxml/PaneOpTemp.fxml",
                    Map.of(OPController.class, () -> new OPController(this, selectedOp.getOpId(), patID, context)));
            Stage stage = new Stage();
            stage.setTitle("OP bearbeiten");
            stage.setScene(new Scene(root));
            Screen screen = Screen.getPrimary();
            Rectangle2D bounds = screen.getVisualBounds();
            stage.setX(bounds.getMinX());
            stage.setY(bounds.getMinY());
            stage.setWidth(bounds.getWidth());
            stage.setHeight(bounds.getHeight());
            stage.show();
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (NumberFormatException e) {
            System.out.println("Error parsing patient ID from ComboBox selection.");
            e.printStackTrace();
        }
    }
}
