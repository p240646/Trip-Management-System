package models;

public class Document {
    private String id;
    private String filePath;
    private String type; // e.g. "Consent Form", "Medical"
    private boolean verified;
    private Registration registration;

    public Document(String id, String filePath, String type) {
        this.id = id;
        this.filePath = filePath;
        this.type = type;
        this.verified = false;
    }

    public String getId() { return id; }
    public String getFilePath() { return filePath; }
    public String getType() { return type; }
    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }

    public Registration getRegistration() { return registration; }
    public void setRegistration(Registration registration) { this.registration = registration; }
}
