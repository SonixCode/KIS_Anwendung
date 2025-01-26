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
    public void testIfImagesFound_1(){
        String patientID = "99001";
        String outputDir = "dicom-images-test";

        DicomCGet.retrieveImagesForPatient(patientID, outputDir);
    }
    @Test
    public void testIfImagesFound_2(){
        String patientID = "99002";
        String outputDir = "dicom-images-test";

        DicomCGet.retrieveImagesForPatient(patientID, outputDir);
    }
}


