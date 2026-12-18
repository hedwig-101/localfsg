package me.localfsg;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;
import net.minecraft.text.TranslatableText;

import java.util.ArrayList;
import java.util.List;

/** Seed type picker + Nether requirement toggle. Hover a button to see what it does. */
public class SeedTypeScreen extends Screen {
    private final Screen parent;
    private final List<ButtonWidget> typeButtons = new ArrayList<>();
    private ButtonWidget netherButton;

    public SeedTypeScreen(Screen parent) {
        super(new LiteralText("Seed Type"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        typeButtons.clear();
        int y = this.height / 6 - 8;
        for (SeedType t : SeedType.values()) {
            String label = (t == Config.type ? "\u00a7a" : "") + t.label;
            typeButtons.add(this.addButton(new ButtonWidget(this.width / 2 - 100, y, 200, 20,
                    new LiteralText(label), btn -> {
                        Config.type = t;
                        Config.save();
                        SeedBank.cancelOthers(t, Config.nether);
                        SeedBank.prefetch(t, Config.nether, 0);
                        this.client.openScreen(parent);
                    })));
            y += 22;
        }
        netherButton = this.addButton(new ButtonWidget(this.width / 2 - 100, y + 8, 200, 20,
                new LiteralText("Nether: " + Config.nether.label), b -> {
                    Config.nether = Config.nether.next();
                    Config.save();
                    b.setMessage(new LiteralText("Nether: " + Config.nether.label));
                    SeedBank.cancelOthers(Config.type, Config.nether);
                    SeedBank.prefetch(Config.type, Config.nether, 0);
                }));
        this.addButton(new ButtonWidget(this.width / 2 - 100, y + 36, 200, 20,
                new TranslatableText("gui.done"), b -> this.client.openScreen(parent)));
    }

    @Override
    public void render(MatrixStack m, int mx, int my, float delta) {
        this.renderBackground(m);
        drawCenteredText(m, this.textRenderer, this.title, this.width / 2, this.height / 6 - 24, 0xFFFFFF);
        super.render(m, mx, my, delta);
        SeedType[] types = SeedType.values();
        for (int i = 0; i < typeButtons.size(); i++) {
            if (typeButtons.get(i).isMouseOver(mx, my)) {
                drawCenteredText(m, this.textRenderer, new LiteralText(types[i].desc), this.width / 2, this.height - 24, 0xA0A0A0);
            }
        }
        if (netherButton != null && netherButton.isMouseOver(mx, my)) {
            drawCenteredText(m, this.textRenderer, new LiteralText(Config.nether.desc), this.width / 2, this.height - 24, 0xA0A0A0);
        }
    }

    @Override
    public void onClose() { this.client.openScreen(parent); }
}
