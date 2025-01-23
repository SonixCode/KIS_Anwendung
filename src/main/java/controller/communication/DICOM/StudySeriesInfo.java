package controller.communication.DICOM;

public class StudySeriesInfo {
    private final String studyUID;
    private final String seriesUID;
    private final String sopInstanceUID;

    public StudySeriesInfo(String studyUID, String seriesUID, String sopInstanceUID) {
        this.studyUID = studyUID;
        this.seriesUID = seriesUID;
        this.sopInstanceUID = sopInstanceUID;
    }

    public String getStudyUID() {
        return studyUID;
    }

    public String getSeriesUID() {
        return seriesUID;
    }

    public String getSopInstanceUID() {
        return sopInstanceUID;
    }

    @Override
    public String toString() {
        return "StudySeriesInfo{" +
                "studyUID='" + studyUID + '\'' +
                ", seriesUID='" + seriesUID + '\'' +
                ", sopInstanceUID='" + sopInstanceUID + '\'' +
                '}';
    }
}

