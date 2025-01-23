package DICOMTest;

import controller.communication.DICOM.DicomToJpg;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class DicomToJpgTest {

    @Test
    public void testDicomToPngConversion() {
        // Arrange
        String resourcesDirectory = "dicom-images-test";
        String dicomFilename = "ID_0247eb561";  //dicom-images-test/ID_0247eb561

        // Create the directory and sample DICOM file for testing
        Path resourceDir = Path.of(resourcesDirectory);
        File testDir = resourceDir.toFile();
        if (!testDir.exists()) {
            assertTrue(testDir.mkdirs(), "Failed to create test directory");
        }

        // Ensure the test DICOM file exists
        File dicomFile = resourceDir.resolve(dicomFilename).toFile();
        assertTrue(dicomFile.exists(), "Test DICOM file does not exist: " + dicomFile.getAbsolutePath());

        // Act
        DicomToJpg dicomToJpg = new DicomToJpg();
        dicomToJpg.conversionOfDicomToJava(resourcesDirectory, dicomFilename);

        // Assert
        File pngFile = resourceDir.resolve(String.format("%s.png", dicomFilename)).toFile();
        assertTrue(pngFile.exists(), "PNG file was not created from the DICOM file");
        System.out.println("PNG file created successfully at: " + pngFile.getAbsolutePath());
    }
}
