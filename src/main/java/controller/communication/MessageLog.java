package controller.communication;

/**
 * The MessageLog class represents a log entry for HL7 messages (ADT and BAR)
 * and their associated timestamps.
 */
public class MessageLog {
    private String adtMessage;
    private String barMessage;
    private String date;

    /**
     * Constructs a new MessageLog instance.
     *
     * @param adtMessage the content of the ADT A01 message (can be null if not applicable)
     * @param barMessage the content of the BAR P05 message (can be null if not applicable)
     * @param date       the timestamp when the message was logged, formatted as a String
     */
    public MessageLog(String adtMessage, String barMessage, String date) {
        this.adtMessage = adtMessage;
        this.barMessage = barMessage;
        this.date = date;
    }

    /**
     * Gets the ADT A01 message content.
     *
     * @return the ADT message content, or null if not applicable
     */
    public String getAdtMessage() {
        return adtMessage;
    }

    /**
     * Gets the BAR P05 message content.
     *
     * @return the BAR message content, or null if not applicable
     */
    public String getBarMessage() {
        return barMessage;
    }

    /**
     * Gets the timestamp of the message log.
     *
     * @return the timestamp formatted as a String
     */
    public String getDate() {
        return date;
    }
}