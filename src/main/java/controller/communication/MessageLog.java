package controller.communication;

/**
 * This class represents a log entry for messages processed by the system.
 * It is used to store the message content and the date it was processed or logged.
 *
 * Purpose:
 * - To keep a record of HL7 messages that have been received or sent.
 */
public class MessageLog {
    private String message;
    private String date;

    /**
     * Constructor to initialize a log entry with the message content and date.
     *
     * @param message The content of the message.
     * @param date The date when the message was processed or logged.
     */
    public MessageLog(String message, String date) {
        this.message = message;
        this.date = date;
    }

    /**
     * Gets the content of the logged message.
     *
     * @return The content of the message.
     */
    public String getMessage() {
        return message;
    }

    /**
     * Gets the date when the message was processed or logged.
     *
     * @return The date of the message log.
     */
    public String getDate() {
        return date;
    }
}
