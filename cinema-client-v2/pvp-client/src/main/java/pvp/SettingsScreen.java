package pvp;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class SettingsScreen extends Screen {
    public SettingsScreen() { super(Text.literal("Cinema Client")); }

    @Override
    protected void init() {
        toggle(0, "AutoTotem", () -> Config.autoTotem, () -> Config.autoTotem = !Config.autoTotem);
        toggle(1, "HUD", () -> Config.hud, () -> Config.hud = !Config.hud);
        toggle(2, "No Hurt Cam", () -> Config.noHurtCam, () -> Config.noHurtCam = !Config.noHurtCam);
    }

    private void toggle(int row, String name, java.util.function.BooleanSupplier get, Runnable flip) {
        addDrawableChild(ButtonWidget.builder(label(name, get.getAsBoolean()), b -> {
            flip.run();
            Config.save();
            b.setMessage(label(name, get.getAsBoolean()));
        }).dimensions(width / 2 - 100, height / 3 + row * 24, 200, 20).build());
    }

    private static Text label(String name, boolean on) { return Text.literal(name + ": " + (on ? "ON" : "OFF")); }

    @Override
    public boolean shouldPause() { return false; }
}
