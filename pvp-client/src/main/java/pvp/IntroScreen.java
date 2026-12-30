package pvp;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import java.io.InputStream;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.TimeUnit;

public class IntroScreen extends Screen {
    private static final int FRAMES = 768, FPS = 30, W = 360, H = 368;
    private static final Identifier TEX = Identifier.of("cinemaclient", "intro_frame");
    private final Screen parent;
    private final ArrayBlockingQueue<NativeImage> queue = new ArrayBlockingQueue<>(90);
    private Thread loader;
    private NativeImageBackedTexture texture;
    private SoundInstance sound;
    private long start = 0;
    private int shown = -1;
    private volatile boolean closed = false;

    public IntroScreen(Screen parent) {
        super(Text.literal("Cinema Client"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        if (loader != null) return;
        javax.imageio.ImageIO.setUseCache(false);
        loader = new Thread(() -> {
            for (int i = 1; i <= FRAMES && !closed; i++) {
                String path = String.format(java.util.Locale.ROOT, "/assets/cinemaclient/textures/intro/frame_%04d.jpg", i);
                try (InputStream in = IntroScreen.class.getResourceAsStream(path)) {
                    java.awt.image.BufferedImage jpg = javax.imageio.ImageIO.read(in);
                    java.awt.image.Raster raster = jpg.getRaster();
                    NativeImage image = new NativeImage(W, H, false);
                    for (int y = 0; y < H; y++)
                        for (int x = 0; x < W; x++) {
                            int g = raster.getSample(x, y, 0);
                            image.setColorArgb(x, y, 0xFF000000 | g << 16 | g << 8 | g);
                        }
                    boolean added = false;
                    while (!closed && !added) added = queue.offer(image, 100, TimeUnit.MILLISECONDS);
                    if (!added) image.close();
                } catch (Exception e) {
                    e.printStackTrace();
                    return;
                }
            }
        }, "cinema-intro-loader");
        loader.setDaemon(true);
        loader.start();
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0xFF000000);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        if (start == 0) {
            if (queue.size() < 60 && loader.isAlive()) return;
            start = System.currentTimeMillis();
            sound = PositionedSoundInstance.ui(SoundEvent.of(Identifier.of("cinemaclient", "intro")), 1.0f);
            client.getSoundManager().play(sound);
        }
        long time = System.currentTimeMillis() - start;
        int frame = (int) (time * FPS / 1000);
        if (frame >= FRAMES) { close(); return; }

        while (shown < frame) {
            NativeImage image = queue.poll();
            if (image == null) break;
            shown++;
            if (texture == null) {
                texture = new NativeImageBackedTexture(() -> "cinema intro", image);
                client.getTextureManager().registerTexture(TEX, texture);
                texture.upload();
            } else if (shown >= frame || queue.isEmpty()) {
                texture.setImage(image);
                texture.upload();
            } else {
                image.close();
            }
        }
        if (texture == null) return;

        // پس‌زمینه: همان تصویر، بزرگ و تاریک
        int bh = width * H / W;
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, TEX, 0, (height - bh) / 2, 0, 0, width, bh, W, H, W, H);
        ctx.fill(0, 0, width, height, 0xCC000000);

        int w = height * W / H;
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, TEX, (width - w) / 2, 0, 0, 0, w, height, W, H, W, H);

        long left = FRAMES * 1000L / FPS - time;
        float dark = Math.max(1f - time / 1000f, 1f - left / 1200f);
        dark = Math.max(0f, Math.min(1f, dark));
        ctx.fill(0, 0, width, height, (int) (dark * 255) << 24);
    }

    @Override
    public void tick() { client.getMusicTracker().stop(); }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) { close(); return true; }

    @Override
    public boolean keyPressed(KeyInput input) { close(); return true; }

    @Override
    public void close() { client.setScreen(parent); }

    @Override
    public void removed() {
        closed = true;
        if (sound != null) client.getSoundManager().stop(sound);
        NativeImage image;
        while ((image = queue.poll()) != null) image.close();
        if (texture != null) client.getTextureManager().destroyTexture(TEX);
    }
}
