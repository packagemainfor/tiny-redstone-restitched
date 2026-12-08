package com.dannyandson.tinyredstone.network;

import com.dannyandson.tinyredstone.TinyRedstone;
import com.dannyandson.tinyredstone.blocks.PanelTile;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;

public record CrashFlagResetSync(BlockPos pos) implements CustomPacketPayload {

    public static final Type<CrashFlagResetSync> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(TinyRedstone.MODID, "crash_flag_reset_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CrashFlagResetSync> STREAM_CODEC =
            StreamCodec.of(CrashFlagResetSync::write, CrashFlagResetSync::read);

    public static CrashFlagResetSync read(FriendlyByteBuf buf) {
        return new CrashFlagResetSync(buf.readBlockPos());
    }

    public static void write(FriendlyByteBuf buf, CrashFlagResetSync msg) {
        buf.writeBlockPos(msg.pos);
    }

    public static void handle(CrashFlagResetSync msg, ServerPlayNetworking.Context ctx) {
        ctx.server().execute(() -> {
            BlockEntity te = ctx.player().level().getBlockEntity(msg.pos);
            if (te instanceof PanelTile panelTile) {
                panelTile.resetCrashFlag();
                panelTile.resetOverflownFlag();
                // Persist the reset and re-sync, otherwise the flags come back from NBT on reload.
                panelTile.sync();
            }
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
