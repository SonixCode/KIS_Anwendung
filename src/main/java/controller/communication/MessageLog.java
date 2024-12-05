package controller.communication;

public class MessageLog {
    private String message;
    private String date;

    public MessageLog(String message, String date) {
        this.message = message;
        this.date = date;
    }

    public String getMessage() {
        return message;
    }

    public String getDate() {
        return date;
    }
}
