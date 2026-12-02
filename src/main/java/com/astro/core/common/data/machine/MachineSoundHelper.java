package com.astro.core.common.data.machine;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.sound.AutoReleasedSound;
import com.gregtechceu.gtceu.api.sound.SoundEntry;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class MachineSoundHelper {

    private final SoundEntry entry;

    @OnlyIn(Dist.CLIENT)
    private AutoReleasedSound sound;

    public MachineSoundHelper(SoundEntry entry) {
        this.entry = entry;
    }

    // for machines that don't use proper recipe types so that they can make noise while "working"
    @OnlyIn(Dist.CLIENT)
    public void update(WorkableMultiblockMachine machine) {
        if (!machine.getRecipeLogic().isWorking() || machine.isMuffled()) return;
        if (sound != null && !sound.isStopped()) return;

        sound = entry.playAutoReleasedSound(
                () -> machine.isFormed() && machine.getRecipeLogic().isWorking() && !machine.isMuffled() &&
                        MetaMachine.getMachine(machine.getLevel(), machine.getPos()) == machine,
                machine.getPos(), true, 0, 1, 1);
    }
}
