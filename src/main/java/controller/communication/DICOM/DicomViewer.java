package controller.communication.DICOM;

import com.pixelmed.display.SingleImagePanel;
import com.pixelmed.dicom.*;
import com.pixelmed.display.SourceImage;

import javax.swing.*;
import java.io.File;

public class DicomViewer {

    public static void displayFirstFrame(File dicomFile) {
        try {
            // Lese das DICOM-Bild
            SourceImage image = new SourceImage(dicomFile.getAbsolutePath());

            if (image.getNumberOfFrames() > 0) {
                System.out.println("Anzahl Frames: " + image.getNumberOfFrames());

                // Zeige den ersten Frame an
                SingleImagePanel imagePanel = new SingleImagePanel(image); // Frame 0
                JFrame frame = new JFrame("DICOM Viewer");
                frame.add(imagePanel);
                frame.setSize(800, 600);
                frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                frame.setVisible(true);
            } else {
                System.out.println("Kein Frame in der Datei gefunden.");
            }

        } catch (Exception e) {
            System.err.println("Fehler beim Anzeigen des DICOM-Bildes: " + e.getMessage());
        }
    }
}

