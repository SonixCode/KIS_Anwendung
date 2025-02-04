package controller.overview.cases;

import controller.Refreshable;
import controller.admission.CaseController;
import controller.overview.op.OPOverviewController;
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
import model.db.jooq.tables.Diagnose;
import model.db.jooq.tables.Fall;
import model.db.jooq.tables.Operation;
import model.db.jooq.tables.Prozedur;
import model.db.jooq.tables.records.DiagnoseRecord;
import model.db.jooq.tables.records.FallRecord;
import model.db.jooq.tables.records.OperationRecord;
import model.db.jooq.tables.records.ProzedurRecord;
import javafx.util.Callback;
import model.db.jooq.tables.Fall;
import model.db.jooq.tables.records.FallRecord;
import org.jooq.DSLContext;
import util.ControllerInjection;

import javax.swing.*;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@SuppressWarnings({"unused", "Convert2MethodRef"})
public class CaseOverviewController{
    private final OPOverviewController opOverviewController;
    private final DSLContext context;
    private Parent root;
    private FallRecord selectedCaseTable;

    @FXML
    private TableView<FallRecord> caseOPTable;
    @FXML
    private TableColumn<FallRecord, Integer> fallId;
    @FXML
    private TableColumn<FallRecord, LocalDateTime> aufnahme;
    @FXML
    private TableColumn<FallRecord, LocalDateTime> entlassung;
    @FXML
    private TableColumn<FallRecord, String> statustyp;
    @FXML
    private TableColumn<FallRecord, String> planung;
    @FXML
    private Button listDiagnosis;
    @FXML
    public Button case_cancel;
    Integer fall_Id;



    /**
     * Constructor for CaseOverviewController.
     * @param opOverviewController the controller handling operation overview
     * @param context the database context for queries
     */
    public CaseOverviewController(OPOverviewController opOverviewController, DSLContext context) {
        this.opOverviewController = opOverviewController;
        this.context = context;
    }



    @FXML
    private void initialize() {
        System.out.println("Initialize CasesOverviewController!");
        caseOPTable.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
    }

    /**
     * Creates a cell factory for formatting LocalDateTime columns.
     * @param pattern the date format pattern
     * @return a callback for TableColumn cell formatting
     */
    private Callback<TableColumn<FallRecord, LocalDateTime>, TableCell<FallRecord, LocalDateTime>> createDateTimeCellFactory(String pattern) {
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

    public FallRecord getSelectedCase(){
        return selectedCaseTable;
    }

    public void setSelectedCase(FallRecord selectedCase){
        this.selectedCaseTable = selectedCase;
        System.out.println("selectedCaseTable:" + selectedCaseTable);
    }

    @FXML
    private void createAndShowDiagnosisWindow(ActionEvent actionEvent) {
        System.out.println("Opening Diagnosis Window...");

        try {
            // Get the selected case from the table
            FallRecord selectedCase = caseOPTable.getSelectionModel().getSelectedItem();
            if (selectedCase == null) {
                System.out.println("No case selected!");
                return;
            }

            // Pass the selected case ID (fallId) to the DiagnosisController
            Parent root = ControllerInjection.load("/fxml/PaneDiagnosisOverview.fxml",
                    DiagnosisController.class, () -> new DiagnosisController(context, selectedCase.getFallId()));

            // Open the Diagnosis window
            Stage stage = new Stage();
            stage.setTitle("Diagnosen für Fall-ID: " + selectedCase.getFallId());
            stage.setScene(new Scene(root));
            Screen screen = Screen.getPrimary();
            Rectangle2D bounds = screen.getVisualBounds();
            stage.setX(bounds.getMinX());
            stage.setY(bounds.getMinY());
            stage.setWidth(bounds.getWidth());
            stage.setHeight(bounds.getHeight());
            stage.show();
            stage.show();

            System.out.println("Diagnosis window opened for Fall ID: " + selectedCase.getFallId());
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error opening Diagnosis window.");
        }
    }

    /**
     * Handles the selection of a row in the table.
     * @param clickedFall the selected case record
     */
    private void handleRowSelection(FallRecord clickedFall) {
        opOverviewController.fetchForFall(clickedFall.getFallId());
        setSelectedCase(clickedFall);
    }

    /**
     * Fetches cases for a given patient ID and populates the table.
     * @param patientID the ID of the patient
     */
    public void fetchForPatient(int patientID){
        opOverviewController.fetchForFall(0);
        try {
            List<FallRecord> cases = context
                    .select(Fall.FALL.FALL_ID, Fall.FALL.AUFNAHMEDATUM, Fall.FALL.ENTLASSUNGSDATUM, Fall.FALL.STORNIERT, Fall.FALL.PATIENTEN_ID, Fall.FALL.STATUSTYP)
                    .from(Fall.FALL)
                    .where(Fall.FALL.PATIENTEN_ID.eq(patientID))
                    .fetchInto(FallRecord.class);
            ObservableList<FallRecord> caseList = FXCollections.observableArrayList(cases);

            fallId.setCellValueFactory(new PropertyValueFactory<>("fallId"));
            aufnahme.setCellValueFactory(new PropertyValueFactory<>("aufnahmedatum"));
            aufnahme.setCellFactory(createDateTimeCellFactory("yyyy-MM-dd HH:mm:ss"));
            entlassung.setCellValueFactory(new PropertyValueFactory<>("entlassungsdatum"));
            entlassung.setCellFactory(createDateTimeCellFactory("yyyy-MM-dd HH:mm:ss"));
            planung.setCellValueFactory(cellData -> {
                int value = cellData.getValue().getStorniert();
                System.out.println("Storniert: " + value);
                String displayedValue = (value == 0) ? "planmäßig" : "storniert";
                return new SimpleStringProperty(displayedValue);
            });
            statustyp.setCellValueFactory(new PropertyValueFactory<>("typ"));
            caseOPTable.setItems(caseList);

            System.out.println("Daten erfolgreich in die Übersichtstabelle (cases) geladen.");

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error loading patients into ComboBox.");
        }
        caseOPTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                handleRowSelection(newValue);
            }
        });
    }

    @FXML
    public void updateCaseTable(FallRecord selectedCase){
        opOverviewController.updateOperationTable(selectedCase.getFallId()); //TODO: beim stornieren des Patienten wird die OP Tabelle nicht aktualisiert, aber die Daten korrekt in die OP Tabelle geladen
        fetchForPatient(selectedCase.getPatientenId());
    }
    /**
     * Clears the case table.
     */
    public void clearTable(){
        opOverviewController.fetchForFall(0);
    }


    /**
     * edite the case
     */
    @FXML
    void EditeCase() {
        System.out.println("Editing Fall/OP Window!");

        try {
            // Get the selected patient from the ComboBox
            selectedCaseTable = caseOPTable.getSelectionModel().getSelectedItem();
            int caseId = selectedCaseTable.getFallId();
            List<FallRecord> cases = context
                    .select(Fall.FALL.FALL_ID, Fall.FALL.PATIENTEN_ID)
                    .from(Fall.FALL)
                    .where(Fall.FALL.FALL_ID.eq(caseId))
                    .fetchInto(FallRecord.class);
            FallRecord selectedCase = cases.get(0);
            System.out.println("Clicked Fall to edit: " + selectedCase);

            // Load the new window for creating a case
            Parent root = ControllerInjection.load("/fxml/PaneCaseTemp.fxml",
                    Map.of(CaseController.class, () -> new CaseController(this, selectedCase.getPatientenId(), selectedCase.getFallId(), context))); // Pass the patient ID to the CaseController
            Stage stage = new Stage();
            stage.setTitle("Fall anlegen");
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

    @FXML
    private void cancelCase() {
        selectedCaseTable = caseOPTable.getSelectionModel().getSelectedItem();
        if (selectedCaseTable == null){
            JOptionPane.showMessageDialog(null, "Bitte wähle einen Fall aus!", "ACHTUNG", JOptionPane.INFORMATION_MESSAGE);
        }
        else{
            int result = JOptionPane.showConfirmDialog(
                    null,
                    "Beim Stornieren dieses Falls werden auch alle zugehörigen OPs, Diagnosen und Prozeduren storniert.\nFortfahren?",
                    "Bestätigung",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );
            if (result == JOptionPane.YES_OPTION) {
                if (selectedCaseTable.getStorniert() == 0) {
                    System.out.println("Fall: " + selectedCaseTable.getFallId());
                    selectedCaseTable.setStorniert((byte) 1);
                    selectedCaseTable.store();

                    List<DiagnoseRecord> diagnosis = context.selectFrom(Diagnose.DIAGNOSE)
                            .where(Diagnose.DIAGNOSE.FALL_ID.eq(selectedCaseTable.getFallId()))
                            .fetchInto(DiagnoseRecord.class);
                    //cancel all diagnosis related to the to be canceled case
                    ObservableList<DiagnoseRecord> diagnosisList = FXCollections.observableArrayList(diagnosis);

                    if (!diagnosisList.isEmpty()) {
                        for (DiagnoseRecord diagnoseRecord : diagnosisList) {
                            diagnoseRecord.setStorniert((byte) 1);
                            diagnoseRecord.store();
                        }
                    }

                    //cancel all operations related to the to be canceled case
                    List<OperationRecord> operations = context.selectFrom(Operation.OPERATION)
                            .where(Operation.OPERATION.FALL_ID.eq(selectedCaseTable.getFallId()))
                            .fetchInto(OperationRecord.class);
                    ObservableList<OperationRecord> opList = FXCollections.observableArrayList(operations);
                    if (!opList.isEmpty()) {
                        for (OperationRecord operationRecord : opList) {
                            operationRecord.setStorniert((byte) 1);
                            operationRecord.store();

                            //cancel all procedures related to the to be canceled operation
                            List<ProzedurRecord> procedures = context.selectFrom(Prozedur.PROZEDUR)
                                    .where(Prozedur.PROZEDUR.OP_ID.eq(operationRecord.getOpId()))
                                    .fetchInto(ProzedurRecord.class);

                            ObservableList<ProzedurRecord> procedureList = FXCollections.observableArrayList(procedures);
                            if (!procedureList.isEmpty()) {
                                for (ProzedurRecord prozedurRecord : procedureList) {
                                    prozedurRecord.setStorniert((byte) 1);
                                    prozedurRecord.store();
                                }
                            }
                        }
                    }


                    System.out.println("storniert: " + selectedCaseTable.getStorniert());
                    System.out.println("Cancel Case!");

                    updateCaseTable(selectedCaseTable);
                }
                else{
                    JOptionPane.showMessageDialog(null, "Der Fall ist bereits storniert!", "ACHTUNG", JOptionPane.INFORMATION_MESSAGE);
                };
            }


        };
    }


}
