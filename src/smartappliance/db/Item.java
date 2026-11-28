package smartappliance.db;

/** Small id + label pair used to fill combo boxes. */
public record Item(int id, String label) {
    @Override public String toString() { return label; }
}
