package com.shiory.atomicembers.compat.jade;

import com.shiory.atomicembers.AtomicEmbers;
import com.shiory.atomicembers.feature.centrifuge.block.CentrifugeCoreBlock;
import com.shiory.atomicembers.feature.centrifuge.blockentity.CentrifugeCoreBlockEntity;
import com.shiory.atomicembers.feature.centrifuge.job.CentrifugeJob;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fluids.FluidStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;

import java.util.Locale;

@WailaPlugin
public final class CentrifugeJadePlugin implements IWailaPlugin {
    private static final ResourceLocation UID = AtomicEmbers.id("centrifuge_status");

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(ServerData.INSTANCE,
                CentrifugeCoreBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(ClientComponent.INSTANCE,
                CentrifugeCoreBlock.class);
    }

    private enum ServerData implements IServerDataProvider<BlockAccessor> {
        INSTANCE;

        @Override
        public void appendServerData(CompoundTag tag, BlockAccessor accessor) {
            if (!(accessor.getBlockEntity() instanceof CentrifugeCoreBlockEntity core)) return;
            tag.putString("AtomicEmbersState", core.machineState().name());
            tag.putString("AtomicEmbersReason", core.idleReason().name());
            CentrifugeJob job = core.job();
            if (job == null) return;
            tag.put("AtomicEmbersOutput", job.mainOutput().writeToNBT(new CompoundTag()));
            tag.putInt("AtomicEmbersProgress", job.progress());
            tag.putInt("AtomicEmbersDuration", job.duration());
            tag.putInt("AtomicEmbersSpeed", job.speed());
            tag.putBoolean("AtomicEmbersPendingOutput", job.processingComplete());
        }

        @Override public ResourceLocation getUid() { return UID; }
    }

    private enum ClientComponent implements IBlockComponentProvider {
        INSTANCE;

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            CompoundTag tag = accessor.getServerData();
            if (!tag.contains("AtomicEmbersState")) return;
            String state = tag.getString("AtomicEmbersState").toLowerCase(Locale.ROOT);
            tooltip.add(Component.translatable("jade.atomicembers.centrifuge.state",
                    Component.translatable("jade.atomicembers.centrifuge.state." + state)));
            if (tag.contains("AtomicEmbersOutput")) {
                FluidStack output = FluidStack.loadFluidStackFromNBT(tag.getCompound("AtomicEmbersOutput"));
                tooltip.add(Component.translatable("jade.atomicembers.centrifuge.recipe",
                        output.getDisplayName()));
                double progressSeconds = tag.getInt("AtomicEmbersProgress") / 20.0D;
                double durationSeconds = tag.getInt("AtomicEmbersDuration") / 20.0D;
                tooltip.add(Component.translatable("jade.atomicembers.centrifuge.progress",
                        oneDecimal(progressSeconds), oneDecimal(durationSeconds)));
                if (tag.getBoolean("AtomicEmbersPendingOutput"))
                    tooltip.add(Component.translatable("jade.atomicembers.centrifuge.pending_output"));
                else if (tag.getInt("AtomicEmbersSpeed") > 1)
                    tooltip.add(Component.translatable("jade.atomicembers.centrifuge.overclock",
                            oneDecimal(tag.getInt("AtomicEmbersSpeed"))));
            } else if (!"none".equalsIgnoreCase(tag.getString("AtomicEmbersReason"))) {
                String reason = tag.getString("AtomicEmbersReason").toLowerCase(Locale.ROOT);
                tooltip.add(Component.translatable("jade.atomicembers.centrifuge.reason",
                        Component.translatable("jade.atomicembers.centrifuge.reason." + reason)));
            }
        }

        private static String oneDecimal(double value) {
            return String.format(Locale.ROOT, "%.1f", value);
        }

        @Override public ResourceLocation getUid() { return UID; }
    }
}
