package wild.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import java.util.*;

public final class Hud {
    private static final ArrayDeque<Long> CLICKS = new ArrayDeque<>();
    private static final List<Map.Entry<String, Long>> NOTES = new ArrayList<>();
    private static boolean wasDown;

    public static void notify(String s) { NOTES.add(Map.entry(s, System.currentTimeMillis())); }

    public static void render(DrawContext c) {
        MinecraftClient mc = MinecraftClient.getInstance();
        var p = mc.player;
        if (p == null || mc.options.hudHidden) return;
        long now = System.currentTimeMillis();
        boolean down = mc.options.attackKey.isPressed();
        if (down && !wasDown) CLICKS.add(now);
        wasDown = down;
        while (!CLICKS.isEmpty() && now - CLICKS.peek() > 1000) CLICKS.poll();
        int w = c.getScaledWindowWidth(), h = c.getScaledWindowHeight();

        var entry = mc.getNetworkHandler() == null ? null : mc.getNetworkHandler().getPlayerListEntry(p.getUuid());
        int y = 6;
        if (Config.is("watermark")) y = chip(c, y, "Wild Visuals", Config.accent());
        if (Config.is("fps")) y = chip(c, y, mc.getCurrentFps() + " FPS", -1);
        if (Config.is("ping")) y = chip(c, y, (entry == null ? 0 : entry.getLatency()) + " ms", -1);
        if (Config.is("xyz")) y = chip(c, y, String.format("XYZ %.0f %.0f %.0f", p.getX(), p.getY(), p.getZ()), -1);
        if (Config.is("cps")) y = chip(c, y, CLICKS.size() + " CPS", -1);
        if (Config.is("dir")) y = chip(c, y, "Kierunek: " + p.getHorizontalFacing().asString(), -1);
        if (Config.is("clock")) y = chip(c, y, java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")), -1);
        if (Config.is("kills")) y = chip(c, y, "Zabójstwa: " + KillEffects.kills, -1);
        if (Config.is("keys")) {
            var o = mc.options;
            key(c, o.forwardKey, "W", 29, y, 20);
            key(c, o.leftKey, "A", 6, y + 23, 20);
            key(c, o.backKey, "S", 29, y + 23, 20);
            key(c, o.rightKey, "D", 52, y + 23, 20);
            key(c, o.jumpKey, "—", 6, y + 46, 66);
        }
        if (Config.is("armor")) {
            int x = w / 2 + 96;
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack s = p.getEquippedStack(slot);
                if (s.isEmpty()) continue;
                Gfx.glass(c, x, h - 22, 19, 19, 6);
                c.drawItem(s, x + 1, h - 21);
                c.drawStackOverlay(mc.textRenderer, s, x + 1, h - 21);
                x += 22;
            }
        }
        if (Config.is("potions")) {
            int py = 6;
            for (var e : p.getStatusEffects()) {
                int sec = e.getDuration() / 20;
                String s = e.getEffectType().value().getName().getString() + " " + (e.getAmplifier() + 1)
                        + "  " + (e.isInfinite() ? "∞" : String.format("%d:%02d", sec / 60, sec % 60));
                int tw = Gfx.width(s) + 14;
                Gfx.glass(c, w / 2f - tw / 2f, py, tw, 15, 7);
                Gfx.center(c, s, w / 2f, py + 4, -1);
                py += 18;
            }
        }
        if (Config.is("inventory")) {
            Gfx.glass(c, w - 170, h - 66, 164, 60, 8);
            for (int i = 0; i < 27; i++) {
                ItemStack s = p.getInventory().getStack(i + 9);
                int x = w - 168 + (i % 9) * 18, iy = h - 63 + (i / 9) * 18;
                c.drawItem(s, x, iy);
                c.drawStackOverlay(mc.textRenderer, s, x, iy);
            }
        }
        NOTES.removeIf(n -> now - n.getValue() > 2500);
        if (Config.is("notify")) {
            int ny = h - 90;
            for (var n : NOTES) {
                float t = (now - n.getValue()) / 2500f, slide = Math.min(1f, Math.min(t * 8, (1 - t) * 8));
                int tw = Gfx.width(n.getKey()) + 18;
                float x = w - (tw + 6) * slide;
                Gfx.glass(c, x, ny, tw, 18, 8);
                Gfx.text(c, n.getKey(), x + 9, ny + 5, -1);
                ny -= 22;
            }
        }
        if (Config.is("target") && !(mc.currentScreen instanceof TargetEditor)) TargetHud.render(c);
    }

    public static void crosshair(DrawContext c) {
        float x = c.getScaledWindowWidth() / 2f, y = c.getScaledWindowHeight() / 2f;
        int color = Config.accent();
        switch (Config.i("crosshair")) {
            case 1 -> Gfx.round(c, x - 1.5f, y - 1.5f, 3, 3, 1.5f, color);
            case 2 -> {
                Gfx.round(c, x - 6, y - 0.5f, 4, 1, 0, color);
                Gfx.round(c, x + 2, y - 0.5f, 4, 1, 0, color);
                Gfx.round(c, x - 0.5f, y - 6, 1, 4, 0, color);
                Gfx.round(c, x - 0.5f, y + 2, 1, 4, 0, color);
            }
            default -> {
                for (int i = 0; i < 32; i++) {
                    double a = i * Math.PI / 16;
                    Gfx.round(c, x + (float) Math.cos(a) * 5 - 0.5f, y + (float) Math.sin(a) * 5 - 0.5f, 1, 1, 0.5f, color);
                }
            }
        }
    }

    private static int chip(DrawContext c, int y, String s, int color) {
        Gfx.glass(c, 6, y, Gfx.width(s) + 14, 15, 7);
        Gfx.text(c, s, 13, y + 4, color);
        return y + 18;
    }

    private static void key(DrawContext c, KeyBinding k, String s, int x, int y, int w) {
        Gfx.glass(c, x, y, w, 20, 6);
        if (k.isPressed()) Gfx.round(c, x, y, w, 20, 6, Config.accent() & 0xD0FFFFFF);
        Gfx.center(c, s, x + w / 2f, y + 6, -1);
    }
}
