package com.shiory.atomicembers.compat.embers;

import com.rekindled.embers.research.ResearchBase;
import com.rekindled.embers.research.ResearchCategory;
import com.rekindled.embers.research.ResearchManager;
import com.rekindled.embers.research.subtypes.ResearchShowItem;
import com.shiory.atomicembers.AtomicEmbers;
import com.shiory.atomicembers.registry.ModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;

public final class EmbersResearchCompat {
    private EmbersResearchCompat() {
    }

    public static void bootstrap() {
        registerRadiantTyrfing();
        if (ModList.get().isLoaded("curios")) registerRadiantAmulet();
    }

    private static void registerRadiantTyrfing() {
        ResearchCategory category = ResearchManager.categoryAlchemy;
        ResearchBase parent = ResearchManager.tyrfing;
        if (category == null || parent == null || contains(category, "radiant_tyrfing")) return;

        ResearchBase research = new ResearchBase(AtomicEmbers.id("radiant_tyrfing"),
                new ItemStack(ModItems.RADIANT_TYRFING.get()), 10, 6)
                .addAncestor(parent);
        category.addResearch(research);
    }

    private static void registerRadiantAmulet() {
        ResearchCategory category = ResearchManager.subCategoryBaubles;
        ResearchBase parent = ResearchManager.cost_reduction;
        if (category == null || parent == null || contains(category, "radiant_amulet")) return;

        ResearchShowItem research = new ResearchShowItem(AtomicEmbers.id("radiant_amulet"),
                new ItemStack(ModItems.RADIANT_AMULET.get()), 7, 6)
                .addItem(new ResearchShowItem.DisplayItem(
                        new ItemStack(ModItems.RUNE_TYCHOS_QUADRANT.get()),
                        new ItemStack(ModItems.RUNE_SIFS_SHEAF.get()),
                        new ItemStack(ModItems.RUNE_BIFROST.get())))
                .addItem(new ResearchShowItem.DisplayItem(
                        new ItemStack(ModItems.RUNE_ANDVARANAUT.get()),
                        new ItemStack(ModItems.RUNE_IDUNNS_APPLE.get())));
        research.addAncestor(parent);
        category.addResearch(research);
    }

    private static boolean contains(ResearchCategory category, String path) {
        return category.researches.stream().anyMatch(
                research -> research.id.equals(AtomicEmbers.id(path)));
    }
}
