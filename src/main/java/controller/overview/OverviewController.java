package controller.overview;

import controller.DatabaseConnection;
import controller.Refreshable;
import controller.overview.cases.CaseOverviewController;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import model.db.jooq.tables.records.PatientRecord;
import model.db.jooq.tables.records.StammdatenStationRecord;
import model.db.jooq.tables.Fall;
import model.db.jooq.tables.Operation;
import model.db.jooq.tables.Patient;
import model.db.jooq.tables.StammdatenStation;
import org.jooq.DSLContext;

import javax.swing.*;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

@SuppressWarnings("unused")
public class OverviewController implements Refreshable {
    private DSLContext context;
    private List<PatientRecord> patients;

    @FXML
    private PatientOverviewController patientOverviewController; //line 7 in TabOverview.fxml

    @FXML
    private controller.overview.cases.CaseOverviewController caseOverviewController; //line 7 in TabOverview.fxml

    @FXML
    private controller.overview.op.OPOverviewController OPOverviewController; //line 7 in TabOverview.fxml

    @FXML
    private ComboBox<String> selectStation;

    @FXML
    private CheckBox filterPostOp;

    @FXML
    private CheckBox filterPraeOp;

    public OverviewController(PatientOverviewController patientOverviewController) {
        this.patientOverviewController = patientOverviewController;
    }

    @FXML
    private void initialize() {

        System.out.println("Initialize OPlist-Tab!");
        try {
            context = DatabaseConnection.getInstance().getContext();
            System.out.println("Connection successful");
            loadStations();
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Failed to connect to database");
        }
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
        System.out.println("Reset combo-box selection and filter.");
    }

    private void stationSelection(){
        selectStation.setOnAction(event -> {
            String beforeColon;
            String selectedStation = selectStation.getValue();
            if (selectedStation != null) {
                String[] parts = selectedStation.split(":");
                beforeColon = parts[0].trim();
            }
            else{
                beforeColon = null;
            }
            patientOverviewController.fetchForPatient(beforeColon);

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
            if (filterPostOp.isSelected() && !filterPraeOp.isSelected()) {                                      //TODO: mit cases vereinfachen
                patients = context.selectDistinct(Patient.PATIENT.fields())
                        .from(Patient.PATIENT)
                        .join(Fall.FALL).on(Patient.PATIENT.PATIENTEN_ID.eq(Fall.FALL.PATIENTEN_ID))
                        .join(Operation.OPERATION).on(Fall.FALL.PATIENTEN_ID.eq(Operation.OPERATION.FALL_ID))
                        .where(Patient.PATIENT.PATIENTEN_ID.in(patientIds)) // Filter nach IDs
                        .and(Operation.OPERATION.OP_ENDE.lt(now)) // less than
                        .fetchInto(PatientRecord.class);

                System.out.println("Postoperative Patienten: " + patients.size());
                patientOverviewController.fetchAndSet(patients);
            }
            if (!filterPraeOp.isSelected() && !filterPostOp.isSelected()) {
                patientOverviewController.fetchForPatient(null);
            }
            /*if (!filterPraeOp.isSelected() && filterPostOp.isSelected()) {
                patients = context.selectDistinct(Patient.PATIENT.fields())
                        .from(Patient.PATIENT)
                        .join(Fall.FALL).on(Patient.PATIENT.PATIENTEN_ID.eq(Fall.FALL.PATIENTEN_ID))
                        .join(Operation.OPERATION).on(Fall.FALL.PATIENTEN_ID.eq(Operation.OPERATION.FALL_ID))
                        .where(Patient.PATIENT.PATIENTEN_ID.in(patientIds)) // Filter nach IDs
                        .and(Operation.OPERATION.OP_ENDE.gt(now)) // greater than
                        .fetchInto(PatientRecord.class);

                System.out.println("Praeoperative Patienten: " + patients.size());
                patientOverviewController.fetchAndSet(patients);
            }*/
            if (filterPraeOp.isSelected() && filterPostOp.isSelected()) {
                JOptionPane.showMessageDialog(null, "Bitte wähle nur einen Filter aus!", "ACHTUNG", JOptionPane.INFORMATION_MESSAGE);
            }

        });


        filterPraeOp.setOnAction(event -> {
            if (filterPraeOp.isSelected() && !filterPostOp.isSelected()) {
                patients = context.selectDistinct(Patient.PATIENT.fields())
                        .from(Patient.PATIENT)
                        .join(Fall.FALL).on(Patient.PATIENT.PATIENTEN_ID.eq(Fall.FALL.PATIENTEN_ID))
                        .join(Operation.OPERATION).on(Fall.FALL.PATIENTEN_ID.eq(Operation.OPERATION.FALL_ID))
                        .where(Patient.PATIENT.PATIENTEN_ID.in(patientIds)) // Filter nach IDs
                        .and(Operation.OPERATION.OP_ENDE.gt(now)) // greater than
                        .fetchInto(PatientRecord.class);

                System.out.println("Praeoperative Patienten: " + patients.size());
                patientOverviewController.fetchAndSet(patients);
            }
            if (!filterPraeOp.isSelected() && !filterPostOp.isSelected()) {
                patientOverviewController.fetchForPatient(null);
            }
            /*if (!filterPraeOp.isSelected() && filterPostOp.isSelected()) {
                patients = context.selectDistinct(Patient.PATIENT.fields())
                        .from(Patient.PATIENT)
                        .join(Fall.FALL).on(Patient.PATIENT.PATIENTEN_ID.eq(Fall.FALL.PATIENTEN_ID))
                        .join(Operation.OPERATION).on(Fall.FALL.PATIENTEN_ID.eq(Operation.OPERATION.FALL_ID))
                        .where(Patient.PATIENT.PATIENTEN_ID.in(patientIds)) // Filter nach IDs
                        .and(Operation.OPERATION.OP_ENDE.lt(now)) // less than
                        .fetchInto(PatientRecord.class);

                System.out.println("Postoperative Patienten: " + patients.size());
                patientOverviewController.fetchAndSet(patients);
            }*/
            if (filterPraeOp.isSelected() && filterPostOp.isSelected()) {
                JOptionPane.showMessageDialog(null, "Bitte wähle nur einen Filter aus!", "ACHTUNG", JOptionPane.INFORMATION_MESSAGE);
            }
        });




    }


    private void loadStations() {
        try {
            List<StammdatenStationRecord> stationList = context.selectFrom(StammdatenStation.STAMMDATEN_STATION).fetchInto(StammdatenStationRecord.class);

            ObservableList<String> stationNames = FXCollections.observableArrayList();

            for (StammdatenStationRecord station : stationList) {
                String fullName = station.getStation()+ ": " + station.getBezeichnung();
                stationNames.add(fullName);
            }

            selectStation.setItems(stationNames);

            System.out.println("Patients loaded into ComboBox.");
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
