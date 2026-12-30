package pvp;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class CinemaMenu extends Screen {
    private static final String[] ITEMS = {"Singleplayer", "Multiplayer", "Options", "Cinema Settings", "Quit"};
    private static final Identifier TITLE = Identifier.of("cinemaclient", "textures/load/title.png");
    private final float[] hover = new float[ITEMS.length];
    private int selected = -1;

    public CinemaMenu() { super(Text.literal("Cinema Client")); }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        long now = System.currentTimeMillis();
        ctx.fillGradient(0, 0, width, height, 0xFF050507, 0xFF1D1407);
        for (int i = 0; i < 70; i++) {
            int x = (i * 97 + 31) % Math.max(1, width);
            int y = height - (int) ((now / (20 + i % 7 * 6) + i * 53L) % Math.max(1, height));
            ctx.fill(x, y, x + 1 + i % 2, y + 1 + i % 2, 0x88FFC850);
        }
        int shift = (int) (now / 40 % 24);
        ctx.fill(0, 0, width, 14, 0xFF000000);
        ctx.fill(0, height - 14, width, height, 0xFF000000);
        for (int x = -24; x < width + 24; x += 24) {
            ctx.fill(x + shift, 3, x + shift + 12, 11, 0xFFD8B25A);
            ctx.fill(x - shift, height - 11, x - shift + 12, height - 3, 0xFFD8B25A);
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int top = height / 2 - 55;
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, TITLE, width / 2 - 100, top - 45, 0, 0, 200, 40, 400, 80, 400, 80);
        selected = -1;
        for (int i = 0; i < ITEMS.length; i++) {
            int x = width / 2 - 90, y = top + i * 24;
            boolean over = mouseX >= x && mouseX < x + 180 && mouseY >= y && mouseY < y + 20;
            if (over) selected = i;
            hover[i] += ((over ? 1f : 0f) - hover[i]) * Math.min(1f, delta * 0.4f);
            int grow = (int) (hover[i] * 10);
            ctx.fill(x - grow, y, x + 180 + grow, y + 20, over ? 0xCC3A2A08 : 0x99000000);
            ctx.fill(x - grow, y, x - grow + 3, y + 20, 0xFFFFC440);
            ctx.fill(x + 177 + grow, y, x + 180 + grow, y + 20, 0xFFFFC440);
            ctx.drawCenteredTextWithShadow(textRenderer, ITEMS[i], width / 2, y + 6, over ? 0xFFFFD766 : 0xFFFFFFFF);
        }
        ctx.drawTextWithShadow(textRenderer, "Powered by _9090_", width - textRenderer.getWidth("Powered by _9090_") - 5,
            height - 26, 0xFFD8B25A);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (selected < 0) return false;
        client.getSoundManager().play(PositionedSoundInstance.ui(SoundEvents.UI_BUTTON_CLICK.value(), 1.0f));
        switch (selected) {
            case 0 -> client.setScreen(new SelectWorldScreen(this));
            case 1 -> client.setScreen(new MultiplayerScreen(this));
            case 2 -> client.setScreen(new OptionsScreen(this, client.options));
            case 3 -> client.setScreen(new SettingsScreen());
            default -> client.scheduleStop();
        }
        return true;
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
