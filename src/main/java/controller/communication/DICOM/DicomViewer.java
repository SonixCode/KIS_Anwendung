package controller.communication.DICOM;

import com.pixelmed.display.SingleImagePanel;
import com.pixelmed.display.SourceImage;
import javax.swing.*;
import java.io.File;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

public class DicomViewer extends Application {

    private static String imagePath;

    /**
     * Displays the first frame of a PNG image using JavaFX.
     *
     * @param filePath The path to the PNG file.
     */
    public static void displayFirstFrame(String filePath) {
        imagePath = filePath;
        Application.launch(DicomViewer.class);
    }

    @Override
    public void start(Stage primaryStage) {
        Image image = new Image("file:" + imagePath);
        ImageView imageView = new ImageView(image);
        imageView.setPreserveRatio(true);
        imageView.setFitWidth(800);
        imageView.setFitHeight(600);

        Pane pane = new Pane(imageView);

        Scene scene = new Scene(pane, 600, 600);
        primaryStage.setTitle("PNG Viewer");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

}