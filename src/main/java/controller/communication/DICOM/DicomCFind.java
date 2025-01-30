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

            if ("PATIENT".equalsIgnoreCase(queryLevel)) {
                queryAttributes.putNewAttribute(TagFromName.PatientName).addValue("*");
                queryAttributes.putNewAttribute(TagFromName.PatientID).addValue("*");
                queryAttributes.putNewAttribute(TagFromName.PatientBirthDate).addValue("*");


            } else if ("STUDY".equalsIgnoreCase(queryLevel)) {
                queryAttributes.putNewAttribute(TagFromName.StudyInstanceUID);
                queryAttributes.putNewAttribute(TagFromName.StudyDate);
            } else if ("SERIES".equalsIgnoreCase(queryLevel)) {
                queryAttributes.putNewAttribute(TagFromName.SeriesInstanceUID);
                queryAttributes.putNewAttribute(TagFromName.Modality);
            } else if ("IMAGE".equalsIgnoreCase(queryLevel)) {
                queryAttributes.putNewAttribute(TagFromName.SOPInstanceUID);
            }

            // Perform the C-FIND operation
            new FindSOPClassSCU(
                    HOST_SERVER,
                    PORT_SERVER,
                    AET_SERVER,
                    AET_CLIENT,
                    GetSOPClassSCU.PatientRootQueryRetrieveInformationModelFind, // Patient Root Query/Retrieve Information Model - FIND SOP Class UID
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
    public static List<AttributeList> performCFind(String queryLevel, AttributeTag filterTag1, String filterValue1, AttributeTag filterTag2, String filterValue2) {
        List<AttributeList> results = new ArrayList<>();

        try {
            // Create the query attributes
            AttributeList queryAttributes = new AttributeList();
            queryAttributes.putNewAttribute(TagFromName.QueryRetrieveLevel).addValue(queryLevel);

            // Add filters if provided
            if (filterTag1 != null && filterValue1 != null && !filterValue1.isEmpty()) {
                queryAttributes.putNewAttribute(filterTag1).addValue(filterValue1);
            }
            if (filterTag2 != null && filterValue2 != null && !filterValue2.isEmpty()) {
                queryAttributes.putNewAttribute(filterTag2).addValue(filterValue2);
            }

            // Set up required attributes for each Query Level
            if ("PATIENT".equalsIgnoreCase(queryLevel)) {
                queryAttributes.putNewAttribute(TagFromName.PatientName);
                queryAttributes.putNewAttribute(TagFromName.PatientID);
                queryAttributes.putNewAttribute(TagFromName.PatientBirthDate);
            } else if ("STUDY".equalsIgnoreCase(queryLevel)) {
                queryAttributes.putNewAttribute(TagFromName.StudyInstanceUID);
                queryAttributes.putNewAttribute(TagFromName.StudyDate);
            } else if ("SERIES".equalsIgnoreCase(queryLevel)) {
                queryAttributes.putNewAttribute(TagFromName.SeriesInstanceUID);
                queryAttributes.putNewAttribute(TagFromName.Modality);
            } else if ("IMAGE".equalsIgnoreCase(queryLevel)) {
                queryAttributes.putNewAttribute(TagFromName.SOPInstanceUID);
            }

            // Perform the C-FIND operation
            new FindSOPClassSCU(
                    HOST_SERVER,
                    PORT_SERVER,
                    AET_SERVER,
                    AET_CLIENT,
                    GetSOPClassSCU.PatientRootQueryRetrieveInformationModelFind, // Patient Root Query/Retrieve Information Model - FIND SOP Class UID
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
            if (studyUID.isEmpty()) {
                System.out.println("StudyInstanceUID fehlt für PatientID: " + patientID);
                continue;
            }

            StudySeriesInfo studyInfo = new StudySeriesInfo(studyUID);

            // Step 2: Query for series within the study
            List<AttributeList> series = performCFind(
                    "SERIES",               // Query Level
                    TagFromName.StudyInstanceUID, // Filter by StudyInstanceUID
                    studyUID                // Filter value
            );

            for (AttributeList serie : series) {
                String seriesUID = getAttributeValue(serie, TagFromName.SeriesInstanceUID);
                if (seriesUID.isEmpty()) {
                    System.out.println("SeriesInstanceUID fehlt für StudyInstanceUID: " + studyUID);
                    continue;
                }

                StudySeriesInfo.SeriesInfo seriesInfo = new StudySeriesInfo.SeriesInfo(seriesUID);

                // Step 3: Query for images within the series
                List<AttributeList> images = performCFind(
                        "IMAGE",               // Query Level
                        TagFromName.SeriesInstanceUID, // Filter by SeriesInstanceUID
                        seriesUID              // Filter value
                );

                for (AttributeList image : images) {
                    String sopInstanceUID = getAttributeValue(image, TagFromName.SOPInstanceUID);
                    if (sopInstanceUID.isEmpty()) {
                        System.out.println("SOPInstanceUID fehlt für SeriesInstanceUID: " + seriesUID);
                        continue;
                    }

                    seriesInfo.addSopInstanceUID(sopInstanceUID);
                }

                // Add series to study
                studyInfo.addSeries(seriesInfo);
            }

            // Add study to the list
            studySeriesInfos.add(studyInfo);
        }

        return studySeriesInfos;
    }
    /**
     * Helper method to extract attribute values from an AttributeList.
     */
    public static String getAttributeValue(AttributeList attributes, AttributeTag tag) {
        Attribute attribute = attributes.get(tag);
        return attribute != null ? attribute.getSingleStringValueOrEmptyString() : "";
    }
}
