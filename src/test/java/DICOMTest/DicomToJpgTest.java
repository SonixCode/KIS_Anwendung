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

        File convertedDirectory = new File(resourcesDirectory, "convertedToPng");
        File[] pngFiles = convertedDirectory.listFiles((dir, name) -> name.toLowerCase().endsWith(".png"));

        assert pngFiles != null;
        for (File pngFile : pngFiles) {
            System.out.println("Verified PNG file created: " + pngFile.getAbsolutePath());
        }
    }
}
