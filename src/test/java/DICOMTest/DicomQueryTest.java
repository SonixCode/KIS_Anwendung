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
    public void testQueryPatients() {
        // Query for patients
        List<AttributeList> results = DicomQuery.queryPatients();

        if (results.isEmpty()) {
            System.out.println("Keine Patienten gefunden.");
        } else {
            System.out.println("Gefundene Patienten: ");
            for (AttributeList result : results) {
                System.out.println(result.toString());

                // Safely retrieve attributes, defaulting to an empty string if missing
                String patientID = getAttributeValue(result, TagFromName.PatientID);
                String studyUID = getAttributeValue(result, TagFromName.StudyInstanceUID);
                String seriesUID = getAttributeValue(result, TagFromName.SeriesInstanceUID);

                // Check if patientID and studyUID are valid
                if (!patientID.isEmpty() && !studyUID.isEmpty()) {
                    // Define an output directory for downloaded images
                    String outputDir = "dicom-images/" + patientID;
                    File outputDirectory = new File(outputDir);

                    // Retrieve images
                    DicomRetrieve.retrieveData(patientID, studyUID, seriesUID, outputDir);

                    // Display the first image if the retrieval was successful
                    File[] dicomFiles = outputDirectory.listFiles((dir, name) -> name.endsWith(".dcm"));
                    if (dicomFiles != null && dicomFiles.length > 0) {
                        File firstImage = dicomFiles[0]; // Use the first file in the directory
                        try {
                            DicomViewer.displayFirstFrame(firstImage);
                        } catch (Exception e) {
                            System.err.println("Fehler beim Anzeigen des Bildes: " + e.getMessage());
                        }
                    } else {
                        System.out.println("Keine DICOM-Bilder gefunden für PatientID: " + patientID);
                    }
                } else {
                    System.out.println("Ungültige PatientID oder StudyUID für das Ergebnis: " + result);
                }
            }
        }
    }

    /**
     * Retrieves the string value of an attribute, or returns an empty string if the attribute is null.
     *
     * @param attributeList The list of attributes.
     * @param tag           The tag of the attribute to retrieve.
     * @return The string value of the attribute, or an empty string if not found.
     */
    private String getAttributeValue(AttributeList attributeList, AttributeTag tag) {
        Attribute attribute = attributeList.get(tag);
        return attribute != null ? attribute.getSingleStringValueOrEmptyString() : "";
    }
}