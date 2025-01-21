package controller.communication.DICOM;

import com.pixelmed.dicom.*;
import com.pixelmed.network.DicomNetworkException;
import com.pixelmed.network.IdentifierHandler;
import com.pixelmed.network.FindSOPClassSCU;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static controller.communication.DICOM.DicomConfiguration.*;

/**
 * C-find
 */

public class DicomQuery {

    /**
     * Queries the PACS for patients using the Patient Root Query/Retrieve Information Model.
     *
     * @return List of DICOM AttributeList containing patient information.
     */
    public static List<AttributeList> queryPatients() {
        return queryDicom("1.2.840.10008.5.1.4.1.2.1.1", "PATIENT");
    }

    /**
     * Queries the PACS for CT Image Storage SOP Class.
     *
     * @return List of DICOM AttributeList containing CT image information.
     */
    public static List<AttributeList> queryCTImages() {
        return queryDicom("1.2.840.10008.5.1.4.1.1.4", "IMAGE");
    }

    /**
     * Queries the PACS for Secondary Capture Image Storage SOP Class.
     *
     * @return List of DICOM AttributeList containing Secondary Capture image information.
     */
    public static List<AttributeList> querySecondaryCaptureImages() {
        return queryDicom("1.2.840.10008.5.1.4.1.1.7", "IMAGE");
    }

    /**
     * Generic DICOM query method for a given SOP Class UID and Query Retrieve Level.
     *
     * @param sopClassUID The SOP Class UID to query.
     * @param queryLevel  The query retrieve level (e.g., "PATIENT", "STUDY", "SERIES", "IMAGE").
     * @return List of DICOM AttributeList containing the query results.
     */
    private static List<AttributeList> queryDicom(String sopClassUID, String queryLevel) {
        List<AttributeList> results = new ArrayList<>();

        try {
            AttributeList queryAttributes = new AttributeList();
            queryAttributes.putNewAttribute(TagFromName.PatientName).addValue("*");
            queryAttributes.putNewAttribute(TagFromName.PatientID).addValue("*");
            queryAttributes.putNewAttribute(TagFromName.QueryRetrieveLevel).addValue(queryLevel);

            new FindSOPClassSCU(
                    HOST_SERVER,
                    PORT_SERVER,
                    AET_SERVER,
                    AET_CLIENT,
                    sopClassUID,
                    queryAttributes,
                    new IdentifierHandler() {
                        @Override
                        public void doSomethingWithIdentifier(AttributeList identifier) {
                            results.add(identifier);
                        }
                    }
            );

        } catch (DicomException | DicomNetworkException | IOException e) {
            System.err.println("Query failed for SOP Class " + sopClassUID + ": " + e.getMessage());
        }

        return results;
    }
}
