package net.lumynitystudios.trueend.core.registries.to_port;

import net.lumynitystudios.trueend.TrueEnd;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.*;

public class Sounds {
    public static final DeferredRegister<SoundEvent> REGISTRY = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, TrueEnd.MODID);
    public static final RegistryObject<SoundEvent> VINE_BOOM = sound("vine_boom");
    public static final RegistryObject<SoundEvent> MOD_CREDITS_MUSIC = sound("back_in_the_game");
    public static final RegistryObject<SoundEvent> MUSIC_FARLANDS = sound("farlands");
    public static final RegistryObject<SoundEvent> MUSIC_NEVER_ALONE = sound("never_alone");
    public static final RegistryObject<SoundEvent> DAISY_BELL = sound("daisy_bell");

    private static RegistryObject<SoundEvent> sound(String name) {
        return REGISTRY.register(name, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.parse(TrueEnd.MODID + ":" + name)));
    }
}