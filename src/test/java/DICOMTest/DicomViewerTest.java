package DICOMTest;

import controller.communication.DICOM.DicomViewer;
import org.junit.jupiter.api.Test;


import java.io.File;

import static org.junit.jupiter.api.Assertions.*;

public class DicomViewerTest {


    @Test
    public void testDisplayFirstFrame() { //TODO check later
        DicomViewer dicomViewer = new DicomViewer();
        DicomViewer.displayFirstFrame("dicom-images-test/ID_0247eb561.png");



    }
}
