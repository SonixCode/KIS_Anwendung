package DICOMTest;

import controller.communication.DICOM.DicomToJpg;
import org.junit.jupiter.api.Test;

import java.io.File;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class DicomToJpgTest {

    @Test
    public void testDicomToPngConversionForAllFiles() {
        String resourcesDirectory = "dicom-images-test";

        DicomToJpg dicomToJpg = new DicomToJpg();
        dicomToJpg.convertAllDicomFiles(resourcesDirectory);

        // Verify the presence of converted PNG files in the "convertedToPng" directory
        File convertedDirectory = new File(resourcesDirectory, "convertedToPng");
        File[] pngFiles = convertedDirectory.listFiles((dir, name) -> name.toLowerCase().endsWith(".png"));

        assertTrue(convertedDirectory.exists() && convertedDirectory.isDirectory(), "'convertedToPng' directory does not exist.");
        assertTrue(pngFiles != null && pngFiles.length > 0, "No PNG files were created in the 'convertedToPng' directory.");

        for (File pngFile : pngFiles) {
            System.out.println("Verified PNG file created: " + pngFile.getAbsolutePath());
        }
    }
}
