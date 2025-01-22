package controller.communication.DICOM;

import com.pixelmed.dicom.*;
import com.pixelmed.network.DicomNetworkException;
import com.pixelmed.network.IdentifierHandler;
import com.pixelmed.network.FindSOPClassSCU;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static controller.communication.DICOM.DicomConfiguration.*;

/**
 * C-find
 */

public class DicomQuery {

    /**
     * Generic DICOM query method for any level (PATIENT, STUDY, SERIES, IMAGE).
     *
     * @param sopClassUID The SOP Class UID for the query (e.g., Patient Root, Study Root, or Series Root).
     * @param queryLevel  The query retrieve level (e.g., "PATIENT", "STUDY", "SERIES", "IMAGE").
     * @param filterTag   (Optional) The DICOM tag to filter the query by (e.g., PatientID, StudyInstanceUID).
     * @param filterValue (Optional) The value to match for the filter tag.
     * @return List of DICOM AttributeList containing the query results.
     */
    public static List<AttributeList> queryDicom(String sopClassUID, String queryLevel, AttributeTag filterTag, String filterValue) {
        List<AttributeList> results = new ArrayList<>();

        try {
            AttributeList queryAttributes = new AttributeList();
            queryAttributes.putNewAttribute(TagFromName.QueryRetrieveLevel).addValue(queryLevel);

            // Add filter if provided
            if (filterTag != null && filterValue != null && !filterValue.isEmpty()) {
                queryAttributes.putNewAttribute(filterTag).addValue(filterValue);
            }

            // Add general attributes
            if ("PATIENT".equalsIgnoreCase(queryLevel)) {
                queryAttributes.putNewAttribute(TagFromName.PatientName).addValue("*");
                queryAttributes.putNewAttribute(TagFromName.PatientID).addValue("*");
            }

            new FindSOPClassSCU(
                    HOST_SERVER,
                    PORT_SERVER,
                    AET_SERVER,
                    AET_CLIENT,
                    sopClassUID,
                    queryAttributes,
                    new IdentifierHandler() {
                        @Override
                        public void doSomethingWithIdentifier(AttributeList identifier) {
                            results.add(identifier);
                        }
                    }
            );
        } catch (DicomException | DicomNetworkException | IOException e) {
            System.err.println("Query failed for SOP Class " + sopClassUID + ": " + e.getMessage());
        }

        return results;
    }

    /**
     * DicomRetrieve.retrieveData(patientID, null, null, "output_directory"); Retrieve all images for a patient:
     * DicomRetrieve.retrieveData(patientID, studyUID, null, "output_directory"); This retrieves all images for all studies and series of the patient.
     * DicomRetrieve.retrieveData(patientID, studyUID, null, "output_directory"); Retrieve images for a specific study:
     * DicomRetrieve.retrieveData(patientID, studyUID, seriesUID, "output_directory"); DicomRetrieve.retrieveData(patientID, studyUID, seriesUID, "output_directory");
     * @param patientID fsdf
     * @param outputDir fe
     */
    public void retrieveImagesForPatient(String patientID, String outputDir) {
        // Query for studies using PatientID
        List<AttributeList> studies = DicomQuery.queryDicom(
                "1.2.840.10008.5.1.4.1.2.2.1", // Study Root SOP Class UID
                "STUDY",
                TagFromName.PatientID,
                patientID
        );

        if (studies.isEmpty()) {
            System.out.println("No studies found for PatientID: " + patientID);
            return;
        }

        for (AttributeList study : studies) {
            String studyUID = getAttributeValue(study, TagFromName.StudyInstanceUID);

            // Query for series using StudyInstanceUID
            List<AttributeList> series = DicomQuery.queryDicom(
                    "1.2.840.10008.5.1.4.1.2.2.1", // Study Root SOP Class UID (for series queries)
                    "SERIES",
                    TagFromName.StudyInstanceUID,
                    studyUID
            );

            if (series.isEmpty()) {
                System.out.println("  No series found for StudyUID: " + studyUID);
                continue;
            }

            for (AttributeList serie : series) {
                String seriesUID = getAttributeValue(serie, TagFromName.SeriesInstanceUID);

                // Retrieve images for the series
                System.out.println("Retrieving images for SeriesUID: " + seriesUID);
                DicomRetrieve.retrieveData(patientID, studyUID, seriesUID, outputDir);
            }
        }
    }

    private String getAttributeValue(AttributeList attributes, AttributeTag tag) {
        Attribute attribute = attributes.get(tag);
        return attribute != null ? attribute.getSingleStringValueOrEmptyString() : "";
    }

}