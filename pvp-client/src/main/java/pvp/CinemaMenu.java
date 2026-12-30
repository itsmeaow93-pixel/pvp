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
        Backdrop.draw(ctx, width, height);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int left = Math.max(16, width / 14), top = height - 34 - ITEMS.length * 20;
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, TITLE, left - 24, top - 42, 0, 0, 180, 36, 400, 80, 400, 80);
        selected = -1;
        for (int i = 0; i < ITEMS.length; i++) {
            int y = top + i * 20;
            boolean over = mouseX >= left && mouseX < left + 140 && mouseY >= y && mouseY < y + 20;
            if (over) selected = i;
            hover[i] += ((over ? 1f : 0f) - hover[i]) * Math.min(1f, delta * 0.35f);
            int x = left + (int) (hover[i] * 8);
            ctx.drawTextWithShadow(textRenderer, ITEMS[i], x, y + 6, over ? 0xFFFFFFFF : 0xFF9A9A9A);
            ctx.fill(x, y + 17, x + (int) (hover[i] * textRenderer.getWidth(ITEMS[i])), y + 18, 0xFFFFFFFF);
        }
        ctx.drawTextWithShadow(textRenderer, "Powered by _9090_", width - textRenderer.getWidth("Powered by _9090_") - 8,
            height - 16, 0xFF777777);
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
