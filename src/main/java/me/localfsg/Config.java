package me.localfsg;

import net.fabricmc.loader.api.FabricLoader;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Config {
    public static volatile SeedType type = SeedType.VILLAGE;
    public static volatile NetherMode nether = NetherMode.BOTH;

    private Config() {}

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("localfsg.properties"); }

    public static void load() {
        try {
            Path f = file();
            if (!Files.exists(f)) return;
            Properties p = new Properties();
            try (InputStream in = Files.newInputStream(f)) { p.load(in); }
            type = SeedType.byName(p.getProperty("type", type.name()));
            nether = NetherMode.byName(p.getProperty("nether", nether.name()));
        } catch (Exception ignored) {}
    }

    public static void save() {
        try {
            Properties p = new Properties();
            p.setProperty("type", type.name());
            p.setProperty("nether", nether.name());
            try (OutputStream out = Files.newOutputStream(file())) { p.store(out, "Local FSG"); }
        } catch (Exception ignored) {}
    }
}
