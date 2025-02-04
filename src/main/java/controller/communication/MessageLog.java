package controller.communication;

/**
 * The MessageLog class represents a log entry for HL7 messages (ADT and BAR)
 * and their associated timestamps.
 * <p>
 * This class is used to store and retrieve details of ADT A01 messages,
 * BAR P05 messages, their associated ACK messages, and the timestamp of when
 * the log entry was created.
 * </p>
 */
public class MessageLog {
    private String adtMessage;
    private String barMessage;
    private String ackMessage;
    private String date;

    /**
     * Constructs a new MessageLog instance.
     *
     * @param adtMessage the content of the ADT A01 message (can be null if not applicable)
     * @param barMessage the content of the BAR P05 message (can be null if not applicable)
     * @param ackMessage the content of the ACK message (can be null if not applicable)
     * @param date       the timestamp when the message was logged, formatted as a String
     */
    public MessageLog(String adtMessage, String barMessage, String ackMessage, String date) {
        this.adtMessage = adtMessage;
        this.barMessage = barMessage;
        this.ackMessage = ackMessage;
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
     * Sets the ADT A01 message content.
     *
     * @param adtMessage the ADT message content to set
     */
    public void setAdtMessage(String adtMessage) {
        this.adtMessage = adtMessage;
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
     * Sets the BAR P05 message content.
     *
     * @param barMessage the BAR message content to set
     */
    public void setBarMessage(String barMessage) {
        this.barMessage = barMessage;
    }

    /**
     * Gets the ACK message content.
     *
     * @return the ACK message content, or null if not applicable
     */
    public String getAckMessage() {
        return ackMessage;
    }

    /**
     * Sets the ACK message content.
     *
     * @param ackMessage the ACK message content to set
     */
    public void setAckMessage(String ackMessage) {
        this.ackMessage = ackMessage;
    }

    /**
     * Gets the timestamp of the message log.
     *
     * @return the timestamp formatted as a String
     */
    public String getDate() {
        return date;
    }

    /**
     * Sets the timestamp of the message log.
     *
     * @param date the timestamp formatted as a String to set
     */
    public void setDate(String date) {
        this.date = date;
    }
}
