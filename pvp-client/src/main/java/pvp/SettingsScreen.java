package pvp;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class SettingsScreen extends Screen {
    private static final String[] CAPES = {"OFF", "Gold", "Rainbow", "Fire", "Matrix", "Ice"};

    public SettingsScreen() { super(Text.literal("Cinema Client")); }

    @Override
    protected void init() {
        toggle(0, "AutoTotem", () -> Config.autoTotem, () -> Config.autoTotem = !Config.autoTotem);
        toggle(1, "HUD", () -> Config.hud, () -> Config.hud = !Config.hud);
        toggle(2, "No Hurt Cam", () -> Config.noHurtCam, () -> Config.noHurtCam = !Config.noHurtCam);
        toggle(3, "Coordinates", () -> Config.coords, () -> Config.coords = !Config.coords);
        addDrawableChild(ButtonWidget.builder(capeLabel(), b -> {
            Config.cape = (Config.cape + 1) % CAPES.length;
            Config.save();
            b.setMessage(capeLabel());
        }).dimensions(width / 2 - 100, height / 4 + 4 * 24, 200, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 4 - 20, 0xFFFFD700);
        if (Config.cape == 0) return;
        int frame = (int) (System.currentTimeMillis() / 100 % 16);
        Identifier cape = Identifier.of("cinemaclient", "textures/cape/" + (Config.cape - 1) + "/" + frame + ".png");
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, cape, width / 2 + 115, height / 4, 8, 8, 60, 96, 80, 128, 512, 256);
    }

    private static Text capeLabel() { return Text.literal("Cape: " + CAPES[Config.cape]); }

    private void toggle(int row, String name, java.util.function.BooleanSupplier get, Runnable flip) {
        addDrawableChild(ButtonWidget.builder(label(name, get.getAsBoolean()), b -> {
            flip.run();
            Config.save();
            b.setMessage(label(name, get.getAsBoolean()));
        }).dimensions(width / 2 - 100, height / 4 + row * 24, 200, 20).build());
    }

    private static Text label(String name, boolean on) { return Text.literal(name + ": " + (on ? "ON" : "OFF")); }

    @Override
    public boolean shouldPause() { return false; }
}
