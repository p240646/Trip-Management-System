package models;

import java.util.Date;

public class Notification {
    private String id;
    private String message;
    private User recipient;
    private String channel; // "Email", "SMS", "In-App"
    private Date sentAt;

    public Notification(String id, String message, User recipient, String channel) {
        this.id = id;
        this.message = message;
        this.recipient = recipient;
        this.channel = channel;
        this.sentAt = new Date();
    }

    public String getMessage() {
        return message;
    }

    public User getRecipient() {
        return recipient;
    }

    public String getChannel() {
        return channel;
    }

    public Date getSentAt() {
        return sentAt;
    }
}
