package controller.communication.DICOM;


import com.pixelmed.dicom.*;
import com.pixelmed.network.*;
import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

import static controller.communication.DICOM.DicomConfiguration.*;

public class DicomRetrieve {

    /**
     * Performs a C-GET request to retrieve DICOM data from the PACS server.
     *
     * @param patientID The Patient ID for the query.
     * @param studyUID  The Study Instance UID (optional, can be null).
     * @param seriesUID The Series Instance UID (optional, can be null).
     * @param outputDir The directory to save the downloaded DICOM files.
     */
    public static void retrieveData(String patientID, String studyUID, String seriesUID, String outputDir) {
        try {
            // Define the query attributes for C-GET
            AttributeList queryAttributes = new AttributeList();
            if (patientID != null) {
                queryAttributes.putNewAttribute(TagFromName.PatientID).addValue(patientID);
            }
            if (studyUID != null) {
                queryAttributes.putNewAttribute(TagFromName.StudyInstanceUID).addValue(studyUID);
            }
            if (seriesUID != null) {
                queryAttributes.putNewAttribute(TagFromName.SeriesInstanceUID).addValue(seriesUID);
            }

            queryAttributes.putNewAttribute(TagFromName.QueryRetrieveLevel).addValue(determineQueryRetrieveLevel(studyUID, seriesUID));

            // Prepare for received objects
            ReceivedObjectHandler receivedObjectHandler = new ReceivedObjectHandler() {
                @Override
                public void sendReceivedObjectIndication(String fileName, String transferSyntax, String callingAET) {
                    System.out.println("Received: " + fileName + " via " + callingAET);
                }
            };

            // Define supported SOP Classes (minimal requirement: CT and MR Image Storage)
            Set<String> supportedSOPClasses = new HashSet<>();
            supportedSOPClasses.add("1.2.840.10008.5.1.4.1.1.7"); // Secondary Capture Image Storage
            supportedSOPClasses.add("1.2.840.10008.5.1.4.1.1.4"); // MR Image Storage

            // Create an output directory if it doesn't exist
            File outputDirectory = new File(outputDir);
            if (!outputDirectory.exists()) {
                if (!outputDirectory.mkdirs()) {
                    throw new IOException("Failed to create output directory: " + outputDir);
                }
            }

            // Perform the C-GET operation
            new GetSOPClassSCU(
                    HOST_SERVER,               // PACS hostname
                    PORT_SERVER,               // PACS port
                    AET_SERVER,                // PACS AE Title
                    AET_CLIENT,                // Client AE Title
                    "1.2.840.10008.5.1.4.1.2.1.3", // C-GET SOP Class UID
                    queryAttributes,           // Query attributes
                    null,                      // Identifier handler (not needed for retrieval)
                    outputDirectory,           // Directory for saving files
                    null,                      // Default file path strategy
                    receivedObjectHandler,     // Received object handler
                    supportedSOPClasses,       // Supported SOP Classes
                    0,                         // No compression
                    true,                      // Allow their choice of transfer syntax
                    true,                      // Allow our choice of transfer syntax
                    true                       // As encoded
            );

            System.out.println("C-GET request completed successfully.");

        } catch (DicomException | DicomNetworkException | IOException e) {
            System.err.println("Error during C-GET request: " + e.getMessage());
        }
    }

    /**
     * Determines the QueryRetrieveLevel based on the provided parameters.
     *
     * @param studyUID  The Study Instance UID.
     * @param seriesUID The Series Instance UID.
     * @return The QueryRetrieveLevel as a String.
     */
    private static String determineQueryRetrieveLevel(String studyUID, String seriesUID) {
        if (seriesUID != null) {
            return "IMAGE";
        } else if (studyUID != null) {
            return "SERIES";
        } else {
            return "STUDY";
        }
    }
}
