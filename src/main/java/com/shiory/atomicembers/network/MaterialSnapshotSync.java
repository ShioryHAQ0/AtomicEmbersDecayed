package com.shiory.atomicembers.network;

import com.shiory.atomicembers.fluid.FluidMaterialProperties;
import com.shiory.atomicembers.fluid.FluidMaterialRegistry;
import com.shiory.atomicembers.radiation.RadiationItemRegistry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Supplier;

public record MaterialSnapshotSync(Map<ResourceLocation, Double> items,
                                   Map<ResourceLocation, FluidMaterialProperties> fluids) {
    static MaterialSnapshotSync create() {
        return new MaterialSnapshotSync(RadiationItemRegistry.exportSnapshot(),
                FluidMaterialRegistry.exportSnapshot());
    }

    static void encode(MaterialSnapshotSync message, FriendlyByteBuf buffer) {
        buffer.writeVarInt(message.items.size());
        message.items.forEach((id, value) -> {
            buffer.writeResourceLocation(id);
            buffer.writeDouble(value);
        });
        buffer.writeVarInt(message.fluids.size());
        message.fluids.forEach((id, value) -> {
            buffer.writeResourceLocation(id);
            buffer.writeDouble(value.radiationPerBucket());
            buffer.writeDouble(value.reactivity());
            buffer.writeDouble(value.specificHeatCapacity());
        });
    }

    static MaterialSnapshotSync decode(FriendlyByteBuf buffer) {
        Map<ResourceLocation, Double> items = new HashMap<>();
        for (int i = buffer.readVarInt(); i > 0; i--)
            items.put(buffer.readResourceLocation(), buffer.readDouble());
        Map<ResourceLocation, FluidMaterialProperties> fluids = new HashMap<>();
        for (int i = buffer.readVarInt(); i > 0; i--) {
            ResourceLocation id = buffer.readResourceLocation();
            fluids.put(id, new FluidMaterialProperties(
                    buffer.readDouble(), buffer.readDouble(), buffer.readDouble()));
        }
        return new MaterialSnapshotSync(Map.copyOf(items), Map.copyOf(fluids));
    }

    static void handle(MaterialSnapshotSync message, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            IdentityHashMap<Item, Double> items = new IdentityHashMap<>();
            message.items.forEach((id, value) -> {
                Item item = ForgeRegistries.ITEMS.getValue(id);
                if (item != null) items.put(item, value);
            });
            IdentityHashMap<Fluid, FluidMaterialProperties> fluids = new IdentityHashMap<>();
            message.fluids.forEach((id, value) -> {
                Fluid fluid = ForgeRegistries.FLUIDS.getValue(id);
                if (fluid != null) fluids.put(fluid, value);
            });
            RadiationItemRegistry.install(items);
            FluidMaterialRegistry.install(fluids);
        });
        ctx.setPacketHandled(true);
    }
}
