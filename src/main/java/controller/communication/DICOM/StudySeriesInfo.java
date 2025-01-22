package controller.communication.DICOM;

public class StudySeriesInfo {
    private final String studyUID;
    private final String seriesUID;

    public StudySeriesInfo(String studyUID, String seriesUID) {
        this.studyUID = studyUID;
        this.seriesUID = seriesUID;
    }

    public String getStudyUID() {
        return studyUID;
    }

    public String getSeriesUID() {
        return seriesUID;
    }
}

