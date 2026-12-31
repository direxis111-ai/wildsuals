package wild.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;

// kontrolki jak w CS: LPM cięcie, PPM pchnięcie, F oglądanie
public final class Knife {
    private static long draw, slash, stab, inspect;
    private static boolean held, wasUse, wasAttack;
    private static int side = 1;

    public static boolean active() {
        var p = MinecraftClient.getInstance().player;
        return p != null && Config.i("knife") > 0 && p.getMainHandStack().isEmpty() && !p.isInvisible();
    }

    public static void startTick(MinecraftClient mc) {
        boolean now = active() && mc.currentScreen == null;
        if (now && !held) { draw = System.currentTimeMillis(); inspect = 0; Snd.play("knife_draw"); }
        held = now;
        if (!now) return;
        while (mc.options.swapHandsKey.wasPressed()) { inspect = System.currentTimeMillis(); Snd.play("knife_spin"); }
        boolean attack = mc.options.attackKey.isPressed(), use = mc.options.useKey.isPressed();
        long t = System.currentTimeMillis();
        if (attack && !wasAttack && t - slash > 280) { slash = t; side = -side; inspect = 0; Snd.play("knife_slash"); }
        if (use && !wasUse && t - stab > 700) { stab = t; inspect = 0; Snd.play("knife_stab"); }
        wasAttack = attack;
        wasUse = use;
    }

    private static float progress(long start, float length) { return Math.clamp((System.currentTimeMillis() - start) / length, 0f, 1f); }
    private static float smooth(float t) { return t * t * (3 - 2 * t); }
    private static void rot(MatrixStack ms, RotationAxis axis, float deg) { ms.multiply(axis.rotationDegrees(deg)); }

    public static void render(MatrixStack ms, VertexConsumerProvider consumers, float equip) {
        VertexConsumer v = consumers.getBuffer(RenderLayer.getDebugQuads());
        int type = Config.i("knife");
        boolean butterfly = type == 4;
        float d = progress(draw, butterfly ? 800 : 500), s = progress(slash, 320), st = progress(stab, 700), in = progress(inspect, 3200);
        float cut = (float) Math.sin(s * Math.PI);
        // pchnięcie: zamach do tyłu, potem szybko do przodu
        float back = st < 0.3f ? smooth(st / 0.3f) : st < 0.45f ? 1 - smooth((st - 0.3f) / 0.15f) : 0;
        float thrust = st < 0.3f ? 0 : st < 0.45f ? smooth((st - 0.3f) / 0.15f) : 1 - smooth((st - 0.45f) / 0.55f);
        float show = in < 1 ? (float) Math.min(1, Math.min(in, 1 - in) * 5) : 0;

        ms.push();
        ms.translate(0.44f + Config.get("vmX") - cut * 0.4f * side - thrust * 0.3f + back * 0.12f - show * 0.2f,
                -0.36f + Config.get("vmY") - equip * 0.6f - (1 - smooth(d)) * 0.5f + cut * 0.12f + back * 0.2f + show * 0.1f,
                -0.72f - Config.get("vmZ") + back * 0.18f - thrust * 0.45f - cut * 0.12f);
        rot(ms, RotationAxis.POSITIVE_Y, 14 + Config.get("vmRot") + cut * 55 * side + show * 55);
        rot(ms, RotationAxis.POSITIVE_Z, 22 + cut * 75 * side - show * 30);
        rot(ms, RotationAxis.POSITIVE_X, (butterfly ? -55 : -28) - cut * 30 - thrust * 55 + back * 40);
        if (Config.is("arm")) {
            Draw.box(ms, v, 0.02f, -0.02f, 0.015f, 0.11f, 0.13f, 0.12f, 0xFFD29C7A);
            ms.push();
            ms.translate(0.07f, -0.14f, 0.15f);
            rot(ms, RotationAxis.POSITIVE_X, -45);
            Draw.box(ms, v, 0, -0.1f, 0, 0.14f, 0.36f, 0.14f, 0xFF2B3A55);
            ms.pop();
        }
        if (butterfly) butterfly(ms, v, d, in);
        else karambit(ms, v, type, d, in);
        ms.pop();
    }

    // bryła z przekrojów {y, grzbiet, ostrze}; faza zwęża się do zera przy ostrzu
    private static void blade(MatrixStack ms, VertexConsumer v, float[][] s, float thick, int[] colors, boolean crystal) {
        for (int i = 0; i + 1 < s.length; i++) {
            float[] a = s[i], b = s[i + 1];
            float am = a[1] + (a[2] - a[1]) * 0.6f, bm = b[1] + (b[2] - b[1]) * 0.6f;
            float f = (float) i / (s.length - 2) * (colors.length - 1);
            int k = Math.min((int) f, colors.length - 2);
            float wave = (float) Math.sin(System.currentTimeMillis() / 350.0 + i);
            int c = Draw.shade(Draw.mix(colors[k], colors[k + 1], f - k), crystal ? (i % 2 == 0 ? 1.3f : 0.75f) : 1f + wave * 0.1f);
            int edge = Draw.mix(c, 0xFFFFFFFF, 0.7f);
            for (int side = -1; side <= 1; side += 2) {
                float x = thick * side;
                Draw.face(ms, v, Draw.shade(c, side < 0 ? 1f : 0.8f), x,a[0],a[1], x,b[0],b[1], x,b[0],bm, x,a[0],am);
                Draw.face(ms, v, edge, x,a[0],am, x,b[0],bm, 0,b[0],b[2], 0,a[0],a[2]);
            }
            Draw.face(ms, v, Draw.shade(c, 0.5f), -thick,a[0],a[1], thick,a[0],a[1], thick,b[0],b[1], -thick,b[0],b[1]);
        }
    }

    private static void karambit(MatrixStack ms, VertexConsumer v, int type, float d, float in) {
        float spin = (1 - smooth(d)) * 720;
        if (in > 0.15f && in < 0.45f) spin += smooth((in - 0.15f) / 0.3f) * 1080; // kręcenie na palcu
        if (in > 0.75f && in < 0.92f) spin -= smooth((in - 0.75f) / 0.17f) * 360;
        ms.translate(0, 0.1f, 0);
        rot(ms, RotationAxis.POSITIVE_X, spin); // obrót wokół pierścienia
        ms.translate(0, -0.1f, 0);
        for (int i = 0; i < 16; i++) {
            ms.push();
            ms.translate(0, 0.105f, 0);
            rot(ms, RotationAxis.POSITIVE_X, i * 22.5f);
            Draw.box(ms, v, 0, 0.042f, 0, 0.026f, 0.014f, 0.02f, 0xFFB8C0D0);
            ms.pop();
        }
        float[][] grip = {{0.07f, 0.034f, -0.03f}, {0.02f, 0.042f, -0.026f}, {-0.04f, 0.032f, -0.036f}, {-0.1f, 0.03f, -0.038f}};
        blade(ms, v, grip, 0.019f, new int[]{0xFF2A2D38, 0xFF15171E}, false);
        for (float y : new float[]{0.035f, -0.065f}) Draw.box(ms, v, 0, y, 0, 0.046f, 0.016f, 0.016f, 0xFFD0D6E4);
        float[][] shape = {{-0.1f, 0.045f, -0.045f}, {-0.15f, 0.05f, -0.052f}, {-0.2f, 0.04f, -0.058f}, {-0.245f, 0.02f, -0.07f},
                {-0.285f, -0.012f, -0.09f}, {-0.315f, -0.05f, -0.118f}, {-0.338f, -0.092f, -0.145f}, {-0.355f, -0.14f, -0.175f}, {-0.365f, -0.21f, -0.212f}};
        int[] colors = switch (type) {
            case 2 -> new int[]{0xFF6A0815, 0xFFE0263C, 0xFFFF6A5C};
            case 3 -> new int[]{0xFFBFF6FF, 0xFF8FB8FF, 0xFFE9C8FF, 0xFF9FFFF0};
            default -> new int[]{0xFF0A2A8C, 0xFF1E8CFF, 0xFF6FE0FF};
        };
        blade(ms, v, shape, 0.011f, colors, type == 3);
    }

    private static void butterfly(MatrixStack ms, VertexConsumer v, float d, float in) {
        float flip = (1 - smooth(d)) * 360;       // otwieranie przy wyjęciu
        float other = 0, whole = 0;
        if (in > 0.1f && in < 0.4f) flip += smooth((in - 0.1f) / 0.3f) * 720;
        if (in > 0.35f && in < 0.65f) whole = smooth((in - 0.35f) / 0.3f) * 360;
        if (in > 0.6f && in < 0.9f) other = smooth((in - 0.6f) / 0.3f) * -360;
        rot(ms, RotationAxis.POSITIVE_X, whole);
        float[][] shape = {{0.09f, 0.025f, -0.03f}, {0.16f, 0.028f, -0.038f}, {0.23f, 0.026f, -0.042f}, {0.3f, 0.03f, -0.038f},
                {0.36f, 0.024f, -0.028f}, {0.41f, 0.008f, -0.012f}, {0.445f, -0.012f, -0.014f}};
        blade(ms, v, shape, 0.009f, new int[]{0xFF2BFFB4, 0xFF27C8FF, 0xFF7B5CFF, 0xFFFF5FD2, 0xFF5CFFD8}, false);
        float[] angles = {flip, other};
        for (int h = 0; h < 2; h++) {
            float z = h == 0 ? 0.019f : -0.019f;
            ms.push();
            ms.translate(0, 0.085f, z);
            rot(ms, RotationAxis.POSITIVE_X, angles[h] * (h == 0 ? 1 : -1));
            Draw.box(ms, v, 0, -0.11f, 0, 0.032f, 0.22f, 0.026f, 0xFF262A38);
            for (int i = 0; i < 4; i++)
                Draw.box(ms, v, 0, -0.045f - i * 0.045f, 0, 0.036f, 0.02f, 0.012f, Draw.mix(0xFF2BFFB4, 0xFFFF5FD2, i / 3f));
            Draw.box(ms, v, 0, 0, 0, 0.04f, 0.018f, 0.018f, 0xFFD0D6E4);
            ms.pop();
        }
    }
}
