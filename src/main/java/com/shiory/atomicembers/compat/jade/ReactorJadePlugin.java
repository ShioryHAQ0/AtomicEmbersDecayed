package com.shiory.atomicembers.compat.jade;

import com.shiory.atomicembers.AtomicEmbers;
import com.shiory.atomicembers.feature.reactor.block.ReactorMemberBlock;
import com.shiory.atomicembers.feature.reactor.block.ReactorPortBlock;
import com.shiory.atomicembers.feature.reactor.block.ReactorPumpBlock;
import com.shiory.atomicembers.feature.reactor.blockentity.ReactorPartBlockEntity;
import com.shiory.atomicembers.feature.reactor.blockentity.ReactorPumpBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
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
public final class ReactorJadePlugin implements IWailaPlugin {
    private static final ResourceLocation UID = AtomicEmbers.id("reactor_status");

    @Override public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(ServerData.INSTANCE, ReactorPartBlockEntity.class);
        registration.registerBlockDataProvider(PumpData.INSTANCE, ReactorPumpBlockEntity.class);
    }

    @Override public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(ClientComponent.INSTANCE, ReactorPortBlock.class);
        registration.registerBlockComponent(ClientComponent.INSTANCE, ReactorMemberBlock.class);
        registration.registerBlockComponent(ClientComponent.INSTANCE, ReactorPumpBlock.class);
    }

    private enum PumpData implements IServerDataProvider<BlockAccessor> {
        INSTANCE;
        @Override public void appendServerData(CompoundTag tag, BlockAccessor accessor) {
            if (!(accessor.getBlockEntity() instanceof ReactorPumpBlockEntity pump)) return;
            var master = pump.resolveMaster();
            tag.putBoolean("AtomicEmbersReactorPump", true);
            tag.putDouble("AtomicEmbersPumpEmber", pump.storedEmber());
            tag.putDouble("AtomicEmbersPumpCapacity", pump.emberCapacity());
            tag.putBoolean("AtomicEmbersPumpAttached", master != null);
            tag.putBoolean("AtomicEmbersPumpContributing",
                    master != null && master.isPumpContributing(pump.getBlockPos()));
        }
        @Override public ResourceLocation getUid() { return UID; }
    }

    private enum ServerData implements IServerDataProvider<BlockAccessor> {
        INSTANCE;
        @Override public void appendServerData(CompoundTag tag, BlockAccessor accessor) {
            if (!(accessor.getBlockEntity() instanceof ReactorPartBlockEntity part)
                    || part.master() == null) return;
            var master = part.master();
            tag.putDouble("AtomicEmbersReactorTemperature", master.coreTemperature());
            tag.putDouble("AtomicEmbersReactorMaximum", master.maximumCoreTemperature());
            tag.putDouble("AtomicEmbersReactorPower", master.reactorPower());
            tag.putDouble("AtomicEmbersReactorEmber", master.ember().getEmber());
            tag.putInt("AtomicEmbersReactorFlow", master.flowRate());
            tag.putDouble("AtomicEmbersReactorSmoothFlow", master.smoothFlowRate());
        }
        @Override public ResourceLocation getUid() { return UID; }
    }

    private enum ClientComponent implements IBlockComponentProvider {
        INSTANCE;
        @Override public void appendTooltip(ITooltip tooltip, BlockAccessor accessor,
                                            IPluginConfig config) {
            CompoundTag tag = accessor.getServerData();
            if (tag.getBoolean("AtomicEmbersReactorPump")) {
                tooltip.add(Component.translatable("jade.atomicembers.reactor.pump_ember",
                        oneDecimal(tag.getDouble("AtomicEmbersPumpEmber")),
                        oneDecimal(tag.getDouble("AtomicEmbersPumpCapacity"))));
                String state = !tag.getBoolean("AtomicEmbersPumpAttached") ? "detached"
                        : tag.getBoolean("AtomicEmbersPumpContributing") ? "active" : "standby";
                tooltip.add(Component.translatable("jade.atomicembers.reactor.pump_state",
                        Component.translatable("jade.atomicembers.reactor.pump_state." + state)));
                return;
            }
            if (!tag.contains("AtomicEmbersReactorTemperature")) return;
            tooltip.add(Component.translatable("jade.atomicembers.reactor.temperature",
                    oneDecimal(tag.getDouble("AtomicEmbersReactorTemperature")),
                    oneDecimal(tag.getDouble("AtomicEmbersReactorMaximum"))));
            tooltip.add(Component.translatable("jade.atomicembers.reactor.power",
                    oneDecimal(tag.getDouble("AtomicEmbersReactorPower"))));
            tooltip.add(Component.translatable("jade.atomicembers.reactor.ember",
                    oneDecimal(tag.getDouble("AtomicEmbersReactorEmber"))));
            tooltip.add(Component.translatable("jade.atomicembers.reactor.flow",
                    tag.getInt("AtomicEmbersReactorFlow")));
            if (tag.getInt("AtomicEmbersReactorFlow") == 0
                    && tag.getDouble("AtomicEmbersReactorSmoothFlow") > 1.0D) {
                tooltip.add(Component.translatable("jade.atomicembers.reactor.fuel_blocked"));
            }
        }
        private static String oneDecimal(double value) {
            return String.format(Locale.ROOT, "%.1f", value);
        }
        @Override public ResourceLocation getUid() { return UID; }
    }
}
