package me.localfsg;

import net.fabricmc.api.ClientModInitializer;

public class LocalFsgClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config.load();
        SeedBank.prefetch(Config.type, Config.nether, 3); // so the first click is instant
    }
}
