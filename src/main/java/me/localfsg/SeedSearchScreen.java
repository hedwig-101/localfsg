package me.localfsg;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;
import net.minecraft.text.TranslatableText;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class SeedSearchScreen extends Screen {
    private final Screen parent;
    private final SeedType type = Config.type;
    private final NetherMode nether = Config.nether;
    private final AtomicInteger tested = new AtomicInteger();
    private final AtomicBoolean cancel = new AtomicBoolean();
    private CompletableFuture<Long> future;
    private boolean launched;

    public SeedSearchScreen(Screen parent) {
        super(new LiteralText("Finding seed"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        if (future == null) {
            Long banked = SeedBank.take(type, nether);
            future = banked != null
                    ? CompletableFuture.completedFuture(banked)
                    : CompletableFuture.supplyAsync(() -> SeedFinder.find(type, nether, tested, cancel));
        }
        this.addButton(new ButtonWidget(this.width / 2 - 100, this.height / 2 + 30, 200, 20,
                new TranslatableText("gui.cancel"), b -> this.onClose()));
    }

    @Override
    public void tick() {
        if (!launched && future != null && future.isDone() && !future.isCompletedExceptionally()) {
            Long seed = future.getNow(null);
            if (seed != null) {
                launched = true;
                WorldMaker.createWorld(seed);
            }
        }
    }

    @Override
    public void render(MatrixStack m, int mouseX, int mouseY, float delta) {
        this.renderBackground(m);
        String what = type.label + (nether == NetherMode.OFF ? "" : " + " + nether.label);
        drawCenteredText(m, this.textRenderer, new LiteralText("Finding a seed: " + what + "..."), this.width / 2, this.height / 2 - 20, 0xFFFFFF);
        drawCenteredText(m, this.textRenderer, new LiteralText("Seeds checked: " + tested.get()), this.width / 2, this.height / 2, 0xA0A0A0);
        super.render(m, mouseX, mouseY, delta);
    }

    @Override
    public void onClose() {
        cancel.set(true);
        this.client.openScreen(parent);
    }
}
