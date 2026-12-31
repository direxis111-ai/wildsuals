package wild.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.util.math.Vec3d;

public final class Emotes {
    public static final String[] NAMES = {"Take L", "Floss", "Dab", "Machanie", "Pajacyk", "Robot", "Salut", "Radość"};
    public static int active = -1;
    private static long start;
    private static Vec3d origin;
    private static Perspective previous;

    public static void play(int emote) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (active < 0) previous = mc.options.getPerspective();
        active = emote;
        start = System.currentTimeMillis();
        origin = mc.player.getPos();
        mc.options.setPerspective(Perspective.THIRD_PERSON_FRONT);
    }

    public static void tick(MinecraftClient mc) {
        if (active < 0) return;
        if (mc.player == null || mc.player.getPos().squaredDistanceTo(origin) > 0.04 || mc.options.attackKey.isPressed()
                || System.currentTimeMillis() - start > 10000) {
            active = -1;
            mc.options.setPerspective(previous);
        }
    }

    public static void pose(BipedEntityModel<?> m) {
        float time = (System.currentTimeMillis() - start) / 1000f;
        if (active >= 2) { more(m, time); return; }
        if (active == 0) { // Take the L: litera L na czole i kopnięcia na boki
            float beat = (float) Math.sin(time * 11);
            m.rightArm.pitch = -2.35f; m.rightArm.yaw = -0.5f; m.rightArm.roll = -0.15f;
            m.leftArm.pitch = 0.2f; m.leftArm.roll = -0.6f - Math.abs(beat) * 0.3f;
            m.rightLeg.roll = Math.max(0, beat) * 0.9f;
            m.leftLeg.roll = Math.min(0, beat) * 0.9f;
            m.head.roll = beat * 0.15f;
        } else { // Floss: proste ręce na boki, raz przed, raz za ciałem, biodra w przeciwną stronę
            float swing = (float) Math.sin(time * 9);
            float front = Math.sin(time * 4.5f) >= 0 ? -0.55f : 0.55f;
            m.rightArm.pitch = front; m.leftArm.pitch = -front;
            m.rightArm.roll = swing * 0.9f; m.leftArm.roll = swing * 0.9f;
            m.body.roll = swing * 0.12f;
            m.rightLeg.roll = -swing * 0.14f; m.leftLeg.roll = -swing * 0.14f;
        }
    }

    private static void more(BipedEntityModel<?> m, float t) {
        float a = (float) Math.sin(t * 8), b = (float) Math.abs(Math.sin(t * 6));
        switch (active) {
            case 2 -> { m.rightArm.pitch = -1.6f; m.rightArm.yaw = -0.95f; m.leftArm.pitch = -0.2f; m.leftArm.roll = -2.0f; m.head.pitch = 0.55f; m.head.yaw = -0.5f; }
            case 3 -> { m.rightArm.pitch = 0; m.rightArm.roll = 2.6f + a * 0.35f; }
            case 4 -> { m.rightArm.roll = 0.3f + b * 2.4f; m.leftArm.roll = -0.3f - b * 2.4f; m.rightLeg.roll = b * 0.5f; m.leftLeg.roll = -b * 0.5f; }
            case 5 -> { float s = Math.signum(a); m.rightArm.pitch = -1.57f + s * 0.6f; m.leftArm.pitch = -1.57f - s * 0.6f; m.head.yaw = Math.signum((float) Math.sin(t * 4)) * 0.6f; }
            case 6 -> { m.rightArm.pitch = -2.2f; m.rightArm.yaw = -0.75f; m.leftArm.pitch = 0; }
            default -> { m.rightArm.pitch = -3.0f + a * 0.3f; m.leftArm.pitch = -3.0f - a * 0.3f; m.rightArm.roll = -0.3f; m.leftArm.roll = 0.3f; m.head.pitch = -0.3f; }
        }
    }
}
