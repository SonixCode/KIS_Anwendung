package DICOMTest;

import com.pixelmed.dicom.*;
import com.pixelmed.network.DicomNetworkException;
import com.pixelmed.network.GetSOPClassSCU;
import com.pixelmed.network.IdentifierHandler;
import com.pixelmed.network.ReceivedObjectHandler;
import com.pixelmed.slf4j.Logger;
import com.pixelmed.slf4j.LoggerFactory;
import controller.communication.DICOM.DicomCGet;
import org.junit.Assert;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static controller.communication.DICOM.DicomConfiguration.*;

public class DicomCGetTest {

    @Test
    public void testIfImagesFound(){
        String patientID = "99001";
        String outputDir = "dicom-images-test";

        DicomCGet.retrieveImagesForPatient(patientID, outputDir);
    }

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

