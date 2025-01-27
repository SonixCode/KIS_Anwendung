package DICOMTest;

import controller.communication.DICOM.DicomViewer;
import org.junit.jupiter.api.Test;


import java.io.File;

import static org.junit.jupiter.api.Assertions.*;

public class DicomViewerTest {


    @Test
    public void testDisplayFirstFrame() { //TODO check later
        DicomViewer dicomViewer = new DicomViewer();
        DicomViewer.displayFirstFrame("dicom-images-test/convertedToPng/ID_00f04769e.png");



    }
}
