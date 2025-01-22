package controller.communication.DICOM;

import com.pixelmed.dicom.*;
import com.pixelmed.network.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static controller.communication.DICOM.DicomConfiguration.*;

public class DicomCFind {


    /**
     * Performs a C-FIND query to the PACS server.
     *
     * @param queryLevel  The query retrieve level (e.g., "PATIENT", "STUDY", "SERIES", "IMAGE").
     * @param filterTag   (Optional) The DICOM tag to filter the query by (e.g., PatientID, StudyInstanceUID).
     * @param filterValue (Optional) The value to match for the filter tag.
     * @return List of DICOM AttributeList objects containing the query results.
     */
    public static List<AttributeList> performCFind(String queryLevel, AttributeTag filterTag, String filterValue) {
        List<AttributeList> results = new ArrayList<>();

        try {
            // Create the query attributes
            AttributeList queryAttributes = new AttributeList();
            queryAttributes.putNewAttribute(TagFromName.QueryRetrieveLevel).addValue(queryLevel);

            // Add the filter if provided
            if (filterTag != null && filterValue != null && !filterValue.isEmpty()) {
                queryAttributes.putNewAttribute(filterTag).addValue(filterValue);
            }

            // Add general attributes (adjust based on query level)
            if ("PATIENT".equalsIgnoreCase(queryLevel)) {
                queryAttributes.putNewAttribute(TagFromName.PatientName).addValue("*");
                queryAttributes.putNewAttribute(TagFromName.PatientID).addValue("*");
            } else if ("STUDY".equalsIgnoreCase(queryLevel)) {
                queryAttributes.putNewAttribute(TagFromName.StudyInstanceUID); // Retrieve Study UID
                queryAttributes.putNewAttribute(TagFromName.StudyDate);       // Optional: Study date
                queryAttributes.putNewAttribute(TagFromName.StudyDescription);// Optional: Study description
            } else if ("SERIES".equalsIgnoreCase(queryLevel)) {
                queryAttributes.putNewAttribute(TagFromName.SeriesInstanceUID); // Retrieve Series UID
                queryAttributes.putNewAttribute(TagFromName.Modality);         // Optional: Modality
            } else if ("IMAGE".equalsIgnoreCase(queryLevel)) {
                queryAttributes.putNewAttribute(TagFromName.SOPInstanceUID); // Retrieve SOP Instance UID
            }

            // Perform the C-FIND operation
            new FindSOPClassSCU(
                    HOST_SERVER,
                    PORT_SERVER,
                    AET_SERVER,
                    AET_CLIENT,
                    "1.2.840.10008.5.1.4.1.2.1.1", // Patient Root Query/Retrieve Information Model - FIND SOP Class UID
                    queryAttributes,
                    new IdentifierHandler() {
                        @Override
                        public void doSomethingWithIdentifier(AttributeList identifier) {
                            results.add(identifier);
                        }
                    }
            );

        } catch (DicomException | DicomNetworkException | IOException e) {
            System.err.println("C-FIND operation failed: " + e.getMessage());
        }

        return results;
    }

    /**
     * Retrieves a list of study and series metadata for a given PatientID.
     *
     * @param patientID The PatientID to query.
     * @return A list of objects containing StudyInstanceUID and SeriesInstanceUID.
     */
    public static List<StudySeriesInfo> getStudySeriesInfo(String patientID) {
        List<StudySeriesInfo> studySeriesInfos = new ArrayList<>();

        // Step 1: Query for studies
        List<AttributeList> studies = performCFind(
                "STUDY",            // Query Level
                TagFromName.PatientID, // Filter by PatientID
                patientID           // Filter value
        );

        for (AttributeList study : studies) {
            String studyUID = getAttributeValue(study, TagFromName.StudyInstanceUID);

            // Step 2: Query for series within the study
            List<AttributeList> series = performCFind(
                    "SERIES",               // Query Level
                    TagFromName.StudyInstanceUID, // Filter by StudyInstanceUID
                    studyUID                // Filter value
            );

            for (AttributeList serie : series) {
                String seriesUID = getAttributeValue(serie, TagFromName.SeriesInstanceUID);
                studySeriesInfos.add(new StudySeriesInfo(studyUID, seriesUID));
            }
        }

        return studySeriesInfos;
    }
    /**
     * Helper method to extract attribute values from an AttributeList.
     */
    private static String getAttributeValue(AttributeList attributes, AttributeTag tag) {
        Attribute attribute = attributes.get(tag);
        return attribute != null ? attribute.getSingleStringValueOrEmptyString() : "";
    }
}
