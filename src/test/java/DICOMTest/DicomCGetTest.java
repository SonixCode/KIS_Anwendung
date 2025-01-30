package DICOMTest;


import controller.communication.DICOM.DicomCGet;
import org.junit.jupiter.api.Test;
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


