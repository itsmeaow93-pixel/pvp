package pvp;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class SettingsScreen extends Screen {
    private static final String[] CAPES = {"OFF", "Gold", "Rainbow", "Fire", "Matrix", "Ice", "Yalda", "Christmas"};

    public SettingsScreen() { super(Text.literal("Cinema Client")); }

    @Override
    protected void init() {
        toggle(0, "AutoTotem", () -> Config.autoTotem, () -> Config.autoTotem = !Config.autoTotem);
        toggle(1, "HUD", () -> Config.hud, () -> Config.hud = !Config.hud);
        toggle(2, "No Hurt Cam", () -> Config.noHurtCam, () -> Config.noHurtCam = !Config.noHurtCam);
        toggle(3, "Coordinates", () -> Config.coords, () -> Config.coords = !Config.coords);
        toggle(4, "Free Look (Alt)", () -> Config.freeLook, () -> Config.freeLook = !Config.freeLook);
        toggle(5, "Ping & Target", () -> Config.target, () -> Config.target = !Config.target);
        button(6, capeLabel(), b -> {
            Config.cape = (Config.cape + 1) % CAPES.length;
            Config.save();
            b.setMessage(capeLabel());
        });
        button(7, Text.literal("Edit HUD"), b -> client.setScreen(new HudEditorScreen()));
    }

    private void button(int row, Text text, ButtonWidget.PressAction action) {
        addDrawableChild(ButtonWidget.builder(text, action)
            .dimensions(width / 2 - 100, height / 2 - 92 + row * 23, 200, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 108, 0xFFFFD700);
        if (Config.cape == 0) return;
        int frame = (int) (System.currentTimeMillis() / 33 % 60);
        Identifier cape = Identifier.of("cinemaclient", "textures/cape/" + (Config.cape - 1) + "/" + frame + ".png");
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, cape, width / 2 + 115, height / 2 - 48, 8, 8, 60, 96, 80, 128, 512, 256);
    }

    private static Text capeLabel() { return Text.literal("Cape: " + CAPES[Config.cape]); }

    private void toggle(int row, String name, java.util.function.BooleanSupplier get, Runnable flip) {
        button(row, label(name, get.getAsBoolean()), b -> {
            flip.run();
            Config.save();
            b.setMessage(label(name, get.getAsBoolean()));
        });
    }

    private static Text label(String name, boolean on) { return Text.literal(name + ": " + (on ? "ON" : "OFF")); }

    @Override
    public boolean shouldPause() { return false; }
}
