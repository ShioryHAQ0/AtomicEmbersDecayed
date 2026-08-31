package com.shiory.atomicembers.feature.centrifuge.job;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;

public final class CentrifugeJob {
    private final ResourceLocation recipeId;
    private final int duration;
    private final int speed;
    private final double emberPerTick;
    private int progress;
    private boolean processingComplete;
    private final FluidStack mainOutput;
    private boolean mainCommitted;
    private final List<PlannedOutput> secondaryOutputs;

    public CentrifugeJob(ResourceLocation recipeId, int duration, int speed, double emberPerTick,
                         FluidStack mainOutput, List<PlannedOutput> secondaryOutputs) {
        this(recipeId, duration, speed, emberPerTick, 0, false, mainOutput, false, secondaryOutputs);
    }

    private CentrifugeJob(ResourceLocation recipeId, int duration, int speed, double emberPerTick,
                          int progress, boolean processingComplete, FluidStack mainOutput,
                          boolean mainCommitted, List<PlannedOutput> secondaryOutputs) {
        this.recipeId = recipeId;
        this.duration = Math.max(1, duration);
        this.speed = Math.max(1, speed);
        this.emberPerTick = emberPerTick;
        this.progress = Math.max(0, progress);
        this.processingComplete = processingComplete;
        this.mainOutput = mainOutput.copy();
        this.mainCommitted = mainCommitted;
        this.secondaryOutputs = new ArrayList<>(secondaryOutputs);
    }

    public ResourceLocation recipeId() { return recipeId; }
    public int duration() { return duration; }
    public int progress() { return progress; }
    public int speed() { return speed; }
    public double emberPerTick() { return emberPerTick; }
    public boolean processingComplete() { return processingComplete; }
    public FluidStack mainOutput() { return mainOutput.copy(); }
    public boolean mainPending() { return !mainCommitted; }
    public List<PlannedOutput> secondaryOutputs() { return List.copyOf(secondaryOutputs); }

    public void advance() {
        progress = Math.min(duration, progress + speed);
        processingComplete = progress >= duration;
    }

    public void commitMain() { mainCommitted = true; }
    public boolean allCommitted() {
        return mainCommitted && secondaryOutputs.stream().noneMatch(PlannedOutput::pending);
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("Recipe", recipeId.toString());
        tag.putInt("Duration", duration);
        tag.putInt("Speed", speed);
        tag.putDouble("EmberPerTick", emberPerTick);
        tag.putInt("Progress", progress);
        tag.putBoolean("ProcessingComplete", processingComplete);
        tag.put("MainOutput", mainOutput.writeToNBT(new CompoundTag()));
        tag.putBoolean("MainCommitted", mainCommitted);
        ListTag outputs = new ListTag();
        secondaryOutputs.forEach(output -> outputs.add(output.save()));
        tag.put("SecondaryOutputs", outputs);
        return tag;
    }

    public static CentrifugeJob load(CompoundTag tag) {
        List<PlannedOutput> outputs = new ArrayList<>();
        ListTag list = tag.getList("SecondaryOutputs", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) outputs.add(PlannedOutput.load(list.getCompound(i)));
        ResourceLocation recipe = ResourceLocation.tryParse(tag.getString("Recipe"));
        if (recipe == null) throw new IllegalArgumentException("Invalid centrifuge recipe id");
        boolean complete = tag.getBoolean("ProcessingComplete");
        // Contract: an unfinished job keeps its recipe and frozen output allocation,
        // but loses progress and overclock when loaded again.
        int duration = Math.max(1, tag.getInt("Duration"));
        return new CentrifugeJob(recipe,
                duration, complete ? tag.getInt("Speed") : 1,
                complete ? tag.getDouble("EmberPerTick") : 0.1D,
                complete ? duration : 0, complete,
                FluidStack.loadFluidStackFromNBT(tag.getCompound("MainOutput")),
                tag.getBoolean("MainCommitted"), outputs);
    }
}
