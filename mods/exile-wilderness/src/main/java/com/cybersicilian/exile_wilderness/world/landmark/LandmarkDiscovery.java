package com.cybersicilian.exile_wilderness.world.landmark;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Walking into a landmark for the first time shows its name, and records it on the player
 * (persistent data "exile_wilderness:landmarks": origin -> {name, kind, x, y, z}), which is what the map and the
 * Ledger read to mark discovered places.
 */
public final class LandmarkDiscovery {
    public static final String KEY = "exile_wilderness:landmarks";

    private LandmarkDiscovery() {
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 40 != 0) {
            return;
        }
        ServerLevel level = player.serverLevel();
        for (Structure structure : landmarkStructures(level)) {
            StructureStart start = level.structureManager().getStructureWithPieceAt(player.blockPosition(), structure);
            if (!start.isValid()) {
                continue;
            }
            for (StructurePiece piece : start.getPieces()) {
                if (piece instanceof LandmarkPiece lp) {
                    discover(player, lp);
                    return;
                }
            }
        }
    }

    static void discover(ServerPlayer player, LandmarkPiece lp) {
        CompoundTag all = player.getPersistentData().getCompound(KEY);
        String id = Long.toString(lp.origin().asLong());
        if (all.contains(id)) {
            return;
        }
        CompoundTag entry = new CompoundTag();
        entry.putString("name", lp.name());
        entry.putString("kind", lp.kind().id());
        entry.putInt("x", lp.origin().getX());
        entry.putInt("y", lp.origin().getY());
        entry.putInt("z", lp.origin().getZ());
        entry.putLong("day", player.level().getDayTime() / 24000L);
        all.put(id, entry);
        player.getPersistentData().put(KEY, all);
        player.connection.send(new ClientboundSetTitlesAnimationPacket(10, 70, 25));
        player.connection.send(new ClientboundSetSubtitleTextPacket(
                Component.translatable("landmark.exile_wilderness." + lp.kind().id()).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC)));
        player.connection.send(new ClientboundSetTitleTextPacket(Component.literal(lp.name()).withStyle(ChatFormatting.GOLD)));
    }

    private static List<Structure> landmarkStructures(ServerLevel level) {
        List<Structure> out = new ArrayList<>();
        for (Structure s : level.registryAccess().registryOrThrow(Registries.STRUCTURE)) {
            if (s instanceof LandmarkStructure) {
                out.add(s);
            }
        }
        return out;
    }
}
