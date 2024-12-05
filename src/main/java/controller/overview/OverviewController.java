package controller.overview;

import controller.DatabaseConnection;
import controller.Refreshable;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import model.db.jooq.tables.records.PatientRecord;
import model.db.jooq.tables.records.StammdatenStationRecord;
import model.db.jooq.tables.Fall;
import model.db.jooq.tables.Operation;
import model.db.jooq.tables.Patient;
import model.db.jooq.tables.StammdatenStation;
import org.jooq.DSLContext;
import util.DBComboBox;

import javax.swing.*;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

@SuppressWarnings("unused")
public class OverviewController implements Refreshable {
    private final PatientOverviewController patientOverviewController;

    public OverviewController(PatientOverviewController patientOverviewController, DSLContext context) {
        this.patientOverviewController = patientOverviewController;
        this.context = context;
    }

    private DSLContext context;
    private List<PatientRecord> patients;
    private StammdatenStationRecord selectedStation;
    private String station;

    @FXML
    private DBComboBox<StammdatenStationRecord> selectStation;

    @FXML
    private CheckBox filterPostOp;

    @FXML
    private CheckBox filterPraeOp;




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
        filterPostOp.setSelected(false);
        filterPraeOp.setSelected(false);
        patientOverviewController.fetchForPatient(null);
        patientOverviewController.clearTable();
        System.out.println("Reset combo-box selection and filter.");
    }

    private void stationSelection(){
        selectStation.setOnAction(event -> {
            patientOverviewController.clearTable();
            selectedStation = selectStation.getValue();
            selectedStation.getStation(); //TODO: ab hier weiter nachbearbeiten

            patientOverviewController.fetchForPatient(station);

            if ("Alle".equals(selectedStation)) {
                System.out.println("Keine Einschränkung: Alle Stationen werden berücksichtigt.");
            } else {
                System.out.println("Ausgewählte Station: " + selectedStation);
            }
        });
    }


    private void filterOptions(){
        List<Integer> patientIds = patientOverviewController.getPatientIDs();
        LocalDateTime now = LocalDateTime.now();
        filterPostOp.setOnAction(event -> {
            //TODO: mit cases vereinfachen
            if (filterPostOp.isSelected() && !filterPraeOp.isSelected()){
                patients = context.selectDistinct(Patient.PATIENT.fields())
                        .from(Patient.PATIENT)
                        .join(Fall.FALL).on(Patient.PATIENT.PATIENTEN_ID.eq(Fall.FALL.PATIENTEN_ID))
                        .join(Operation.OPERATION).on(Fall.FALL.PATIENTEN_ID.eq(Operation.OPERATION.FALL_ID))
                        .where(Patient.PATIENT.PATIENTEN_ID.in(patientIds)) // Filter nach IDs
                        .and(Operation.OPERATION.OP_ENDE.lt(now)) // less than
                        .and(
                                station == null
                                        ? Operation.OPERATION.STATION.isNotNull()
                                        : Operation.OPERATION.STATION.eq(station)
                        )
                        .fetchInto(PatientRecord.class);
                System.out.println("Postoperative Patienten: " + patients.size());
                patientOverviewController.fetchAndSet(patients);
                patientOverviewController.clearTable();
            }
            if (!filterPraeOp.isSelected() && !filterPostOp.isSelected()) {
                patientOverviewController.fetchForPatient(station);
                patientOverviewController.clearTable();
            }
            if (filterPraeOp.isSelected() && filterPostOp.isSelected()) {
                JOptionPane.showMessageDialog(null, "Bitte wähle nur einen Filter aus!", "ACHTUNG", JOptionPane.INFORMATION_MESSAGE);
            }

        });


        filterPraeOp.setOnAction(event -> {
            if (filterPraeOp.isSelected() && !filterPostOp.isSelected()) {
                patientOverviewController.clearTable();
                patients = context.selectDistinct(Patient.PATIENT.fields())
                        .from(Patient.PATIENT)
                        .join(Fall.FALL).on(Patient.PATIENT.PATIENTEN_ID.eq(Fall.FALL.PATIENTEN_ID))
                        .join(Operation.OPERATION).on(Fall.FALL.PATIENTEN_ID.eq(Operation.OPERATION.FALL_ID))
                        .where(Patient.PATIENT.PATIENTEN_ID.in(patientIds)) // Filter nach IDs
                        .and(Operation.OPERATION.OP_ENDE.gt(now)) // greater than
                        .and(
                                station == null
                                        ? Operation.OPERATION.STATION.isNotNull()
                                        : Operation.OPERATION.STATION.eq(station)
                        )
                        .fetchInto(PatientRecord.class);

                System.out.println("Praeoperative Patienten: " + patients.size());
                patientOverviewController.clearTable();
                patientOverviewController.fetchAndSet(patients);
            }
            if (!filterPraeOp.isSelected() && !filterPostOp.isSelected()) {
                patientOverviewController.fetchForPatient(station);
            }
            if (filterPraeOp.isSelected() && filterPostOp.isSelected()) {
                JOptionPane.showMessageDialog(null, "Bitte wähle nur einen Filter aus!", "ACHTUNG", JOptionPane.INFORMATION_MESSAGE);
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



    @Override
    public void fetchAndSetAll() {
        //patientOverviewController.fetchAndSetAll();
        //caseOverviewController.fetchAndSetAll();
        //OPOverviewController.fetchAndSetAll();
    }
}
