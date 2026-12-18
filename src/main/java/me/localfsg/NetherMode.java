package me.localfsg;

/** Extra requirement near where you enter the Nether (structure position / 8). */
public enum NetherMode {
    BOTH("Fortress + Bastion", "Both a fortress AND a bastion within ~192 Nether blocks of your Nether entry"),
    EITHER("Fortress or Bastion", "A fortress OR a bastion within ~128 Nether blocks of your Nether entry"),
    OFF("Off", "No Nether requirement");

    public final String label;
    public final String desc;

    NetherMode(String label, String desc) { this.label = label; this.desc = desc; }

    public NetherMode next() { return values()[(ordinal() + 1) % values().length]; }

    public static NetherMode byName(String n) {
        for (NetherMode m : values()) if (m.name().equalsIgnoreCase(n)) return m;
        return BOTH;
    }
}
