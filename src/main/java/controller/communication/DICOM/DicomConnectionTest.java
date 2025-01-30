package controller.communication.DICOM;

import com.pixelmed.dicom.DicomException;
import com.pixelmed.network.DicomNetworkException;
import com.pixelmed.network.VerificationSOPClassSCU;
import java.io.IOException;

import static controller.communication.DICOM.DicomConfiguration.*;


/**
 * a class to test the  DICOM connection
 */
public class DicomConnectionTest {
    public static void main(String[] args) {
        try {
            new VerificationSOPClassSCU(HOST_SERVER, PORT_SERVER, AET_SERVER, AET_CLIENT, false);
            System.out.printf("Connection successful: HOST=[%s:%d], AET Server=[%s], AET Client=[%s]\n",
                    HOST_SERVER, PORT_SERVER, AET_SERVER, AET_CLIENT);
        } catch (DicomException | DicomNetworkException | IOException e) {
            System.err.println("Connection failed: " + e.getMessage());
        }
    }
}
