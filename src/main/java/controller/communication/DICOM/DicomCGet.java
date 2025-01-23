package controller.communication.DICOM;


import com.pixelmed.dicom.*;
import com.pixelmed.network.*;

import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import static controller.communication.DICOM.DicomConfiguration.*;

public class DicomCGet {


    public static void retrieveData(String patientID, String studyUID, String seriesUID, String outputDir) {
        try {
            // Define query attributes for C-GET
            AttributeList queryAttributes = new AttributeList();
            if (patientID != null) {
            //    queryAttributes.putNewAttribute(TagFromName.PatientID).addValue(patientID);
            }
            if (studyUID != null) {
             //   queryAttributes.putNewAttribute(TagFromName.StudyInstanceUID).addValue(studyUID);
            }
            if (seriesUID != null) {
             //   queryAttributes.putNewAttribute(TagFromName.SeriesInstanceUID).addValue(seriesUID);
            }
            //queryAttributes.putNewAttribute(TagFromName.QueryRetrieveLevel).addValue(determineQueryRetrieveLevel(studyUID, seriesUID));
            queryAttributes.putNewAttribute(TagFromName.QueryRetrieveLevel).addValue("IMAGE");
            queryAttributes.putNewAttribute(TagFromName.SOPInstanceUID).addValue("ID_0247eb561");  // ID_0247eb561

            // Handler for received DICOM objects
            ReceivedObjectHandler receivedObjectHandler = new ReceivedObjectHandler() {
                @Override
                public void sendReceivedObjectIndication(String fileName, String transferSyntax, String callingAET) {
                    System.out.println("Received: " + fileName + " via " + callingAET);
                }
            };

            // Supported SOP Classes
            Set<String> supportedSOPClasses = new HashSet<>();
            supportedSOPClasses.add("1.2.840.10008.5.1.4.1.1.7");  // Secondary Capture Image Storage
            supportedSOPClasses.add("1.2.840.10008.5.1.4.1.1.4");  // MR Image Storage
            supportedSOPClasses.add("1.2.840.10008.5.1.4.1.1.2");  // CT Image Storage

            // Create output directory if it doesn't exist
            File outputDirectory = new File(outputDir);
            if (!outputDirectory.exists() && !outputDirectory.mkdirs()) {
                throw new IOException("Failed to create output directory: " + outputDir);
            }

            // Perform C-GET operation
            new GetSOPClassSCU(
                    HOST_SERVER,
                    PORT_SERVER,
                    AET_SERVER,
                    AET_CLIENT,
                    GetSOPClassSCU.StudyRootQueryRetrieveInformationModelGet, // Use Study Root Query/Retrieve Model
                    queryAttributes,       // Query attributes
                    new IdentifierHandler(),                  // Identifier handler (not used here)
                    outputDirectory,       // Save files to this directory
                    StoredFilePathStrategy.BYSOPINSTANCEUIDINSINGLEFOLDER, // File path strategy
                    receivedObjectHandler, // Handle received objects
                    supportedSOPClasses,   // Supported SOP Classes
                    true,                  // Allow their choice of transfer syntax
                    false,                 // Do not allow our choice of transfer syntax
                    false                  // Not as encoded
            );


            System.out.println("C-GET request completed successfully.");
        } catch (DicomException | DicomNetworkException | IOException e) {
            System.err.println("Error during C-GET request: " + e.getMessage()); //TODO: check why is the connection refused here
        }
    }

    private static String determineQueryRetrieveLevel(String studyUID, String seriesUID) {
        if (seriesUID != null) {
            return "IMAGE";
        } else if (studyUID != null) {
            return "SERIES";
        } else {
            return "STUDY";
        }
    }

    public static void retrieveImagesForPatient(String patientID, String outputDir) {
        List<StudySeriesInfo> studySeriesInfos = DicomCFind.getStudySeriesInfo(patientID);

        if (studySeriesInfos.isEmpty()) {
            System.out.println("No studies or series found for PatientID: " + patientID);
            return;
        }
        System.out.println("found Images: " + studySeriesInfos.size() + " for PatId: "+ patientID);

        for (StudySeriesInfo info : studySeriesInfos) {
            System.out.println("Retrieving images for:");
            System.out.println("  StudyInstanceUID: " + info.getStudyUID());
            System.out.println("  SeriesInstanceUID: " + info.getSeriesUID());
            retrieveData(patientID, info.getStudyUID(), info.getSeriesUID(), outputDir);
        }
    }
}
