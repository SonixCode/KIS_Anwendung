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

    private final Logger logger = LoggerFactory.getLogger(DicomCGetTest.class);

    static final String SOPINSTANCEUID = "2.16.124.113543.6004.101.103.20021117.190619.1.001.001";
    static Set<String> sopClassesExpected = new HashSet<>(List.of("1.2.840.10008.5.1.4.1.1.7"));


    @Test
    public void canCGet() { // given Test
        // http://www.dclunie.com/pixelmed/software/javadoc/com/pixelmed/network/GetSOPClassSCU.html
        try {
            Path dicomDestinationPath = Files.createTempDirectory("pixelmed");
            AttributeList attributeList = new AttributeList();
            Attribute attribute = new CodeStringAttribute(TagFromName.QueryRetrieveLevel);
            attribute.addValue("IMAGE");
            attributeList.put(TagFromName.QueryRetrieveLevel, attribute);
            attribute = new UniqueIdentifierAttribute(TagFromName.SOPInstanceUID);
            attribute.addValue(SOPINSTANCEUID);
            attributeList.put(TagFromName.SOPInstanceUID, attribute);


            new GetSOPClassSCU(
                    HOST_SERVER,
                    PORT_SERVER,
                    AET_SERVER,
                    AET_CLIENT,
                    GetSOPClassSCU.StudyRootQueryRetrieveInformationModelGet,
                    attributeList,
                    new IdentifierHandler(),
                    dicomDestinationPath.toFile(),
                    StoredFilePathStrategy.BYSOPINSTANCEUIDINSINGLEFOLDER,
                    new OurCGetOperationStoreHandler(),
                    sopClassesExpected,
                    true,
                    false,
                    false
            );
            logger.info("Successful C-GET to {}", dicomDestinationPath.toAbsolutePath());
        } catch (DicomException | DicomNetworkException | IOException e) {
            Assert.fail("Could not perform C-GET operation: " + e.getMessage());
        }
    }

    static class OurCGetOperationStoreHandler extends ReceivedObjectHandler {

        private final Logger logger = LoggerFactory.getLogger(DicomCGetTest.class);

        @Override
        public void sendReceivedObjectIndication(String filename, String transferSyntax, String calledAetTitle) {
            logger.warn("Incoming data from {}; filename={}, transferSyntax={}", calledAetTitle, filename, transferSyntax);
        }

    }

}

