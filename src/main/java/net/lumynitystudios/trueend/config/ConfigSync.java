package net.lumynitystudios.trueend.config;


import net.lumynitystudios.trueend.TrueEnd;
import net.lumynitystudios.trueend.core.network.Variables;
import net.lumynitystudios.trueend.core.network.packets.UpdateClientConfigPacket;
import net.lumynitystudios.trueend.core.registries.to_port.Packets;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber
public class ConfigSync {
    @SubscribeEvent
    public static void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        fogUpdate(event);
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        fogUpdate(event);
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        fogUpdate(event);
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        fogUpdate(event);
    }

    private static void fogUpdate(PlayerEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        TrueEnd.wait(5, () ->
            Packets.sendToPlayer(new UpdateClientConfigPacket("showFog", Variables.showFog), player)
        );
    }
}
