package wild.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;

public final class TargetHud {
    public static final int W = 140, H = 46;
    private static LivingEntity last;
    private static long seen, frame;
    private static float shown = 1;

    public static void render(DrawContext c) {
        MinecraftClient mc = MinecraftClient.getInstance();
        long now = System.currentTimeMillis();
        if (mc.targetedEntity instanceof LivingEntity l) { last = l; seen = now; }
        if (last == null || now - seen > 2500 || last.isRemoved()) return;
        draw(c, last);
    }

    public static void draw(DrawContext c, LivingEntity e) {
        MinecraftClient mc = MinecraftClient.getInstance();
        float hp = Math.clamp(e.getHealth() / e.getMaxHealth(), 0f, 1f);
        long now = System.currentTimeMillis();
        shown += (hp - shown) * Math.min(1f, (now - frame) / 200f); // płynny pasek
        frame = now;
        c.getMatrices().push();
        c.getMatrices().translate(Config.get("targetX") * c.getScaledWindowWidth(), Config.get("targetY") * c.getScaledWindowHeight(), 0);
        c.getMatrices().scale(Config.get("targetScale"), Config.get("targetScale"), 1);
        Gfx.glass(c, 0, 0, W, H, 10);
        int x = 8;
        if (Config.is("targetHead") && e instanceof AbstractClientPlayerEntity p) {
            PlayerSkinDrawer.draw(c, p.getSkinTextures(), 7, 7, 32);
            x = 46;
        }
        Gfx.text(c, e.getName().getString(), x, 7, -1);
        Gfx.text(c, String.format("%.1f HP", e.getHealth()), x, 19, 0xFFB0B0C4);
        if (Config.is("targetArmor")) {
            int ix = W - 70;
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                c.getMatrices().push();
                c.getMatrices().translate(ix, 17, 0);
                c.getMatrices().scale(0.75f, 0.75f, 1);
                c.drawItem(e.getEquippedStack(slot), 0, 0);
                c.getMatrices().pop();
                ix += 15;
            }
        }
        int bar = W - x - 8;
        Gfx.round(c, x, 34, bar, 5, 2.5f, 0x40FFFFFF);
        c.fill(x, 34, x + (int) (bar * shown), 39, 0xFFE8E8F0);
        c.fill(x, 34, x + (int) (bar * hp), 39, Config.accent());
        c.getMatrices().pop();
    }
}
