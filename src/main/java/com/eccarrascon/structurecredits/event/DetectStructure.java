package com.eccarrascon.structurecredits.event;

import com.eccarrascon.structurecredits.network.StructureCreditsNet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

import java.util.List;

public class DetectStructure {

    private int ticksSinceCheck = 0;
    private Holder<Structure> actualStructure;

    public void tick(ServerPlayer player) {
        if (player.level().isClientSide()) return;

        ticksSinceCheck++;
        if (ticksSinceCheck >= 20) {
            ticksSinceCheck = 0;
            if (player.level() instanceof ServerLevel serverLevel) {
                isPlayerInAnyStructure(player, serverLevel, player.getX(), player.getY(), player.getZ());
            }
        }
    }

    public void isPlayerInAnyStructure(ServerPlayer player, ServerLevel level, double x, double y, double z) {
        BlockPos pos = BlockPos.containing(x, y, z);
        if (actualStructure != null && level.structureManager().getStructureWithPieceAt(pos, actualStructure.value()).isValid()) {
            return;
        }

        actualStructure = null;

        ChunkPos playerChunkPos = new ChunkPos((int) x >> 4, (int) z >> 4);
        List<StructureStart> structuresInChunk = level.structureManager()
                .startsForStructure(playerChunkPos, predicate -> true);

        Registry<Structure> structureRegistry = level.registryAccess().lookupOrThrow(Registries.STRUCTURE);

        for (StructureStart structure : structuresInChunk) {
            Structure structureValue = structure.getStructure();
            if (level.structureManager().getStructureWithPieceAt(pos, structureValue).isValid()) {
                actualStructure = structureRegistry.wrapAsHolder(structureValue);
                Identifier id = structureRegistry.getKey(structureValue);
                if (id != null) {
                    StructureCreditsNet.sendStructureName(player, id.toString());
                }
                break;
            }
        }
    }
}
