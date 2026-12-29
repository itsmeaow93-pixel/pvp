package pvp;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class IntroScreen extends Screen {
    private static final int FRAMES = 256;
    private static final int FPS = 10;
    private final Screen parent;
    private SoundInstance sound;
    private Identifier current;
    private long start = 0;

    public IntroScreen(Screen parent) {
        super(Text.literal("Cinema Client"));
        this.parent = parent;
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0xFF000000);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        if (start == 0) {
            start = System.currentTimeMillis();
            sound = PositionedSoundInstance.ui(SoundEvent.of(Identifier.of("cinemaclient", "intro")), 1.0f);
            client.getSoundManager().play(sound);
        }
        int frame = (int) ((System.currentTimeMillis() - start) * FPS / 1000);
        if (frame >= FRAMES) { close(); return; }

        Identifier next = Identifier.of("cinemaclient", String.format(java.util.Locale.ROOT, "textures/intro/frame_%04d.png", frame + 1));
        if (current != null && !current.equals(next)) client.getTextureManager().destroyTexture(current);
        current = next;

        int h = height;
        int w = h * 360 / 368;
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, current, (width - w) / 2, 0, 0, 0, w, h, 360, 368, 360, 368);
    }

    @Override
    public void tick() { client.getMusicTracker().stop(); }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) { close(); return true; }

    @Override
    public boolean keyPressed(KeyInput input) { close(); return true; }

    @Override
    public void close() {
        if (sound != null) client.getSoundManager().stop(sound);
        client.setScreen(parent);
    }
}
