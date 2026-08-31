package com.shiory.atomicembers.feature.reactor;

import com.shiory.atomicembers.AtomicEmbers;
import com.shiory.atomicembers.feature.reactor.blockentity.ReactorInputBlockEntity;
import com.shiory.atomicembers.feature.reactor.blockentity.ReactorPartBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AtomicEmbers.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ReactorStructureEvents {
    private static final ThreadLocal<Boolean> REBREAKING_RESTORED_BLOCK =
            ThreadLocal.withInitial(() -> false);

    private ReactorStructureEvents() {}

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void beforePlayerBreak(BlockEvent.BreakEvent event) {
        if (event.isCanceled() || REBREAKING_RESTORED_BLOCK.get()
                || !(event.getLevel() instanceof ServerLevel level)) return;
        BlockEntity entity = level.getBlockEntity(event.getPos());
        boolean replacedMember = entity instanceof ReactorPartBlockEntity part
                && part.formed()
                && level.getBlockState(event.getPos()).is(
                        com.shiory.atomicembers.registry.ModBlocks.REACTOR_MEMBER.get());
        if (!disassembleContaining(level, event.getPos()) || !replacedMember) return;

        // The original BreakEvent still carries reactor_member (whose loot is deliberately empty).
        // Cancel it and perform one ordinary break against the constituent block just restored.
        event.setCanceled(true);
        if (event.getPlayer() instanceof ServerPlayer player) {
            REBREAKING_RESTORED_BLOCK.set(true);
            try {
                player.gameMode.destroyBlock(event.getPos());
            } finally {
                REBREAKING_RESTORED_BLOCK.remove();
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void beforeExplosion(ExplosionEvent.Detonate event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        for (BlockPos pos : event.getAffectedBlocks()) disassembleContaining(level, pos);
    }

    private static boolean disassembleContaining(ServerLevel level, BlockPos pos) {
        BlockEntity entity = level.getBlockEntity(pos);
        ReactorInputBlockEntity master = null;
        if (entity instanceof ReactorInputBlockEntity input && input.formed()) master = input;
        else if (entity instanceof ReactorPartBlockEntity part && part.formed()) master = part.master();
        return master != null && !master.disassembling()
                && ReactorStructureService.disassemble(level, master);
    }
}
