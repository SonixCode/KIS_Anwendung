package controller.overview;

import controller.DatabaseConnection;
import controller.Refreshable;
import controller.overview.cases.CaseOverviewController;
import controller.overview.op.OPOverviewController;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import model.db.jooq.tables.*;
import model.db.jooq.tables.records.OperationRecord;
import model.db.jooq.tables.records.PatientRecord;
import model.db.jooq.tables.records.StammdatenStationRecord;
import org.jooq.DSLContext;
import util.DBComboBox;

import javax.swing.*;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

@SuppressWarnings("unused")
public class OverviewController{
    private final PatientOverviewController patientOverviewController;
    private final CaseOverviewController caseOverviewController;
    private final OPOverviewController opOverviewController;

    public OverviewController(PatientOverviewController patientOverviewController, CaseOverviewController caseOverviewController, OPOverviewController opOverviewController, DSLContext context) {
        this.patientOverviewController = patientOverviewController;
        this.caseOverviewController = caseOverviewController;
        this.opOverviewController = opOverviewController;
        this.context = context;
    }

    private final DSLContext context;
    private List<PatientRecord> patients;
    private StammdatenStationRecord selectedStation;
    private String station;

    @FXML
    private DBComboBox<StammdatenStationRecord> selectStation;

    @FXML
    private CheckBox filterPostOpD;

    @FXML
    private CheckBox filterPraeOpD;




    @FXML
    private void initialize() {
        System.out.println("Initialize Overview-Tab!");
        loadStations();
        patientOverviewController.fetchForPatient(null);
        stationSelection();
        filterOptions();
    }

    @FXML
    private void clearSelection() {
        selectStation.setValue(null);
        //stationSelection();
        filterPostOpD.setSelected(false);
        filterPraeOpD.setSelected(false);
        patientOverviewController.fetchForPatient(null);
        patientOverviewController.clearTable();
        System.out.println("Reset combo-box selection and filter.");
    }

    private void stationSelection(){
        selectStation.setOnAction(event -> { //TODO: Fehlermeldung bei selectedSTation = null nach Filterzurücksetzen beheben
            patientOverviewController.clearTable();
            selectedStation = selectStation.getValue();
            station = selectedStation.getStation();
            patientOverviewController.fetchForPatient(station);

            if (station == null) {
                System.out.println("Keine Einschränkung: Alle Stationen werden berücksichtigt.");
            } else {
                System.out.println("Ausgewählte Station: " + selectedStation);
            }
        });
    }

    private void filterOptions(){
        List<Integer> patientIds = patientOverviewController.getPatientIDs();
        LocalDateTime now = LocalDateTime.now();

        filterPostOpD.setOnAction(event -> {
            if (filterPostOpD.isSelected() && !filterPraeOpD.isSelected()){
                patients = context.selectDistinct(Patient.PATIENT.fields())
                        .from(Patient.PATIENT)
                        .join(Fall.FALL).on(Patient.PATIENT.PATIENTEN_ID.eq(Fall.FALL.PATIENTEN_ID))
                        .join(Operation.OPERATION).on(Fall.FALL.PATIENTEN_ID.eq(Operation.OPERATION.FALL_ID))
                        .join(Diagnose.DIAGNOSE).on(Operation.OPERATION.FALL_ID.eq(Diagnose.DIAGNOSE.FALL_ID))
                        .where(Patient.PATIENT.PATIENTEN_ID.in(patientIds)) // Filter nach IDs
                        .and(Operation.OPERATION.OP_ENDE.lt(now)) // less than
                        .and(
                                station == null
                                        ? Operation.OPERATION.STATION.isNotNull()
                                        : Operation.OPERATION.STATION.eq(station)
                        )
                        .fetchInto(PatientRecord.class);
                System.out.println("Patienten mit postoperative Diagnosen: " + patients.size());
                patientOverviewController.fetchAndSet(patients);
                patientOverviewController.clearTable();
            }
            if (!filterPraeOpD.isSelected() && !filterPostOpD.isSelected()) {
                patientOverviewController.fetchForPatient(station);
                patientOverviewController.clearTable();
            }
            if (filterPraeOpD.isSelected() && filterPostOpD.isSelected()) {
                JOptionPane.showMessageDialog(null, "Bitte wähle nur einen Filter aus!", "ACHTUNG", JOptionPane.INFORMATION_MESSAGE);
                filterPostOpD.setSelected(false);
                filterPraeOpD.setSelected(false);
            }

        });


        filterPraeOpD.setOnAction(event -> {
            if (filterPraeOpD.isSelected() && !filterPostOpD.isSelected()) {
                patientOverviewController.clearTable();
                patients = context.selectDistinct(Patient.PATIENT.fields())
                        .from(Patient.PATIENT)
                        .join(Fall.FALL).on(Patient.PATIENT.PATIENTEN_ID.eq(Fall.FALL.PATIENTEN_ID))
                        .join(Operation.OPERATION).on(Fall.FALL.PATIENTEN_ID.eq(Operation.OPERATION.FALL_ID))
                        .join(Diagnose.DIAGNOSE).on(Operation.OPERATION.FALL_ID.eq(Diagnose.DIAGNOSE.FALL_ID))
                        .where(Patient.PATIENT.PATIENTEN_ID.in(patientIds)) // Filter nach IDs
                        .and(Operation.OPERATION.OP_ENDE.gt(now)) // greater than
                        .and(
                                station == null
                                        ? Operation.OPERATION.STATION.isNotNull()
                                        : Operation.OPERATION.STATION.eq(station)
                        )
                        .fetchInto(PatientRecord.class);

                System.out.println("Patienten mit praeoperativen Diagnosen: " + patients.size());
                patientOverviewController.clearTable();
                patientOverviewController.fetchAndSet(patients);
            }
            if (!filterPraeOpD.isSelected() && !filterPostOpD.isSelected()) {
                patientOverviewController.fetchForPatient(station);
            }
            if (filterPraeOpD.isSelected() && filterPostOpD.isSelected()) {
                JOptionPane.showMessageDialog(null, "Bitte wähle nur einen Filter aus!", "ACHTUNG", JOptionPane.INFORMATION_MESSAGE);
                filterPostOpD.setSelected(false);
                filterPraeOpD.setSelected(false);
            }
        });




    }

    private void loadStations() {
        try {
            selectStation.setText(station -> station.getStation() + ": " + station.getBezeichnung());

            List<StammdatenStationRecord> stationList = context.selectFrom(StammdatenStation.STAMMDATEN_STATION).fetchInto(StammdatenStationRecord.class);

            ObservableList<StammdatenStationRecord> stationNames = FXCollections.observableArrayList(stationList);
            selectStation.setItems(stationNames);



            System.out.println("Stations loaded into ComboBox.");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error loading patients into ComboBox.");
        }
    }

    //@Override //TODO: ??????????????
    public void fetchAndSetAll(int fallID) {
        patientOverviewController.fetchForPatient(null);
        opOverviewController.updateOperationTable(fallID);
    }
}
