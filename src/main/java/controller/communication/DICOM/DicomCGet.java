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

    /**
     * Retrieves DICOM data using the C-GET operation.
     * @param patientID The ID of the patient.
     * @param studyUID The unique identifier for the study.
     * @param seriesUID The unique identifier for the series.
     * @param sopInstanceIUD The unique identifier for the SOP instance.
     * @param outputDir The directory where the retrieved files will be saved.
     */
    public static void retrieveData(String patientID, String studyUID, String seriesUID, String sopInstanceIUD, String outputDir) {
        try {
            // Define query attributes for C-GET
            AttributeList queryAttributes = new AttributeList();

            if (sopInstanceIUD != null) {
                queryAttributes.putNewAttribute(TagFromName.SOPInstanceUID).addValue(sopInstanceIUD);  // ID_0247eb561 TODO: make it default
            }
            queryAttributes.putNewAttribute(TagFromName.QueryRetrieveLevel).addValue("IMAGE");
            queryAttributes.putNewAttribute(TagFromName.SOPInstanceUID).addValue(sopInstanceIUD);  // ID_0247eb561 TODO: make it default

            ReceivedObjectHandler receivedObjectHandler = new ReceivedObjectHandler() {
                @Override
                public void sendReceivedObjectIndication(String fileName, String transferSyntax, String callingAET) {
                    try {
                        // Log received file details
                        System.out.println("Received DICOM file: " + fileName + " via " + callingAET);

                        // Move received file to output directory
                        File receivedFile = new File(fileName);
                        File destinationFile = new File(outputDir, receivedFile.getName() + ".dcm");

                        if (receivedFile.renameTo(destinationFile)) {
                            System.out.println("Saved DICOM file to: " + destinationFile.getAbsolutePath());
                        } else {
                            System.err.println("Failed to save DICOM file: " + receivedFile.getAbsolutePath());
                        }
                    } catch (Exception e) {
                        System.err.println("Error while handling received file: " + e.getMessage());
                    }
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

    /**
     * Retrieves DICOM images for a specific patient.
     * @param patientID The ID of the patient whose images need to be retrieved.
     * @param outputDir The directory where the retrieved images will be stored.
     */
    public static void retrieveImagesForPatient(String patientID, String outputDir) {
        List<StudySeriesInfo> studySeriesInfos = DicomCFind.getStudySeriesInfo(patientID);

        if (studySeriesInfos.isEmpty()) {
            System.out.println("No studies or series found for PatientID: " + patientID);
            return;
        }
        System.out.println("Found Studies: " + studySeriesInfos.size() + " for PatientID: " + patientID);

        for (StudySeriesInfo studyInfo : studySeriesInfos) {
            System.out.println("Processing StudyInstanceUID: " + studyInfo.getStudyUID());

            for (StudySeriesInfo.SeriesInfo seriesInfo : studyInfo.getSeriesList()) {
                System.out.println("  Processing SeriesInstanceUID: " + seriesInfo.getSeriesUID());

                for (String sopInstanceUID : seriesInfo.getSopInstanceUIDs()) {
                    System.out.println("    Retrieving SOPInstanceUID: " + sopInstanceUID);
                    retrieveData(patientID, studyInfo.getStudyUID(), seriesInfo.getSeriesUID(), sopInstanceUID, outputDir);
                }
            }
        }
    }

}
