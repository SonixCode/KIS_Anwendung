package controller.communication.DICOM;

import com.pixelmed.dicom.DicomException;
import com.pixelmed.display.ConsumerFormatImageMaker;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class DicomToJpg {

    /**
     * Converts all DICOM files in the given directory to PNG format
     * and saves them in a `convertedToPng` subdirectory.
     *
     * @param directoryPath The path to the directory containing DICOM files.
     */
    public void convertAllDicomFiles(String directoryPath) {
        File directory = new File(directoryPath);

        if (!directory.exists() || !directory.isDirectory()) {
            System.err.println("Invalid directory: " + directoryPath);
            return;
        }

        // Create the "convertedToPng" subdirectory
        File convertedDirectory = new File(directory, "convertedToPng");
        if (!convertedDirectory.exists() && !convertedDirectory.mkdirs()) {
            System.err.println("Failed to create 'convertedToPng' directory.");
            return;
        }

        // List all .dcm files in the directory
        File[] dicomFiles = directory.listFiles((dir, name) -> name.toLowerCase().endsWith(".dcm"));
        if (dicomFiles == null || dicomFiles.length == 0) {
            System.out.println("No DICOM files found in directory: " + directoryPath);
            return;
        }

        System.out.println("Found " + dicomFiles.length + " DICOM files. Starting conversion...");

        for (File dicomFile : dicomFiles) {
            try {
                String dicomFilename = dicomFile.getName();
                String pngFilename = dicomFilename.replaceAll("\\.dcm$", ".png");
                Path pngFilePath = Path.of(convertedDirectory.getAbsolutePath(), pngFilename);

                // Perform the conversion
                conversionOfDicomToJava(dicomFile.getAbsolutePath(), pngFilePath.toString());

                if (Files.exists(pngFilePath)) {
                    System.out.println("Successfully converted: " + dicomFilename + " -> " + pngFilename);
                } else {
                    System.err.println("Failed to convert: " + dicomFilename);
                }
            } catch (Exception e) {
                System.err.println("Error converting file: " + dicomFile.getName() + " - " + e.getMessage());
            }
        }
    }

    /**
     * Converts a single DICOM file to PNG format.
     *
     * @param dicomFilePath The full path of the DICOM file.
     * @param pngFilePath   The full path of the output PNG file.
     */
    public void conversionOfDicomToJava(String dicomFilePath, String pngFilePath) {
        try {
            ConsumerFormatImageMaker.convertFileToEightBitImage(dicomFilePath, pngFilePath, "png");
            System.out.printf("Converted DICOM file to PNG at: %s\n", pngFilePath);
        } catch (DicomException | IOException e) {
            System.err.println("Error during DICOM-to-PNG conversion: " + e.getMessage());
        }
    }
}
