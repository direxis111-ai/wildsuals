package wild.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class TargetEditor extends Screen {
    private double grabX, grabY;
    private boolean dragging;

    public TargetEditor() { super(Text.literal("Target HUD")); }

    @Override
    public void renderBackground(DrawContext c, int mx, int my, float delta) { c.fill(0, 0, width, height, 0x60000000); }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta);
        TargetHud.draw(c, client.player);
        Gfx.center(c, "Przeciągnij HUD, kółkiem zmień rozmiar, ESC zapisuje", width / 2f, 16, -1);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        grabX = mx - Config.get("targetX") * width;
        grabY = my - Config.get("targetY") * height;
        float k = Config.get("targetScale");
        dragging = grabX >= 0 && grabY >= 0 && grabX < TargetHud.W * k && grabY < TargetHud.H * k;
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging) {
            Config.set("targetX", (float) Math.clamp((mx - grabX) / width, 0, 0.95));
            Config.set("targetY", (float) Math.clamp((my - grabY) / height, 0, 0.95));
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        Config.set("targetScale", Math.clamp(Config.get("targetScale") + (float) vertical * 0.1f, 0.6f, 2f));
        return true;
    }

    @Override
    public void removed() { Config.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
