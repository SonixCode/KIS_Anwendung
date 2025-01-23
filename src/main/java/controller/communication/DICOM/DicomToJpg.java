package controller.communication.DICOM;

import com.pixelmed.dicom.DicomException;
import com.pixelmed.display.ConsumerFormatImageMaker;

import java.io.IOException;
import java.nio.file.Path;


public class DicomToJpg {
    //private static final String resourcesDirectory = "src/test/resources";
    //private static final String dicomFilename = "dicom-test.dcm";

    public void conversionOfDicomToJava( String resourcesDirectory, String dicomFilename  ) {
        Path resourceDir = Path.of(resourcesDirectory);
        Path dicomPath = resourceDir.resolve(dicomFilename);
        Path destinationPath = resourceDir.resolve(String.format("%s.png", dicomFilename));
        try {
            ConsumerFormatImageMaker.convertFileToEightBitImage(dicomPath.toString(), destinationPath.toString(), "png");
            System.out.printf("Created PNG file at %s\n", destinationPath.toAbsolutePath());
        } catch (DicomException | IOException e) {
            System.err.println(e.getMessage());
            System.out.println("Could not convert the DICOM file to PNG");
        }
    }
}
