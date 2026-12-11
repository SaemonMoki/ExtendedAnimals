package mokiyoki.enhancedanimals.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class PatAnimalPacket {
    private final int targetEntityId;

    public PatAnimalPacket(int targetEntityId) {
        this.targetEntityId = targetEntityId;
    }

    public PatAnimalPacket(FriendlyByteBuf buf) {
        this.targetEntityId = buf.readVarInt();
    }

    public void writePacketData(FriendlyByteBuf buf) {
        buf.writeVarInt(this.targetEntityId);
    }

    public boolean processPacket(Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> EAPacketHandler.handlePat(context.getSender(), this.targetEntityId));
        return true;
    }
}
