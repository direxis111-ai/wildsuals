package wild.visuals;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import java.util.*;

// zwierzaki, jump circles, china hat, target esp, smuga, hit bubbles
public final class World {
    private record Mark(Vec3d pos, long time) {}
    private static final List<Mark> JUMPS = new ArrayList<>(), BUBBLES = new ArrayList<>();
    private static final ArrayDeque<Vec3d> TRAIL = new ArrayDeque<>();
    private static Vec3d pet, petPrev;
    private static float petYaw;
    private static boolean onGround = true;

    public static void bubble(Vec3d p) { BUBBLES.add(new Mark(p, System.currentTimeMillis())); }

    public static void tick(MinecraftClient mc) {
        if (mc.player == null) { pet = null; TRAIL.clear(); JUMPS.clear(); BUBBLES.clear(); return; }
        var p = mc.player;
        long now = System.currentTimeMillis();
        if (onGround && !p.isOnGround() && p.getVelocity().y > 0 && Config.is("jump")) JUMPS.add(new Mark(p.getPos(), now));
        onGround = p.isOnGround();
        JUMPS.removeIf(m -> now - m.time > 700);
        BUBBLES.removeIf(m -> now - m.time > 500);
        TRAIL.addFirst(p.getPos());
        while (TRAIL.size() > 20) TRAIL.removeLast();
        Vec3d goal = p.getPos().add(Vec3d.fromPolar(0, p.getYaw() + 130).multiply(1.3));
        if (pet == null || pet.squaredDistanceTo(goal) > 100) pet = goal;
        petPrev = pet;
        pet = pet.lerp(goal, 0.15);
        Vec3d look = p.getPos().subtract(pet);
        petYaw = (float) Math.toDegrees(Math.atan2(look.x, look.z));
    }

    public static void render(WorldRenderContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || ctx.consumers() == null) return;
        MatrixStack ms = ctx.matrixStack();
        Vec3d cam = ctx.camera().getPos();
        float delta = ctx.tickCounter().getTickDelta(false);
        long now = System.currentTimeMillis();
        boolean third = !mc.options.getPerspective().isFirstPerson();
        Vec3d me = mc.player.getLerpedPos(delta);

        // nieprzezroczyste bryły
        VertexConsumer v = ctx.consumers().getBuffer(RenderLayer.getDebugQuads());
        if (Config.i("pet") > 0 && pet != null) {
            Vec3d at = petPrev.lerp(pet, delta).subtract(cam);
            ms.push();
            ms.translate(at.x, at.y + Math.sin(now / 300.0) * 0.06, at.z);
            ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(petYaw));
            float k = Config.get("petSize");
            ms.scale(k, k, k);
            pet(ms, v, Config.i("pet"), (float) Math.sin(now / 120.0));
            ms.pop();
        }

        v = ctx.consumers().getBuffer(RenderLayer.getLightning());
        int rgb = Config.accent() & 0xFFFFFF;
        for (Mark m : JUMPS) {
            float t = (now - m.time) / 700f;
            at(ms, m.pos.subtract(cam));
            Draw.ring(ms, v, 0.02f, 0.3f + t * 1.6f, 0.4f, (int) (220 * Math.max(0, 1 - t)) << 24 | rgb);
            ms.pop();
        }
        for (Mark m : BUBBLES) {
            float t = (now - m.time) / 500f;
            at(ms, m.pos.subtract(cam));
            ms.multiply(ctx.camera().getRotation());
            ms.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90));
            Draw.ring(ms, v, 0, 0.15f + t * 0.55f, 0.12f, (int) (230 * Math.max(0, 1 - t)) << 24 | rgb);
            ms.pop();
        }
        if (Config.is("esp") && mc.targetedEntity instanceof LivingEntity l) {
            at(ms, l.getLerpedPos(delta).subtract(cam));
            float y = (float) (Math.sin(now / 350.0) * 0.5 + 0.5) * l.getHeight();
            Draw.ring(ms, v, y, l.getWidth() * 1.2f, 0.18f, 0xDD000000 | rgb);
            Draw.ring(ms, v, l.getHeight() - y, l.getWidth() * 1.2f, 0.18f, 0x88000000 | rgb);
            ms.pop();
        }
        if (third && Config.is("hat")) {
            at(ms, me.subtract(cam).add(0, mc.player.getHeight() + 0.12, 0));
            for (int i = 0; i < 12; i++) Draw.ring(ms, v, i * 0.022f, 0.6f - i * 0.048f, 0.07f, 0xB0000000 | rgb);
            ms.pop();
        }
        if (third && Config.is("trail") && TRAIL.size() > 1) {
            Vec3d prev = me;
            int i = 0;
            for (Vec3d p : TRAIL) {
                if (i++ == 0) continue;
                int color = (int) (130 * (1 - i / 21f)) << 24 | rgb;
                Vec3d a = prev.subtract(cam), b = p.subtract(cam);
                Draw.face(ms, v, color, (float) a.x, (float) a.y + 0.2f, (float) a.z, (float) b.x, (float) b.y + 0.2f, (float) b.z,
                        (float) b.x, (float) b.y + 1.2f, (float) b.z, (float) a.x, (float) a.y + 1.2f, (float) a.z);
                Draw.face(ms, v, color, (float) a.x, (float) a.y + 1.2f, (float) a.z, (float) b.x, (float) b.y + 1.2f, (float) b.z,
                        (float) b.x, (float) b.y + 0.2f, (float) b.z, (float) a.x, (float) a.y + 0.2f, (float) a.z);
                prev = p;
            }
        }
    }

    private static void at(MatrixStack ms, Vec3d p) { ms.push(); ms.translate(p.x, p.y, p.z); }

    private static void legs(MatrixStack ms, VertexConsumer v, float walk, int color) {
        for (int x = -1; x <= 1; x += 2)
            for (int z = -1; z <= 1; z += 2)
                Draw.box(ms, v, x * 0.09f, 0.09f, z * 0.14f + walk * 0.03f * x * z, 0.08f, 0.18f, 0.08f, color);
    }

    private static void pet(MatrixStack ms, VertexConsumer v, int type, float walk) {
        switch (type) {
            case 1 -> { // kosmita
                Draw.box(ms, v, -0.07f, 0.09f, walk * 0.04f, 0.08f, 0.18f, 0.08f, 0xFF4FBF5A);
                Draw.box(ms, v, 0.07f, 0.09f, -walk * 0.04f, 0.08f, 0.18f, 0.08f, 0xFF4FBF5A);
                Draw.box(ms, v, 0, 0.3f, 0, 0.22f, 0.26f, 0.14f, 0xFF8A93B8);
                Draw.box(ms, v, 0, 0.62f, 0, 0.46f, 0.36f, 0.36f, 0xFF7CF07C);
                for (int s = -1; s <= 1; s += 2) {
                    Draw.box(ms, v, s * 0.11f, 0.62f, 0.185f, 0.14f, 0.1f, 0.02f, 0xFF08080C);
                    Draw.box(ms, v, s * 0.17f, 0.88f, 0, 0.03f, 0.18f, 0.03f, 0xFF4FBF5A);
                    Draw.box(ms, v, s * 0.17f, 0.99f, 0, 0.08f, 0.08f, 0.08f, 0xFFFF5FD2);
                    Draw.box(ms, v, s * 0.15f, 0.3f, 0, 0.06f, 0.24f, 0.07f, 0xFF7CF07C);
                }
            }
            case 2, 3 -> { // pies i kot
                int fur = type == 2 ? 0xFFC98A4B : 0xFF55586A, dark = Draw.shade(fur, 0.65f);
                legs(ms, v, walk, dark);
                Draw.box(ms, v, 0, 0.27f, 0, 0.27f, 0.21f, 0.42f, fur);
                Draw.box(ms, v, 0, 0.45f, 0.24f, 0.3f, 0.26f, 0.23f, fur);
                Draw.box(ms, v, 0, 0.4f, 0.38f, 0.15f, 0.11f, 0.08f, 0xFFF0E0D0);
                Draw.box(ms, v, 0, 0.44f, 0.425f, 0.06f, 0.045f, 0.02f, type == 2 ? 0xFF1A1A1A : 0xFFFF8FA0);
                for (int s = -1; s <= 1; s += 2) {
                    Draw.box(ms, v, s * 0.08f, 0.5f, 0.357f, 0.05f, 0.055f, 0.01f, type == 2 ? 0xFF15100C : 0xFF8CFF66);
                    if (type == 2) Draw.box(ms, v, s * 0.175f, 0.47f, 0.22f, 0.06f, 0.2f, 0.1f, dark);
                    else Draw.box(ms, v, s * 0.1f, 0.62f, 0.22f, 0.08f, 0.1f, 0.05f, dark);
                }
                Draw.box(ms, v, walk * 0.05f, type == 2 ? 0.38f : 0.48f, -0.25f, 0.06f, type == 2 ? 0.18f : 0.36f, 0.06f, dark);
            }
            case 4 -> { // duszek
                Draw.box(ms, v, 0, 0.75f, 0, 0.34f, 0.3f, 0.3f, 0xDDF4F7FF);
                for (int i = -1; i <= 1; i++) Draw.box(ms, v, i * 0.115f, 0.55f + walk * 0.02f * i, 0, 0.1f, 0.12f, 0.28f, 0xBBE4EAFF);
                Draw.box(ms, v, -0.07f, 0.78f, 0.155f, 0.06f, 0.09f, 0.01f, 0xFF101018);
                Draw.box(ms, v, 0.07f, 0.78f, 0.155f, 0.06f, 0.09f, 0.01f, 0xFF101018);
            }
            default -> { // smoczek
                Draw.box(ms, v, 0, 0.6f, 0, 0.22f, 0.2f, 0.36f, 0xFF7A3FE0);
                Draw.box(ms, v, 0, 0.75f, 0.24f, 0.24f, 0.2f, 0.22f, 0xFF8D52F0);
                Draw.box(ms, v, 0, 0.56f, -0.27f, 0.09f, 0.09f, 0.22f, 0xFF5A2AB0);
                for (int s = -1; s <= 1; s += 2) {
                    Draw.box(ms, v, s * 0.065f, 0.79f, 0.355f, 0.045f, 0.045f, 0.01f, 0xFFFFE040);
                    Draw.box(ms, v, s * 0.08f, 0.88f, 0.2f, 0.04f, 0.1f, 0.04f, 0xFFFFD0A0);
                    ms.push();
                    ms.translate(s * 0.11f, 0.65f, 0);
                    ms.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(s * walk * 35));
                    Draw.box(ms, v, s * 0.17f, 0, 0, 0.34f, 0.025f, 0.24f, 0xDDB58CFF);
                    ms.pop();
                }
            }
        }
    }
}
