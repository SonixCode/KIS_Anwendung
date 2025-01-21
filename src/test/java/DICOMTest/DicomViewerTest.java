package DICOMTest;

import com.pixelmed.display.SourceImage;
import controller.communication.DICOM.DicomViewer;
import org.junit.jupiter.api.Test;


import java.io.File;

import static org.junit.jupiter.api.Assertions.*;

public class DicomViewerTest {

    @Test
    public void testDisplayFirstFrame_withValidDicomFile() {
        // Path to a valid DICOM file (replace with an actual file path in your test environment)
        File dicomFile = new File("path/to/valid/dicom/file.dcm");

        // Ensure the file exists
        assertTrue(dicomFile.exists(), "The DICOM file does not exist. Check the file path.");

        try {
            // Load the DICOM file to verify it's valid
            SourceImage image = new SourceImage(dicomFile.getAbsolutePath());

            // Ensure the file contains at least one frame
            assertTrue(image.getNumberOfFrames() > 0, "The DICOM file contains no frames.");

            // Test the DICOM viewer method (you may need to comment out the JFrame part for headless testing)
            DicomViewer.displayFirstFrame(dicomFile);

            // If no exceptions occur, the test is successful
            System.out.println("DICOM file displayed successfully.");
        } catch (Exception e) {
            fail("Exception occurred while displaying the DICOM file: " + e.getMessage());
        }
    }

    @Test
    public void testDisplayFirstFrame_withInvalidDicomFile() {
        // Path to an invalid or non-DICOM file
        File invalidDicomFile = new File("path/to/invalid/dicom/file.txt");

        // Ensure the file exists
        assertTrue(invalidDicomFile.exists(), "The invalid file does not exist. Check the file path.");

        // Expect an exception when trying to load an invalid DICOM file
        Exception exception = assertThrows(Exception.class, () -> {
            DicomViewer.displayFirstFrame(invalidDicomFile);
        });

        assertNotNull(exception, "An exception was expected but none was thrown.");
        System.out.println("Caught expected exception for invalid DICOM file: " + exception.getMessage());
    }

    @Test
    public void testDisplayFirstFrame_withNonExistentFile() {
        // Path to a non-existent file
        File nonExistentFile = new File("path/to/nonexistent/file.dcm");

        // Ensure the file does not exist
        assertFalse(nonExistentFile.exists(), "The file exists when it shouldn't.");

        // Expect an exception when trying to load a non-existent file
        Exception exception = assertThrows(Exception.class, () -> {
            DicomViewer.displayFirstFrame(nonExistentFile);
        });

        assertNotNull(exception, "An exception was expected but none was thrown.");
        System.out.println("Caught expected exception for non-existent file: " + exception.getMessage());
    }
}
