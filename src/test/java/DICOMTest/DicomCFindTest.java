package DICOMTest;

import com.pixelmed.dicom.Attribute;
import com.pixelmed.dicom.AttributeList;
import com.pixelmed.dicom.AttributeTag;
import com.pixelmed.dicom.TagFromName;
import controller.communication.DICOM.DicomCFind;
import org.junit.jupiter.api.Test;
import java.util.List;

public class DicomCFindTest {

    /**
     * Test for querying all patients (PATIENT level).
     */
    @Test
    public void testQueryAllPatients() {
        // Perform C-FIND at the PATIENT level without filters
        List<AttributeList> patients = DicomCFind.performCFind(
                "PATIENT",      // Query Level
                null,           // No filter tag
                null            // No filter value
        );

        // Verify that patients were retrieved
        if (!patients.isEmpty()) {
            System.out.println("Retrieved Patients:");
            for (AttributeList patient : patients) {
                System.out.println("  PatientName: " + getAttributeValue(patient, TagFromName.PatientName));
                System.out.println("  PatientID: " + getAttributeValue(patient, TagFromName.PatientID));
            }
        } else {
            System.out.println("No patients found.");
        }
    }

    /**
     * Test for querying studies for a specific patient (STUDY level).
     */
    @Test
    public void testQueryStudiesForPatient() {
        String patientID = "99001"; // Replace with a valid PatientID

        // Perform C-FIND at the STUDY level, filtered by PatientID
        List<AttributeList> studies = DicomCFind.performCFind(
                "STUDY",            // Query Level
                TagFromName.PatientID, // Filter by PatientID
                patientID           // Filter value
        );

        // Verify that studies were retrieved
        if (!studies.isEmpty()) {
            System.out.println("Retrieved Studies for PatientID " + patientID + ":");
            for (AttributeList study : studies) {
                System.out.println("  StudyInstanceUID: " + getAttributeValue(study, TagFromName.StudyInstanceUID));
                System.out.println("  StudyDate: " + getAttributeValue(study, TagFromName.StudyDate));
                System.out.println("  StudyDescription: " + getAttributeValue(study, TagFromName.StudyDescription));
            }
        } else {
            System.out.println("No studies found for PatientID: " + patientID);
        }
    }

    /**
     * Test for querying series for a specific study (SERIES level).
     */
    @Test
    public void testQuerySeriesForStudy() {
        String studyUID = "1.2.276.0.76.3.1.454.424242.100.99001.200"; // this one is default from 99001

        // Perform C-FIND at the SERIES level, filtered by StudyInstanceUID
        List<AttributeList> series = DicomCFind.performCFind(
                "SERIES",               // Query Level
                TagFromName.StudyInstanceUID, // Filter by StudyInstanceUID
                studyUID                // Filter value
        );

        // Verify that series were retrieved
        if (!series.isEmpty()) {
            System.out.println("Retrieved Series for StudyInstanceUID " + studyUID + ":");
            System.out.println("found series (Images) "+  series.size());


            for (AttributeList serie : series) {
                System.out.println("  SeriesInstanceUID: " + getAttributeValue(serie, TagFromName.SeriesInstanceUID));
                System.out.println("  Modality: " + getAttributeValue(serie, TagFromName.Modality));
            }
        } else {
            System.out.println("No series found for StudyInstanceUID: " + studyUID);
        }
    }
    /**
     * Test for querying images for a specific series (IMAGE level).
     */
    @Test
    public void testQuerySOPInstanceUID() {
        String seriesUID = "1.2.276.0.76.3.1.454.424242.200.99001.9";

        // Perform C-FIND at the IMAGE level, filtered by SeriesInstanceUID
        List<AttributeList> images = DicomCFind.performCFind(
                "IMAGE",                 // Query Level
                TagFromName.SOPInstanceUID, // Filter by SOPInstanceUID
                seriesUID                // Filter value
        );

        // Verify that images were retrieved
        if (!images.isEmpty()) {
            System.out.println("Retrieved Images for SeriesInstanceUID " + seriesUID + ":");
            System.out.println("Found images: " + images.size());

            for (AttributeList image : images) {
                System.out.println("  SOPInstanceUID: " + getAttributeValue(image, TagFromName.SOPInstanceUID));
            }
        } else {
            System.out.println("No images found for SeriesInstanceUID: " + seriesUID);
        }
    }

    /**
     * Helper method to extract attribute values from an AttributeList.
     *
     * @param attributes The DICOM AttributeList containing the attributes.
     * @param tag        The specific AttributeTag to retrieve the value for.
     * @return The attribute value as a String or an empty String if not present.
     */
    private String getAttributeValue(AttributeList attributes, AttributeTag tag) {
        Attribute attribute = attributes.get(tag);
        return attribute != null ? attribute.getSingleStringValueOrEmptyString() : "";
    }
}

