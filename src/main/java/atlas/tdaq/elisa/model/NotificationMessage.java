package atlas.tdaq.elisa.model;

public class NotificationMessage {

    private String name;

    public NotificationMessage() {
    }

    public NotificationMessage(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
