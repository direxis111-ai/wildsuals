package wild.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public final class Snd {
    public static void play(String name) {
        float volume = Config.get("volume");
        if (volume <= 0) return;
        MinecraftClient.getInstance().getSoundManager().play(PositionedSoundInstance.master(
                SoundEvent.of(Identifier.of("wildvisuals", name)), 0.95f + (float) Math.random() * 0.1f, volume));
    }
}
