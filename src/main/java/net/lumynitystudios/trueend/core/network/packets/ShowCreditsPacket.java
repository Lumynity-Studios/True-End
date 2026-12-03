package net.lumynitystudios.trueend.core.network.packets;

import net.lumynitystudios.trueend.content.command.calls.screentests.TestCredits;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class ShowCreditsPacket {
    public ShowCreditsPacket() {
    }

    public ShowCreditsPacket(FriendlyByteBuf buf) {
    }

    public void toBytes(FriendlyByteBuf buf) {
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        if (context.get().getDirection().getReceptionSide().isClient()) {
            context.get().enqueueWork(() -> {
                TestCredits.play();
            });
        }

        context.get().setPacketHandled(true);
    }
}
