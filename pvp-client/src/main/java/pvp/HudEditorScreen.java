package pvp;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class HudEditorScreen extends Screen {
    private int dragging = -1, hovered = -1, offX, offY;

    public HudEditorScreen() { super(Text.literal("HUD Editor")); }

    @Override
    protected void init() {
        addDrawableChild(ButtonWidget.builder(Text.literal("Reset"), b -> {
            for (double[] p : Config.pos) { p[0] = -1; p[1] = -1; }
            Config.save();
        }).dimensions(width / 2 - 40, height / 2 - 10, 80, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x66000000);
        super.render(ctx, mouseX, mouseY, delta);
        if (dragging >= 0) {
            Config.pos[dragging][0] = (double) Math.max(0, Math.min(width - Hud.w(dragging), mouseX - offX)) / width;
            Config.pos[dragging][1] = (double) Math.max(0, Math.min(height - Hud.h(dragging), mouseY - offY)) / height;
        }
        hovered = -1;
        for (int i = 0; i < Hud.NAMES.length; i++) {
            int x = Hud.x(i, width), y = Hud.y(i, height);
            boolean over = mouseX >= x && mouseX < x + Hud.w(i) && mouseY >= y && mouseY < y + Hud.h(i);
            if (over) { hovered = i; offX = dragging < 0 ? mouseX - x : offX; offY = dragging < 0 ? mouseY - y : offY; }
            ctx.fill(x, y, x + Hud.w(i), y + Hud.h(i), over || dragging == i ? 0x99FFC440 : 0x55FFFFFF);
            ctx.drawTextWithShadow(textRenderer, Hud.NAMES[i], x + 2, y + 1, 0xFFFFFFFF);
        }
        ctx.drawCenteredTextWithShadow(textRenderer, "Drag to move  -  ESC to save", width / 2, height / 2 - 26, 0xFFFFD766);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (hovered >= 0) { dragging = hovered; return true; }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragging = -1;
        return super.mouseReleased(click);
    }

    @Override
    public void removed() { Config.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
