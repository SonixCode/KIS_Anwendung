package controller.overview.cases;

import controller.Refreshable;
import controller.admission.CaseController;
import controller.overview.op.OPOverviewController;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import javafx.util.Callback;
import model.db.jooq.tables.Fall;
import model.db.jooq.tables.records.FallRecord;
import org.jooq.DSLContext;
import util.ControllerInjection;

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

    @FXML
    private TableView<FallRecord> caseOPTable;
    @FXML
    private TableColumn<FallRecord, Integer> fallId;
    @FXML
    private TableColumn<FallRecord, LocalDateTime> aufnahme;
    @FXML
    private TableColumn<FallRecord, LocalDateTime> entlassung;
    @FXML
    private Button listDiagnosis;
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

    /**
     * Opens a window displaying diagnoses for the selected case.
     * @param actionEvent the triggering event
     */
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
        System.out.println("Ausgewählter Fall: " + clickedFall.getFallId());
    }

    /**
     * Fetches cases for a given patient ID and populates the table.
     * @param patientID the ID of the patient
     */
    public void fetchForPatient(int patientID){
        opOverviewController.fetchForFall(0);
        try {
            List<FallRecord> cases = context
                    .select(Fall.FALL.FALL_ID, Fall.FALL.AUFNAHMEDATUM, Fall.FALL.ENTLASSUNGSDATUM)
                    .from(Fall.FALL)
                    .where(Fall.FALL.PATIENTEN_ID.eq(patientID))
                    .fetchInto(FallRecord.class);
            ObservableList<FallRecord> caseList = FXCollections.observableArrayList(cases);
            System.out.println(caseList);

            fallId.setCellValueFactory(new PropertyValueFactory<>("fallId"));
            aufnahme.setCellValueFactory(new PropertyValueFactory<>("aufnahmedatum"));
            aufnahme.setCellFactory(createDateTimeCellFactory("yyyy-MM-dd HH:mm:ss"));
            entlassung.setCellValueFactory(new PropertyValueFactory<>("entlassungsdatum"));
            entlassung.setCellFactory(createDateTimeCellFactory("yyyy-MM-dd HH:mm:ss"));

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
    /**
     * Updates the case table for a given patient ID.
     * @param patID the patient ID
     */
    @FXML
    public void updateCaseTable(Integer patID){ //TODO: in caseController hinzufügen
        caseOPTable.getItems().clear();
        fetchForPatient(patID);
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
            FallRecord selectedCaseTable = caseOPTable.getSelectionModel().getSelectedItem();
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
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (NumberFormatException e) {
            System.out.println("Error parsing patient ID from ComboBox selection.");
            e.printStackTrace();
        }
    }

}
