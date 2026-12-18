package me.localfsg;

/** Each seed type is ONE overworld structure near spawn (no combos). */
public enum SeedType {
    VILLAGE("Village", "A village within ~128 blocks of spawn"),
    DESERT_TEMPLE("Desert Temple", "A desert temple within ~160 blocks of spawn"),
    RUINED_PORTAL("Ruined Portal", "A (non-underwater) ruined portal within ~128 blocks of spawn"),
    BURIED_TREASURE("Buried Treasure", "A beach buried treasure within ~160 blocks of spawn"),
    RANDOM("Random", "Picks one of the four above each time");

    public final String label;
    public final String desc;

    SeedType(String label, String desc) { this.label = label; this.desc = desc; }

    public static SeedType byName(String n) {
        for (SeedType t : values()) if (t.name().equalsIgnoreCase(n)) return t;
        return VILLAGE;
    }
}
