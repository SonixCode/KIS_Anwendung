package controller.communication.DICOM;

import com.pixelmed.display.SingleImagePanel;
import com.pixelmed.display.SourceImage;
import javax.swing.*;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class DicomViewer {

    public static void displayFirstFrame(String filePath) {
        try {
            // Load the PNG file as an image
            File file = new File(filePath);
            if (!file.exists()) {
                throw new FileNotFoundException("File not found: " + filePath);
            }

            FileInputStream fileInputStream = new FileInputStream(file);
            Image image = new Image(fileInputStream);

            // Create an ImageView to display the image
            ImageView imageView = new ImageView(image);
            imageView.setPreserveRatio(true);
            imageView.setFitWidth(800);
            imageView.setFitHeight(600);

            // Wrap the ImageView in a StackPane
            StackPane root = new StackPane(imageView);

            // Create a new Stage to display the image
            Stage stage = new Stage();
            stage.setTitle("DICOM Image Viewer");
            stage.setScene(new Scene(root, 800, 600)); // Use StackPane as root
            stage.show();

        } catch (FileNotFoundException e) {
            System.err.println("Error: DICOM PNG file not found at " + filePath);
        } catch (Exception e) {
            System.err.println("Error displaying the PNG file: " + e.getMessage());
            e.printStackTrace();
        }
    }
}