package net.lumynitystudios.trueend.content.command.calls.screentests;

import net.lumynitystudios.trueend.client.CreditsScreen;
import net.lumynitystudios.trueend.core.registries.to_port.Sounds;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.registries.ForgeRegistries;

@OnlyIn(Dist.CLIENT)
public class TestCredits {
    public static void play() {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            mc.getSoundManager().stop();
            mc.player.playNotifySound(ForgeRegistries.SOUND_EVENTS.getValue(Sounds.MOD_CREDITS_MUSIC.getId()), SoundSource.MASTER, 1f, 1f);
            mc.setScreen(new CreditsScreen());
        });
    }
}
