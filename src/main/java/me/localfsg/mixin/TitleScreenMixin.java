package me.localfsg.mixin;

import me.localfsg.Config;
import me.localfsg.SeedSearchScreen;
import me.localfsg.SeedTypeScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {
    protected TitleScreenMixin(Text title) { super(title); }

    @Inject(method = "init", at = @At("RETURN"))
    private void localfsg$addButtons(CallbackInfo ci) {
        int y = this.height / 4 + 48 + 72 + 12 + 24;
        this.addButton(new ButtonWidget(this.width / 2 - 100, y, 200, 20,
                new LiteralText("Change Seed"),
                b -> this.client.openScreen(new SeedSearchScreen(this))));
        this.addButton(new ButtonWidget(this.width / 2 - 100, y + 24, 200, 20,
                new LiteralText("Seed Type: " + Config.type.label),
                b -> this.client.openScreen(new SeedTypeScreen(this))));
    }
}
