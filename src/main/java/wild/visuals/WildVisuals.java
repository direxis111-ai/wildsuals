package wild.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class WildVisuals implements ClientModInitializer {
    public static KeyBinding zoom;
    private static KeyBinding menu, emote;

    @Override
    public void onInitializeClient() {
        Config.load();
        menu = key("menu", GLFW.GLFW_KEY_RIGHT_SHIFT);
        zoom = key("zoom", GLFW.GLFW_KEY_C);
        emote = key("emote", GLFW.GLFW_KEY_B);

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (!world.isClient) return ActionResult.PASS;
            if (entity instanceof LivingEntity) onHit(player, entity);
            if (Dummy.is(entity)) { Dummy.hit(player); return ActionResult.FAIL; }
            KillEffects.hit(entity);
            return ActionResult.PASS;
        });
        ClientTickEvents.START_CLIENT_TICK.register(Knife::startTick);
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.wasPressed()) mc.setScreen(new Menu());
            while (emote.wasPressed()) if (mc.player != null) mc.setScreen(new EmoteScreen());
            KillEffects.tick(mc);
            Dummy.tick(mc);
            Emotes.tick(mc);
            World.tick(mc);
            Particles.tick();
            if (Config.is("sprint") && mc.player != null && mc.options.forwardKey.isPressed()) mc.player.setSprinting(!mc.player.isSneaking() && !mc.player.horizontalCollision && !mc.player.isUsingItem() && mc.player.getHungerManager().getFoodLevel() > 6);
        });
        WorldRenderEvents.AFTER_ENTITIES.register(ctx -> {
            KillEffects.render(ctx);
            World.render(ctx);
            Particles.render(ctx);
        });
        HudRenderCallback.EVENT.register((ctx, counter) -> Hud.render(ctx));
    }

    private static void onHit(PlayerEntity player, Entity e) {
        boolean crit = player.getAttackCooldownProgress(0.5f) > 0.9f && player.fallDistance > 0 && !player.isOnGround();
        hitSound(crit);
        Vec3d at = e.getPos().add(0, e.getHeight() * 0.65, 0);
        int type = Config.i("particle");
        int color = Config.ACCENT[Config.i("particleColor")] & 0xFFFFFF;
        if (type > 0) Particles.burst(type - 1, at, Config.i("amount") * (crit ? 2 : 1), 0.35, color);
        if (Config.is("bubbles")) World.bubble(at.add(player.getPos().subtract(e.getPos()).normalize().multiply(0.45)));
    }

    public static void hitSound(boolean crit) {
        String[] hit = {null, "hit_bubble", "hit_bonk", "hit_neon", "hit_punch"};
        String[] crits = {null, "crit_glass", "crit_heavy", "crit_coin"};
        String name = crit && Config.i("critSound") > 0 ? crits[Config.i("critSound")] : hit[Config.i("hitSound")];
        if (name != null) Snd.play(name);
    }

    private static KeyBinding key(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding("key.wildvisuals." + name,
                InputUtil.Type.KEYSYM, code, "Wild Visuals"));
    }

    public static Text styleName(Text original) {
        if (Config.i("nickColor") == 0 && Config.i("nickFont") == 0) return original;
        MutableText t = Text.literal(original.getString());
        return t.styled(s -> {
            if (Config.i("nickColor") != 0) s = s.withColor(Config.nickRgb());
            int f = Config.i("nickFont");
            return s.withFont(f == 4 ? Identifier.of("wildvisuals", "ui") : Identifier.ofVanilla(Config.FONTS[f]));
        });
    }
}
