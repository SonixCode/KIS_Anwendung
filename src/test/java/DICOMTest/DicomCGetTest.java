package DICOMTest;

import controller.communication.DICOM.DicomCGet;
import org.junit.jupiter.api.Test;

import java.io.File;

public class DicomCGetTest {

    @Test
    public void testRetrieveImagesForPatient() {
        // Arrange
        String patientID = "99001";
        String outputDir = "dicom-images-test";

        // Act
        DicomCGet.retrieveImagesForPatient(patientID, outputDir);

        // Assert
        File outputDirectory = new File(outputDir);

        if (outputDirectory.exists() && outputDirectory.isDirectory()) {
            File[] files = outputDirectory.listFiles((dir, name) -> name.endsWith(".dcm"));
            if (files != null && files.length > 0) {
                System.out.println("Retrieved DICOM images:");
                for (File file : files) {
                    System.out.println(" - " + file.getName());
                }
            } else {
                System.out.println("No DICOM images found in the output directory.");
            }
        } else {
            System.out.println("Output directory was not created.");
        }
    }
}

