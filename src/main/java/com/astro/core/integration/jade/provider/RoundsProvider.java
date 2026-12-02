package com.astro.core.integration.jade.provider;

import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;

import com.astro.core.AstroCore;
import com.astro.core.common.machine.multiblock.electric.AggregateProcessingMachine;
import com.astro.core.common.machine.part.RoundsHatch;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

@SuppressWarnings("all")
public class RoundsProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {

    public static final ResourceLocation UID = AstroCore.id("rounds_info");
    private static final String KEY = "rounds_line";

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        BlockEntity be = accessor.getBlockEntity();
        if (!(be instanceof MetaMachineBlockEntity mmbe)) return;
        if (!(mmbe.getMetaMachine() instanceof AggregateProcessingMachine machine)) return;
        if (!machine.isFormed()) return;

        Component line;
        if (machine.hasUsableRounds()) {
            line = machine.getRoundsStatusLine();
        } else if (!machine.getRecipeLogic().isActive()) {
            line = Component.translatable(RoundsHatch.FAIL_LANG_KEY).withStyle(ChatFormatting.RED);
        } else {
            line = null;
        }

        if (line != null) {
            data.putString(KEY, Component.Serializer.toJson(line));
        }
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (!data.contains(KEY)) return;

        Component line = Component.Serializer.fromJson(data.getString(KEY));
        if (line != null) tooltip.add(line);
    }
}
