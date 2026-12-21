public class LocationNode {
    String name;
    char type; // 'H' = Hospital, 'N' = Normal
    int index;
    boolean active;

    public LocationNode(String name, char type, int index) {
        this.name = name;
        this.type = Character.toUpperCase(type);
        this.index = index;
        this.active = true;
    }

    public String getTypeLabel() {
        return type == 'H' ? "Hospital" : "Normal";
    }
}