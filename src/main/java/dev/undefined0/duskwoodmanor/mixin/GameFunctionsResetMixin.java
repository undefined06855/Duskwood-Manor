package dev.undefined0.duskwoodmanor.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import dev.doctor4t.wathe.cca.MapVariablesWorldComponent;
import dev.doctor4t.wathe.game.GameFunctions;
import dev.undefined0.duskwoodmanor.DuskwoodManor;
import dev.undefined0.duskwoodmanor.game.ManorWatheResetLogic;
import net.minecraft.server.world.ChunkTicketType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;

// man do i hate this

@Mixin(GameFunctions.class)
public class GameFunctionsResetMixin {
    @WrapMethod(method = "tryResetTrain")
    private static boolean tryResetTrain(ServerWorld serverWorld, Operation<Boolean> original) {
        if (!serverWorld.getServer().getOverworld().equals(serverWorld)) {
            return original.call(serverWorld);
        }

        long resetTrainStartTime = System.currentTimeMillis();

        DuskwoodManor.LOGGER.info(
            "Loaded entities in world: {}",
            serverWorld.iterateEntities().spliterator().getExactSizeIfKnown()
        );

        MapVariablesWorldComponent areas = MapVariablesWorldComponent.KEY.get(serverWorld);
        BlockPos backupMinPos = BlockPos.ofFloored(areas.getResetTemplateArea().getMinPos());
        BlockPos backupMaxPos = BlockPos.ofFloored(areas.getResetTemplateArea().getMaxPos());
        BlockBox backupTrainBox = BlockBox.create(backupMinPos, backupMaxPos);
        BlockPos trainMinPos = BlockPos.ofFloored(areas.getResetTemplateArea().offset(Vec3d.of(areas.getResetPasteOffset())).getMinPos());
        BlockPos trainMaxPos = trainMinPos.add(backupTrainBox.getDimensions());

        int chunksLoaded = 0;

        // HOW DO I LOAD THESE CHUNKS ??????????????????

        for (int x = Math.floorDiv(backupMinPos.getX(), 16); x <= Math.floorDiv(backupMaxPos.getX(), 16); x++) {
            for (int z = Math.floorDiv(backupMinPos.getZ(), 16); z <= Math.floorDiv(backupMaxPos.getZ(), 16); z++) {
                serverWorld.setChunkForced(x, z, true);
                serverWorld.getChunkManager().addTicket(ChunkTicketType.PLAYER, new ChunkPos(x, z), 2, new ChunkPos(x, z));
                chunksLoaded++;
            }
        }

        for (int x = Math.floorDiv(trainMinPos.getX(), 16); x <= Math.floorDiv(trainMaxPos.getX(), 16); x++) {
            for (int z = Math.floorDiv(trainMinPos.getZ(), 16); z <= Math.floorDiv(trainMaxPos.getZ(), 16); z++) {
                serverWorld.setChunkForced(x, z, true);
                serverWorld.getChunkManager().addTicket(ChunkTicketType.PLAYER, new ChunkPos(x, z), 2, new ChunkPos(x, z));
                chunksLoaded++;
            }
        }

        DuskwoodManor.LOGGER.info(
            "Loaded entities in world: {}",
            serverWorld.iterateEntities().spliterator().getExactSizeIfKnown()
        );

        DuskwoodManor.LOGGER.info("force loaded {} chunks, waiting a few ticks...", chunksLoaded);

        ManorWatheResetLogic.delayAndThenRun(() -> {
            ManorWatheResetLogic.tryCopyEntitiesAndTrain(serverWorld, () -> {
                for (int x = Math.floorDiv(backupMinPos.getX(), 16); x <= Math.floorDiv(backupMaxPos.getX(), 16); x++) {
                    for (int z = Math.floorDiv(backupMinPos.getZ(), 16); z <= Math.floorDiv(backupMaxPos.getZ(), 16); z++) {
                        serverWorld.setChunkForced(x, z, false);
                        serverWorld.getChunkManager().removeTicket(ChunkTicketType.PLAYER, new ChunkPos(x, z), 1, new ChunkPos(x, z));
                    }
                }

                for (int x = Math.floorDiv(trainMinPos.getX(), 16); x <= Math.floorDiv(trainMaxPos.getX(), 16); x++) {
                    for (int z = Math.floorDiv(trainMinPos.getZ(), 16); z <= Math.floorDiv(trainMaxPos.getZ(), 16); z++) {
                        serverWorld.setChunkForced(x, z, false);
                        serverWorld.getChunkManager().removeTicket(ChunkTicketType.PLAYER, new ChunkPos(x, z), 1, new ChunkPos(x, z));
                    }
                }

                DuskwoodManor.LOGGER.info("unloaded chunks");

                long resetTrainEndTime = System.currentTimeMillis();

                DuskwoodManor.LOGGER.info("entire tryResetTrain took {} seconds", (resetTrainEndTime - resetTrainStartTime) / 1000f);
            }, 0);
        }, 200, serverWorld);

        return false;
    }
}
