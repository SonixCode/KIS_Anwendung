package controller.overview.op;
import controller.Refreshable;
import controller.admission.PatExample;
import controller.admission.PatientController;
import controller.admission.ProcedureController;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import model.db.jooq.tables.Prozedur;
import model.db.jooq.tables.records.OperationRecord;
import model.db.jooq.tables.records.ProzedurRecord;
import model.db.jooq.tables.records.StammdatenOpsKatalogRecord;
import org.jooq.DSLContext;
import util.ControllerInjection;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@SuppressWarnings("unused")
public class ProcedureOverviewController implements Refreshable /*, EditController<POJO>*/ {
	private DSLContext context;
	private int opID;
	private ProzedurRecord selectedProcedure;
	@FXML
	private TableView<ProzedurRecord> procedureTable;
	@FXML
	private TableColumn<ProzedurRecord, Integer> columnProzedurId;
	@FXML
	private TableColumn<OperationRecord, Integer> columnOpId;
	@FXML
	private TableColumn<StammdatenOpsKatalogRecord, String> columnOpsCode;
	//@FXML
	//private TableColumn<StammdatenOpsKatalogRecord, String> columnOpsCodeDesc;
	@FXML
	private TableColumn<ProzedurRecord, LocalDateTime> procedureDate;




	public ProcedureOverviewController(Integer opID, DSLContext context) {
		this.opID = opID;
		this.context = context;
	}
	public ProcedureOverviewController(DSLContext context) {
		this.context = context;
	}


    @FXML
	private void initialize() {
    	loadData();
		procedureTable.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
		System.out.println("Initialize ProcedureOverview-Tab!");
    }

	@FXML
	private void loadData(){
		List<ProzedurRecord> procedures = context.select(Prozedur.PROZEDUR.PROZEDUR_ID, Prozedur.PROZEDUR.OP_ID, Prozedur.PROZEDUR.OPS_CODE, Prozedur.PROZEDUR.PROZEDUR_DATUM)
				.from(model.db.jooq.tables.Prozedur.PROZEDUR)
				.where(Prozedur.PROZEDUR.OP_ID.eq(opID))
				.fetchInto(ProzedurRecord.class);
		ObservableList<ProzedurRecord> procedureList = FXCollections.observableArrayList(procedures);

		columnProzedurId.setCellValueFactory(new PropertyValueFactory<>("prozedurId"));
		columnOpId.setCellValueFactory(new PropertyValueFactory<>("opId"));
		columnOpsCode.setCellValueFactory(new PropertyValueFactory<>("opsCode"));
		procedureDate.setCellValueFactory(new PropertyValueFactory<>("prozedurDatum"));

		procedureTable.setItems(procedureList);

		//TODO: ggf noch die OPS ERläuterung?

		System.out.println("Daten erfolgreich in die Tabelle (procedure) geladen.");
	}

	private void handleRowSelection(ProzedurRecord clickedProcedure) {
		this.setSelectedProcedure(clickedProcedure);
		System.out.println("Ausgewählte OP: " + clickedProcedure.getOpId());
	}

	private void setSelectedProcedure(ProzedurRecord procedure) {
		this.selectedProcedure = procedure;
	}

	@FXML
	private void editProcedure() {
		System.out.println("Editing procedure...");

		try {
			// Get the selected procedure
			ProzedurRecord selectedProcedure = procedureTable.getSelectionModel().getSelectedItem();
			if (selectedProcedure == null) {
				System.out.println("No procedure selected!");
				return;
			}

			Parent root = ControllerInjection.load("/fxml/PaneProzedurTemp.fxml",

					ProcedureController.class, () -> new ProcedureController(context, selectedProcedure.getProzedurId())); // Pass Patient_ID to PatientController


			Stage stage = new Stage();
			stage.setTitle("Edit Procedure");
			stage.setScene(new Scene(root));
			stage.show();
		} catch (IOException e) {
			e.printStackTrace();
		} catch (NumberFormatException e) {
			System.out.println("Error parsing Procedure_ID.");
			e.printStackTrace();
		}
	}
	@FXML
	private void createProcedure() {
		System.out.println("Create procedure!");
	}

	@Override
	public void fetchAndSetAll() {
	}
}
