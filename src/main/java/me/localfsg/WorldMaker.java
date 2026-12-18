package me.localfsg;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.SaveLevelScreen;
import net.minecraft.resource.DataPackSettings;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.registry.RegistryTracker;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;
import net.minecraft.world.gen.GeneratorOptions;
import net.minecraft.world.level.LevelInfo;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Properties;

public final class WorldMaker {
    private WorldMaker() {}

    /** Leaves the current world (if any), then creates + joins a new survival world with the given seed. */
    public static void createWorld(long seed) {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.world != null) {
            mc.world.disconnect();
            mc.disconnect(new SaveLevelScreen(new TranslatableText("menu.savingLevel")));
        }

        String name = "FSG " + new SimpleDateFormat("MMdd-HHmmss").format(new Date());

        Properties p = new Properties();
        p.put("level-seed", Long.toString(seed));
        p.put("generate-structures", "true");
        p.put("level-type", "default");

        RegistryTracker.Modifiable tracker = RegistryTracker.create();
        GeneratorOptions options = GeneratorOptions.fromProperties(p);
        LevelInfo info = new LevelInfo(name, GameMode.SURVIVAL, false, Difficulty.EASY, false, new GameRules(), DataPackSettings.SAFE_MODE);

        mc.method_29607(name, info, tracker, options); // "createWorld" in later yarn builds
        SeedBank.prefetch(Config.type, Config.nether, 20); // have the next seed ready (after world gen settles)
    }
}
