package com.astro.core.common.data.machine.conditions;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeCondition;
import com.gregtechceu.gtceu.api.recipe.condition.RecipeConditionType;

import net.minecraft.network.chat.Component;

import com.astro.core.common.data.machine.AstroRecipeConditions;
import com.astro.core.common.machine.part.RoundsHatch;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings("all")
public class RoundsCondition extends RecipeCondition<RoundsCondition> {

    public static final Codec<RoundsCondition> CODEC = RecordCodecBuilder
            .create(instance -> RecipeCondition.isReverse(instance).apply(instance, RoundsCondition::new));

    public RoundsCondition() {
        super(false);
    }

    public RoundsCondition(boolean isReverse) {
        super(isReverse);
    }

    @Nullable
    public static RoundsHatch findHatch(MetaMachine machine) {
        if (machine instanceof IMultiController controller) {
            for (IMultiPart part : controller.getParts()) {
                if (part instanceof RoundsHatch hatch) return hatch;
            }
        }
        return null;
    }

    public static boolean hasUsableRounds(@Nullable RoundsHatch hatch) {
        if (hatch == null || !hatch.hasValidRounds()) return false;
        var mat = hatch.getFirstRoundMaterial();
        return mat != null && RoundsHatch.getConsumptionTable().containsKey(mat);
    }

    @Override
    public boolean testCondition(@NotNull GTRecipe recipe, @NotNull RecipeLogic recipeLogic) {
        if (recipeLogic.getProgress() > 0) return true;
        return hasUsableRounds(findHatch(recipeLogic.machine.self()));
    }

    @Override
    public RecipeConditionType<RoundsCondition> getType() {
        return AstroRecipeConditions.ROUNDS;
    }

    @Override
    public boolean isOr() {
        return false;
    }

    @Override
    public Component getTooltips() {
        return Component.translatable("astrogreg.recipe_condition.rounds.requires");
    }

    @Override
    public RoundsCondition createTemplate() {
        return new RoundsCondition();
    }
}
