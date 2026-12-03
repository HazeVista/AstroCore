package com.astro.core.common.machine.multiblock.electric;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;

import net.minecraft.network.chat.Component;

import com.astro.core.common.data.machine.conditions.RoundsCondition;
import com.astro.core.common.machine.part.RoundsHatch;
import org.jetbrains.annotations.Nullable;

import java.text.DecimalFormat;
import java.util.List;

public class AggregateProcessingMachine extends WorkableElectricMultiblockMachine {

    private static final DecimalFormat PERCENT = new DecimalFormat("0.##");

    public AggregateProcessingMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    @Override
    public boolean beforeWorking(@Nullable GTRecipe recipe) {
        var hatch = RoundsCondition.findHatch(this);
        if (!RoundsCondition.hasUsableRounds(hatch)) return false;
        if (!super.beforeWorking(recipe)) return false;
        hatch.rollConsume();
        return true;
    }

    @Nullable
    public Component getRoundsStatusLine() {
        if (!isFormed()) return null;

        var hatch = RoundsCondition.findHatch(this);
        if (hatch == null) return null;

        var material = hatch.getFirstRoundMaterial();
        if (!RoundsCondition.hasUsableRounds(hatch)) {
            if (material != null && !RoundsHatch.getConsumptionTable().containsKey(material)) {
                return Component.translatable("astrogreg.machine.rounds_status.unsupported",
                        material.getLocalizedName());
            }
            return Component.translatable("astrogreg.machine.rounds_status.missing");
        }

        float rate = RoundsHatch.getConsumptionTable().get(material);
        return Component.translatable("astrogreg.machine.rounds_status.active",
                material.getLocalizedName(), PERCENT.format(rate * 100));
    }

    public boolean hasUsableRounds() {
        var hatch = RoundsCondition.findHatch(this);
        return hatch != null && RoundsCondition.hasUsableRounds(hatch);
    }

    @Override
    public void addDisplayText(List<Component> textList) {
        int start = textList.size();
        super.addDisplayText(textList);
        var line = getRoundsStatusLine();
        if (line != null) textList.add(start, line);
    }
}
