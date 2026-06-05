package fr.mrghastien.vivens.network;

import fr.mrghastien.vivens.SoilData;
import fr.mrghastien.vivens.client.ClientSoilCache;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handlers.ClientPayloadHandler;
import net.neoforged.neoforge.network.handlers.ServerPayloadHandler;
import net.neoforged.neoforge.network.handling.DirectionalPayloadHandler;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class NetworkEvents {
    @SubscribeEvent // on the mod event bus
    public static void register(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(
                SoilDataPacket.TYPE,
                SoilDataPacket.STREAM_CODEC,
                ClientSoilCache::handle
        );
    }
}
