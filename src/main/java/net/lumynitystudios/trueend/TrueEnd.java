package net.lumynitystudios.trueend;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import net.lumynitystudios.trueend.content.entity.Unknown;
import net.lumynitystudios.trueend.content.world.biome.seeping_reality.SeepingForestRegion;
import net.lumynitystudios.trueend.core.registries.to_port.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.util.thread.SidedThreadGroups;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import terrablender.api.Regions;

import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;

@Mod("true_end")
public class TrueEnd {
    public static final Logger LOGGER = LogManager.getLogger(TrueEnd.class);
    public static final String MODID = "true_end";
    private static final String PROTOCOL_VERSION = "1";
    private static final Collection<AbstractMap.SimpleEntry<Runnable, Integer>> workQueue = new ConcurrentLinkedQueue<>();
    public static IEventBus EVENT_BUS;
    public static final SimpleChannel PACKET_HANDLER = NetworkRegistry.newSimpleChannel(asId("simple_channel"), () -> PROTOCOL_VERSION, PROTOCOL_VERSION::equals, PROTOCOL_VERSION::equals);

    public TrueEnd(FMLJavaModLoadingContext modContext) {
        MinecraftForge.EVENT_BUS.register(this);
        EVENT_BUS = modContext.getModEventBus();

        Items.REGISTRY.register(EVENT_BUS);
        Blocks.REGISTRY.register(EVENT_BUS);
        Particles.REGISTRY.register(EVENT_BUS);
        Entities.ENTITY_TYPES.register(EVENT_BUS);
        Sounds.REGISTRY.register(EVENT_BUS);
        Guis.REGISTRY.register(EVENT_BUS);
        Tabs.REGISTRY.register(EVENT_BUS);

        EVENT_BUS.addListener(this::commonSetup);
        EVENT_BUS.addListener(this::onEntityAttributeCreation);
    }

    public static ResourceLocation asId(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }

    public static void wait(int tick, Runnable action) {
        if (Thread.currentThread().getThreadGroup() == SidedThreadGroups.SERVER) {
            workQueue.add(new AbstractMap.SimpleEntry<>(action, tick));
        }
    }

    //Util methods
    public static void messageWithCooldown(ServerPlayer player, String[] jsonLines, int cooldown) {
        for (int i = 0; i < jsonLines.length; i++) {
            String rawJson = jsonLines[i];
            wait(1 + cooldown * i, () -> {
                JsonElement jsonElement = JsonParser.parseString(rawJson);
                Component component = Component.Serializer.fromJson(jsonElement);
                if (component != null) {
                    player.sendSystemMessage(component);
                }
            });
        }
    }

    public static boolean inModList(String ModID) {
        return ModList.get().isLoaded(ModID);
    }

    public static boolean hasAdvancement(ServerPlayer player, ResourceLocation AdvancementID) {
        return player.getAdvancements().getOrStartProgress(
            Objects.requireNonNull(player.server.getAdvancements().getAdvancement(AdvancementID))
        ).isDone();
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            Regions.register(new SeepingForestRegion(asId("overworld_region"), 1));
            Packets.register();
        });
    }

    @SubscribeEvent
    public void tick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            List<AbstractMap.SimpleEntry<Runnable, Integer>> actions = new ArrayList<>();
            workQueue.forEach(work -> {
                work.setValue(work.getValue() - 1);
                if (work.getValue() == 0) {
                    actions.add(work);
                }
            });
            actions.forEach(e -> e.getKey().run());
            workQueue.removeAll(actions);
        }
    }

    @SubscribeEvent
    public void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
        event.put(Entities.UNKNOWN.get(), Unknown.createAttributes().build());
    }
}