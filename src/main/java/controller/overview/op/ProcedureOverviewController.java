package controller.overview.op;

import controller.Refreshable;
import controller.admission.ProcedureController;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Callback;
import model.db.jooq.tables.Prozedur;
import model.db.jooq.tables.records.OperationRecord;
import model.db.jooq.tables.records.ProzedurRecord;
import model.db.jooq.tables.records.StammdatenOpsKatalogRecord;
import org.jooq.DSLContext;
import util.ControllerInjection;

import javax.swing.*;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@SuppressWarnings("unused")
public class ProcedureOverviewController /*, EditController<POJO>*/ {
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

	@FXML
	private TableColumn<ProzedurRecord, LocalDateTime> procedureDate;
	@FXML
	private TableColumn<ProzedurRecord, String> planung;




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

	private Callback<TableColumn<ProzedurRecord, LocalDateTime>, TableCell<ProzedurRecord, LocalDateTime>> createDateTimeCellFactory(String pattern) {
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
	public void loadData(){
		List<ProzedurRecord> procedures = context.select(Prozedur.PROZEDUR.PROZEDUR_ID, Prozedur.PROZEDUR.OP_ID, Prozedur.PROZEDUR.OPS_CODE, Prozedur.PROZEDUR.PROZEDUR_DATUM, Prozedur.PROZEDUR.STORNIERT)
				.from(model.db.jooq.tables.Prozedur.PROZEDUR)
				.where(Prozedur.PROZEDUR.OP_ID.eq(opID))
				.fetchInto(ProzedurRecord.class);
		ObservableList<ProzedurRecord> procedureList = FXCollections.observableArrayList(procedures);

		columnProzedurId.setCellValueFactory(new PropertyValueFactory<>("prozedurId"));
		columnOpId.setCellValueFactory(new PropertyValueFactory<>("opId"));
		columnOpsCode.setCellValueFactory(new PropertyValueFactory<>("opsCode"));
		procedureDate.setCellValueFactory(new PropertyValueFactory<>("prozedurDatum"));
		procedureDate.setCellFactory(createDateTimeCellFactory("yyyy-MM-dd HH:mm:ss"));
		planung.setCellValueFactory(cellData -> {
			int value = cellData.getValue().getStorniert();
			System.out.println("Storniert: " + value);
			String displayedValue = (value == 0) ? "planmäßig" : "storniert";
			return new SimpleStringProperty(displayedValue);
		});

		procedureTable.setItems(procedureList);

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
			selectedProcedure = procedureTable.getSelectionModel().getSelectedItem();
			if (selectedProcedure == null) {
				System.out.println("No procedure selected!");
				return;
			}

			Parent root = ControllerInjection.load("/fxml/PaneProzedurTemp.fxml",

					ProcedureController.class, () -> new ProcedureController(this, context, selectedProcedure.getProzedurId()));


			Stage stage = new Stage();
			stage.setTitle("Edit Procedure");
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
			System.out.println("Error parsing Procedure_ID.");
			e.printStackTrace();
		}
	}

	@FXML
	private void cancelProcedure() {
		selectedProcedure = procedureTable.getSelectionModel().getSelectedItem();
		if (selectedProcedure == null){
			JOptionPane.showMessageDialog(null, "Bitte wähle eine Prozedur aus!", "ACHTUNG", JOptionPane.INFORMATION_MESSAGE);
		}
		else{
			if (selectedProcedure.getStorniert() == 0) {
				System.out.println("Prozedur: " + selectedProcedure.getProzedurId());
				selectedProcedure.setStorniert((byte) 1);
				selectedProcedure.store();
				System.out.println("storniert: " + selectedProcedure.getStorniert());
				System.out.println("Cancel Operation!");
				procedureTable.getItems().clear();
				loadData();
			}
			else{
				JOptionPane.showMessageDialog(null, "Die Prozedur ist bereits storniert!", "ACHTUNG", JOptionPane.INFORMATION_MESSAGE);
			};

		};
	}


}
