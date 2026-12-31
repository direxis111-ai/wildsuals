package wild.visuals;

import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;

public final class Draw {
    public static void box(MatrixStack ms, VertexConsumer v, float x, float y, float z, float w, float h, float d, int c) {
        float a = x - w / 2, b = x + w / 2, l = y - h / 2, t = y + h / 2, f = z - d / 2, g = z + d / 2;
        face(ms, v, shade(c, 1f), a,t,f, a,t,g, b,t,g, b,t,f);
        face(ms, v, shade(c, .5f), a,l,f, b,l,f, b,l,g, a,l,g);
        face(ms, v, shade(c, .82f), a,l,g, b,l,g, b,t,g, a,t,g);
        face(ms, v, shade(c, .82f), b,l,f, a,l,f, a,t,f, b,t,f);
        face(ms, v, shade(c, .66f), a,l,f, a,l,g, a,t,g, a,t,f);
        face(ms, v, shade(c, .66f), b,l,g, b,l,f, b,t,f, b,t,g);
    }

    public static void face(MatrixStack ms, VertexConsumer v, int c, float... p) {
        Matrix4f m = ms.peek().getPositionMatrix();
        for (int i = 0; i < 12; i += 3) v.vertex(m, p[i], p[i + 1], p[i + 2]).color(c);
    }

    public static int shade(int c, float s) {
        int r = Math.min(255, (int) ((c >> 16 & 255) * s)), g = Math.min(255, (int) ((c >> 8 & 255) * s)), b = Math.min(255, (int) ((c & 255) * s));
        return c & 0xFF000000 | r << 16 | g << 8 | b;
    }

    public static int mix(int a, int b, float t) {
        int out = 0;
        for (int s = 0; s < 32; s += 8) out |= (int) ((a >>> s & 255) * (1 - t) + (b >>> s & 255) * t) << s;
        return out;
    }

    // świecący poziomy pierścień (obie strony)
    public static void ring(MatrixStack ms, VertexConsumer v, float y, float radius, float width, int color) {
        int fade = color & 0x00FFFFFF;
        Matrix4f m = ms.peek().getPositionMatrix();
        for (int i = 0; i < 40; i++) {
            float a = (float) (i * Math.PI / 20), b = (float) ((i + 1) * Math.PI / 20);
            float ax = (float) Math.cos(a), az = (float) Math.sin(a), bx = (float) Math.cos(b), bz = (float) Math.sin(b);
            float in = radius - width;
            v.vertex(m, ax * radius, y, az * radius).color(color); v.vertex(m, bx * radius, y, bz * radius).color(color);
            v.vertex(m, bx * in, y, bz * in).color(fade); v.vertex(m, ax * in, y, az * in).color(fade);
            v.vertex(m, ax * in, y, az * in).color(fade); v.vertex(m, bx * in, y, bz * in).color(fade);
            v.vertex(m, bx * radius, y, bz * radius).color(color); v.vertex(m, ax * radius, y, az * radius).color(color);
        }
    }

    // słup światła zanikający ku górze
    public static void beam(MatrixStack ms, VertexConsumer v, float radius, float height, int color) {
        int fade = color & 0x00FFFFFF;
        Matrix4f m = ms.peek().getPositionMatrix();
        for (int i = 0; i < 16; i++) {
            float a = (float) (i * Math.PI / 8), b = (float) ((i + 1) * Math.PI / 8);
            float ax = (float) Math.cos(a) * radius, az = (float) Math.sin(a) * radius, bx = (float) Math.cos(b) * radius, bz = (float) Math.sin(b) * radius;
            v.vertex(m, ax, 0, az).color(color); v.vertex(m, bx, 0, bz).color(color);
            v.vertex(m, bx, height, bz).color(fade); v.vertex(m, ax, height, az).color(fade);
            v.vertex(m, ax, height, az).color(fade); v.vertex(m, bx, height, bz).color(fade);
            v.vertex(m, bx, 0, bz).color(color); v.vertex(m, ax, 0, az).color(color);
        }
    }
}
