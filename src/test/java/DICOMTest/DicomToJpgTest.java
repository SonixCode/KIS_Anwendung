package DICOMTest;

import controller.communication.DICOM.DicomToJpg;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class DicomToJpgTest {

    @Test
    public void testDicomToPngConversion() {
        String resourcesDirectory = "dicom-images-test";
        String dicomFilename = "ID_0247eb561";  //dicom-images-test/ID_0247eb561

        Path resourceDir = Path.of(resourcesDirectory);


        DicomToJpg dicomToJpg = new DicomToJpg();
        dicomToJpg.conversionOfDicomToJava(resourcesDirectory, dicomFilename);

        File pngFile = resourceDir.resolve(String.format("%s.png", dicomFilename)).toFile();
        assertTrue(pngFile.exists(), "PNG file was not created from the DICOM file");
        System.out.println("PNG file created successfully at: " + pngFile.getAbsolutePath());
    }
}
