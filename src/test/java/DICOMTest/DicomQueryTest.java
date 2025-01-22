package DICOMTest;

import com.pixelmed.dicom.Attribute;
import com.pixelmed.dicom.AttributeList;
import com.pixelmed.dicom.AttributeTag;
import com.pixelmed.dicom.TagFromName;
import controller.communication.DICOM.DicomQuery;
import controller.communication.DICOM.DicomViewer;
import controller.communication.DICOM.DicomRetrieve;

import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DicomQueryTest {

    @Test
    public void testQueryHierarchy() {
        // Query patients
        List<AttributeList> patients = DicomQuery.queryDicom(
                "1.2.840.10008.5.1.4.1.2.1.1", // Patient Root SOP Class UID
                "PATIENT",
                null,
                null
        );

        if (patients.isEmpty()) {
            System.out.println("No patients found.");
        } else {
            for (AttributeList patient : patients) {
                String patientID = getAttributeValue(patient, TagFromName.PatientID);
                String patientName = getAttributeValue(patient, TagFromName.PatientName);
                System.out.println("PatientID: " + patientID);
                System.out.println("PatientName: " + patientName);

                // Query studies for the patient
                List<AttributeList> studies = DicomQuery.queryDicom(
                        "1.2.840.10008.5.1.4.1.2.2.1", // Study Root SOP Class UID
                        "STUDY",
                        TagFromName.PatientID,
                        patientID
                );

                if (studies.isEmpty()) {
                    System.out.println("  No studies found for PatientID: " + patientID);
                    continue; // Move to the next patient
                }

                for (AttributeList study : studies) {
                    String studyUID = getAttributeValue(study, TagFromName.StudyInstanceUID);
                    if (studyUID == null || studyUID.isEmpty()) {
                        System.out.println("  No valid StudyUID for PatientID: " + patientID);
                        continue; // Skip to the next study
                    }
                    System.out.println("  StudyUID: " + studyUID);

                    // Query series for the study
                    List<AttributeList> series = DicomQuery.queryDicom(
                            "1.2.840.10008.5.1.4.1.2.2.1", // Study Root SOP Class UID (used for series)
                            "SERIES",
                            TagFromName.StudyInstanceUID,
                            studyUID
                    );

                    if (series.isEmpty()) {
                        System.out.println("    No series found for StudyUID: " + studyUID);
                        continue; // Move to the next study
                    }

                    for (AttributeList serie : series) {
                        String seriesUID = getAttributeValue(serie, TagFromName.SeriesInstanceUID);
                        if (seriesUID == null || seriesUID.isEmpty()) {
                            System.out.println("    No valid SeriesUID found.");
                            continue; // Skip empty series
                        }
                        System.out.println("    SeriesUID: " + seriesUID);
                    }
                }
            }
        }
    }

    private String getAttributeValue(AttributeList attributes, AttributeTag tag) {
        Attribute attribute = attributes.get(tag);
        return attribute != null ? attribute.getSingleStringValueOrEmptyString() : "";
    }

    @Test
    //PatientID: 99002

}
