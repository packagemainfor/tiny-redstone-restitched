package com.dannyandson.tinyredstone.network;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public class ModNetworkHandler {

    public static void register() {
        // Client → Server packets
        PayloadTypeRegistry.serverboundPlay().register(RepeaterTickSync.TYPE, RepeaterTickSync.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(TinyBlockColorSync.TYPE, TinyBlockColorSync.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(NoteBlockInstrumentSync.TYPE, NoteBlockInstrumentSync.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(BlueprintSync.TYPE, BlueprintSync.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(RotationLockSync.TYPE, RotationLockSync.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(RotationLockRemoveSync.TYPE, RotationLockRemoveSync.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(CrashFlagResetSync.TYPE, CrashFlagResetSync.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ClearPanelSync.TYPE, ClearPanelSync.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(PushChopperOutputType.TYPE, PushChopperOutputType.STREAM_CODEC);

        // Server → Client packets
        PayloadTypeRegistry.clientboundPlay().register(PlaySound.TYPE, PlaySound.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(PanelCellSync.TYPE, PanelCellSync.STREAM_CODEC);

        // Serverbound receivers
        ServerPlayNetworking.registerGlobalReceiver(RepeaterTickSync.TYPE, RepeaterTickSync::handle);
        ServerPlayNetworking.registerGlobalReceiver(TinyBlockColorSync.TYPE, TinyBlockColorSync::handle);
        ServerPlayNetworking.registerGlobalReceiver(NoteBlockInstrumentSync.TYPE, NoteBlockInstrumentSync::handle);
        ServerPlayNetworking.registerGlobalReceiver(BlueprintSync.TYPE, BlueprintSync::handle);
        ServerPlayNetworking.registerGlobalReceiver(RotationLockSync.TYPE, RotationLockSync::handle);
        ServerPlayNetworking.registerGlobalReceiver(RotationLockRemoveSync.TYPE, RotationLockRemoveSync::handle);
        ServerPlayNetworking.registerGlobalReceiver(CrashFlagResetSync.TYPE, CrashFlagResetSync::handle);
        ServerPlayNetworking.registerGlobalReceiver(ClearPanelSync.TYPE, ClearPanelSync::handle);
        ServerPlayNetworking.registerGlobalReceiver(PushChopperOutputType.TYPE, PushChopperOutputType::handle);
    }

    public static void registerClient() {
        // Clientbound receivers
        ClientPlayNetworking.registerGlobalReceiver(PlaySound.TYPE, PlaySound::handle);
        ClientPlayNetworking.registerGlobalReceiver(PanelCellSync.TYPE, PanelCellSync::handle);
    }

    public static void sendToClient(CustomPacketPayload packet, ServerPlayer player) {
        ServerPlayNetworking.getSender(player).sendPacket(packet);
    }

    public static void sendToServer(CustomPacketPayload packet) {
        ClientPlayNetworking.send(packet);
    }
}
