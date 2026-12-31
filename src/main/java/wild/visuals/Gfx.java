package wild.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class Gfx {
    private static final Style FONT = Style.EMPTY.withFont(Identifier.of("wildvisuals", "ui"));

    // gładko zaokrąglony prostokąt rysowany w fizycznych pikselach
    public static void round(DrawContext c, float x, float y, float w, float h, float r, int color) {
        float s = (float) MinecraftClient.getInstance().getWindow().getScaleFactor();
        int X = Math.round(x * s), Y = Math.round(y * s), W = Math.round(w * s), H = Math.round(h * s);
        int R = Math.max(0, Math.min(Math.round(r * s), Math.min(W, H) / 2));
        c.getMatrices().push();
        c.getMatrices().scale(1 / s, 1 / s, 1);
        c.fill(X, Y + R, X + W, Y + H - R, color);
        for (int i = 0; i < R; i++) {
            double dy = R - i - 0.5, dx = R - Math.sqrt(R * R - dy * dy);
            int in = (int) Math.ceil(dx);
            int soft = (color & 0xFFFFFF) | ((int) ((color >>> 24) * (in - dx)) << 24);
            for (int row : new int[]{Y + i, Y + H - 1 - i}) {
                c.fill(X + in, row, X + W - in, row + 1, color);
                if (in > 0) {
                    c.fill(X + in - 1, row, X + in, row + 1, soft);
                    c.fill(X + W - in, row, X + W - in + 1, row + 1, soft);
                }
            }
        }
        c.getMatrices().pop();
    }

    // panel "liquid glass": cień, ramka, przyciemnione szkło i połysk u góry
    public static void glass(DrawContext c, float x, float y, float w, float h, float r) {
        round(c, x - 2, y, w + 4, h + 3, r + 2, 0x30000000);
        round(c, x - 0.5f, y - 0.5f, w + 1, h + 1, r + 0.5f, 0x55FFFFFF);
        round(c, x, y, w, h, r, 0xC0141626);
        c.fillGradient((int) (x + r), (int) y + 1, (int) (x + w - r), (int) (y + Math.min(h / 2, 24)), 0x28FFFFFF, 0x00FFFFFF);
    }

    public static Text styled(String s) { return Text.literal(s).setStyle(FONT); }
    public static int width(String s) { return MinecraftClient.getInstance().textRenderer.getWidth(styled(s)); }
    public static void text(DrawContext c, String s, float x, float y, int color) {
        c.drawText(MinecraftClient.getInstance().textRenderer, styled(s), (int) x, (int) y, color, false);
    }
    public static void center(DrawContext c, String s, float x, float y, int color) { text(c, s, x - width(s) / 2f, y, color); }
    public static boolean in(double mx, double my, float x, float y, float w, float h) {
        return mx >= x && my >= y && mx < x + w && my < y + h;
    }
}
