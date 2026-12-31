package wild.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

// koło emotek w stylu Fortnite
public class EmoteScreen extends Screen {
    private int hover = -1;
    public EmoteScreen() { super(Text.literal("Emotki")); Snd.play("ui_open"); }

    @Override
    public void renderBackground(DrawContext c, int mx, int my, float delta) { c.fill(0, 0, width, height, 0x60050510); }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta);
        float cx = width / 2f, cy = height / 2f, dx = mx - cx, dy = my - cy;
        int n = Emotes.NAMES.length;
        int now = dx * dx + dy * dy < 900 ? -1 : (int) Math.floorMod(Math.round(Math.atan2(dy, dx) / (Math.PI * 2 / n)), (long) n);
        if (now != hover && now >= 0) Snd.play("ui_click");
        hover = now;
        Gfx.glass(c, cx - 112, cy - 112, 224, 224, 112);
        for (int i = 0; i < n; i++) {
            double a = i * Math.PI * 2 / n;
            float x = cx + (float) Math.cos(a) * 80, y = cy + (float) Math.sin(a) * 80, r = i == hover ? 27 : 23;
            Gfx.round(c, x - r, y - r, r * 2, r * 2, r, i == hover ? Config.accent() : 0x40FFFFFF);
            Gfx.center(c, Emotes.NAMES[i], x, y - 4, 0xFFFFFFFF);
        }
        Gfx.glass(c, cx - 40, cy - 40, 80, 80, 40);
        Gfx.center(c, hover < 0 ? "Emotki" : Emotes.NAMES[hover], cx, cy - 4, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (hover >= 0) Emotes.play(hover);
        close();
        return true;
    }
    @Override
    public boolean shouldPause() { return false; }
}
