package net.lumynitystudios.trueend.core.registries.to_port;

import net.lumynitystudios.trueend.TrueEnd;
import net.lumynitystudios.trueend.content.entity.Unknown;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.*;

public class Entities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
        DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, TrueEnd.MODID);

    public static final RegistryObject<EntityType<Unknown>> UNKNOWN = ENTITY_TYPES
        .register("unknown", () -> EntityType.Builder.of(Unknown::new, MobCategory.CREATURE)
            .sized(0.6f, 1.95f)
            .build(ResourceLocation.parse("true_end:unknown").toString())
        );
}