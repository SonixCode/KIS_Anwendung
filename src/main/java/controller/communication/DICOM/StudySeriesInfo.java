package controller.communication.DICOM;

import java.util.ArrayList;
import java.util.List;

/**
 * this is a helper class to store the series and sopInstances with respect to the DICOM hierarchy
 */
public class StudySeriesInfo {

    private final String studyUID; // Unique ID for the study
    private final List<SeriesInfo> seriesList; // List of series under the study

    public StudySeriesInfo(String studyUID) {
        this.studyUID = studyUID;
        this.seriesList = new ArrayList<>();
    }

    public String getStudyUID() {
        return studyUID;
    }

    public List<SeriesInfo> getSeriesList() {
        return seriesList;
    }

    public void addSeries(SeriesInfo seriesInfo) {
        this.seriesList.add(seriesInfo);
    }

    // Inner class for Series Information
    public static class SeriesInfo {
        private final String seriesUID; // Unique ID for the series
        private final List<String> sopInstanceUIDs; // List of SOP Instance UIDs under the series

        public SeriesInfo(String seriesUID) {
            this.seriesUID = seriesUID;
            this.sopInstanceUIDs = new ArrayList<>();
        }

        public String getSeriesUID() {
            return seriesUID;
        }

        public List<String> getSopInstanceUIDs() {
            return sopInstanceUIDs;
        }

        public void addSopInstanceUID(String sopInstanceUID) {
            this.sopInstanceUIDs.add(sopInstanceUID);
        }
    }
}

