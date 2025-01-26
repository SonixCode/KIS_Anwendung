package controller.communication.DICOM;

import com.pixelmed.display.SingleImagePanel;
import com.pixelmed.display.SourceImage;
import javax.swing.*;
import java.io.File;

public class DicomViewer {

    /**
     * Displays the first frame of a PNG image using SingleImagePanel.
     *
     * @param filePath The path to the PNG file.
     */
    public static void displayFirstFrame(String filePath) {
        try {
            // Ensure the file exists
            File file = new File(filePath);
            if (!file.exists()) {
                System.err.println("Die Datei existiert nicht: " + filePath);
                return;
            }

            // Convert the PNG file to a SourceImage
            SourceImage sourceImage = new SourceImage(file.getAbsolutePath());

            // Check for frames in the image
            if (sourceImage.getNumberOfFrames() > 0) {
                System.out.println("Anzahl Frames: " + sourceImage.getNumberOfFrames());

                // Use SingleImagePanel to display the first frame
                SingleImagePanel imagePanel = new SingleImagePanel(sourceImage);
                JFrame frame = new JFrame("DICOM Viewer - Single Image");
                frame.add(imagePanel);
                frame.setSize(800, 600);
                frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                frame.setVisible(true);
            } else {
                System.out.println("Kein Frame in der Datei gefunden.");
            }

        } catch (Exception e) {
            System.err.println("Fehler beim Anzeigen der Datei: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
