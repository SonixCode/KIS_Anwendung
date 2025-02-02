package controller.overview.cases;

import controller.Refreshable;
import controller.admission.CaseController;
import controller.admission.ProcedureController;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Callback;
import model.db.jooq.tables.Diagnose;
import model.db.jooq.tables.records.DiagnoseRecord;
import model.db.jooq.tables.records.ProzedurRecord;
import org.jooq.DSLContext;
import util.ControllerInjection;

import javax.swing.*;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@SuppressWarnings("unused")
public class DiagnosisController /*, EditController<POJO>*/{
	@FXML
	private TableView<DiagnoseRecord> diagnosisTable;

	@FXML
	private TableColumn<DiagnoseRecord, Integer> Diagnose_col;

	@FXML
	private TableColumn<DiagnoseRecord, String> Hinweise_col;

	@FXML
	private TableColumn<DiagnoseRecord, Integer> case_col;

	@FXML
	private TableColumn<DiagnoseRecord, Integer> op_id_col;

	@FXML
	private TableColumn<DiagnoseRecord, String> ops_cod_col;

	@FXML
	private TableColumn<DiagnoseRecord, String> statusTy_col;
	@FXML
	private TableColumn<DiagnoseRecord, String> planung;

	private  DSLContext context;
	private Integer fall_Id;

	private Parent root;
	private DiagnoseRecord diagnoseRecord;




	public DiagnosisController(DSLContext context, Integer fall_Id){
		this.context = context;
		this.fall_Id = fall_Id;
	}


	@FXML
	private void initialize() {
		System.out.println("Initialize Diagnosis-Tab!");

		if (fall_Id != null) {
			configureTableColumns();
			fetchAndPopulateTable(fall_Id);
		} else {
			System.out.println("No Fall ID provided; cannot load diagnoses.");
		}
	}

	@FXML
	private void editeDiagnosis(ActionEvent event){
		System.out.println("edite Diagnosis!");
		System.out.println("Diagnose Window!");
		diagnoseRecord = diagnosisTable.getSelectionModel().getSelectedItem();
		try {
			root = ControllerInjection.load("/fxml/PaneDiagnoseTemp.fxml",
					controller.admission.DiagnosisController.class, () -> new controller.admission.DiagnosisController(context,diagnoseRecord.getDiagnoseId(), this));
			Stage stage = new Stage();
			stage.setTitle("Diagnose");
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



	/**
	 * Configures the table columns to map properties from the DiagnoseRecord class.
	 */
	private void configureTableColumns() {
		Diagnose_col.setCellValueFactory(new PropertyValueFactory<>("diagnoseId"));
		Hinweise_col.setCellValueFactory(new PropertyValueFactory<>("freitext"));
		case_col.setCellValueFactory(new PropertyValueFactory<>("fallId"));
		op_id_col.setCellValueFactory(new PropertyValueFactory<>("opId"));
		ops_cod_col.setCellValueFactory(new PropertyValueFactory<>("icd10Code"));
		statusTy_col.setCellValueFactory(new PropertyValueFactory<>("diagnoseTyp"));
		planung.setCellValueFactory(cellData -> {
			int value = cellData.getValue().getStorniert();
			System.out.println("Storniert: " + value);
			String displayedValue = (value == 0) ? "planmäßig" : "storniert";
			return new SimpleStringProperty(displayedValue);
		});
	}

	@FXML
	private void cancelDiagnosis() {
		diagnoseRecord = diagnosisTable.getSelectionModel().getSelectedItem();
		if (diagnoseRecord == null){
			JOptionPane.showMessageDialog(null, "Bitte wähle eine Diagnose aus!", "ACHTUNG", JOptionPane.INFORMATION_MESSAGE);
		}
		else{
			if (diagnoseRecord.getStorniert() == 0) {
				System.out.println("Prozedur: " + diagnoseRecord.getDiagnoseId());
				diagnoseRecord.setStorniert((byte) 1);
				diagnoseRecord.store();
				System.out.println("storniert: " + diagnoseRecord.getStorniert());
				System.out.println("Cancel Operation!");
				diagnosisTable.getItems().clear();
				fetchAndPopulateTable(fall_Id);
			}
			else{
				JOptionPane.showMessageDialog(null, "Die Prozedur ist bereits storniert!", "ACHTUNG", JOptionPane.INFORMATION_MESSAGE);
			};

		};
	}

	/**
	 * Fetches diagnoses for the given case ID and populates the table.
	 *
	 * @param caseId The ID of the case to fetch diagnoses for.
	 */
	public void fetchAndPopulateTable(int caseId) {
		try {
			// Fetch diagnoses from the database for the given case ID
			List<DiagnoseRecord> diagnoses = context.selectFrom(Diagnose.DIAGNOSE)
					.where(Diagnose.DIAGNOSE.FALL_ID.eq(caseId))
					.fetchInto(DiagnoseRecord.class);

			// Populate the table with the retrieved diagnoses
			ObservableList<DiagnoseRecord> diagnosisList = FXCollections.observableArrayList(diagnoses);
			diagnosisTable.setItems(diagnosisList); // TODO: check why diagnosisTable null here

			System.out.println("Diagnoses loaded successfully for Fall ID: " + caseId);
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("Error loading diagnoses for Fall ID: " + caseId);
		}
	}

}
