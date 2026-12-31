package wild.visuals;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import java.util.*;

public final class Particles {
    public static final String[] TYPES = {"star", "heart", "snow", "glow", "crystal"};
    private static final class P {
        Vec3d pos, prev, vel; int age, life, type, color; float size;
    }
    private static final List<P> ALL = new ArrayList<>();

    public static void burst(int type, Vec3d at, int count, double speed, int color) {
        for (int i = 0; i < count && ALL.size() < 1500; i++) {
            P p = new P();
            p.pos = p.prev = at;
            p.vel = new Vec3d(Math.random() - 0.5, Math.random() - 0.25, Math.random() - 0.5).multiply(speed);
            p.life = 18 + (int) (Math.random() * 18);
            p.type = type;
            p.color = color;
            p.size = 0.07f + (float) Math.random() * 0.09f;
            ALL.add(p);
        }
    }

    public static void tick() {
        ALL.removeIf(p -> {
            p.prev = p.pos;
            p.pos = p.pos.add(p.vel);
            p.vel = p.vel.multiply(0.88).add(0, -0.008, 0);
            return ++p.age > p.life;
        });
    }

    public static void render(WorldRenderContext ctx) {
        if (ALL.isEmpty() || ctx.consumers() == null) return;
        MatrixStack ms = ctx.matrixStack();
        Vec3d cam = ctx.camera().getPos();
        float delta = ctx.tickCounter().getTickDelta(false);
        for (int type = 0; type < TYPES.length; type++) {
            VertexConsumer v = null;
            for (P p : ALL) {
                if (p.type != type) continue;
                if (v == null) v = ctx.consumers().getBuffer(RenderLayer.getEntityTranslucentEmissive(
                        Identifier.of("wildvisuals", "textures/particle/" + TYPES[type] + ".png")));
                Vec3d at = p.prev.lerp(p.pos, delta).subtract(cam);
                float s = p.size * Math.min(1f, (p.life - p.age) / 10f);
                int color = p.color | 0xFF000000;
                ms.push();
                ms.translate(at.x, at.y, at.z);
                ms.multiply(ctx.camera().getRotation());
                Matrix4f m = ms.peek().getPositionMatrix();
                float[][] q = {{-s, -s, 0, 1}, {s, -s, 1, 1}, {s, s, 1, 0}, {-s, s, 0, 0}};
                for (float[] k : q)
                    v.vertex(m, k[0], k[1], 0).color(color).texture(k[2], k[3]).overlay(OverlayTexture.DEFAULT_UV)
                            .light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0, 1, 0);
                ms.pop();
            }
        }
    }
}
