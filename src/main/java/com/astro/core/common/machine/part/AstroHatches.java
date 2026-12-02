package com.astro.core.common.machine.part;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ParallelHatchPartMachine;
import com.gregtechceu.gtceu.utils.FormattingUtil;

import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockBehaviour;

import com.astro.core.AstroCore;
import com.astro.core.common.AstroMachineUtils;
import com.astro.core.common.machine.trait.AstroPartAbility;
import com.astro.core.integration.create.AstroKineticMachineDefinition;
import com.astro.core.integration.create.AstroKineticMachineUtils;

import static com.astro.core.common.AstroMachineUtils.registerTieredMachines;
import static com.astro.core.common.registry.AstroRegistry.REGISTRATE;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties.IS_FORMED;
import static com.gregtechceu.gtceu.common.data.models.GTMachineModels.createMaintenanceModel;
import static com.gregtechceu.gtceu.common.data.models.GTMachineModels.createWorkableTieredHullMachineModel;

@SuppressWarnings("all")
public class AstroHatches {

    public static final MachineDefinition WATER_HATCH = REGISTRATE
            .machine("water_input_hatch", AstroWaterHatch::new)
            .rotationState(RotationState.ALL)
            .overlaySteamHullModel("water_hatch")
            .modelProperty(IS_FORMED, false)
            .tooltips(Component.translatable("gtceu.universal.tooltip.fluid_storage_capacity",
                    AstroWaterHatch.INITIAL_TANK_CAPACITY),
                    Component.translatable("astrogreg.machine.water_hatch.tooltip"))
            .allowCoverOnFront(true)
            .register();

    public static final AstroKineticMachineDefinition KINETIC_INPUT_HATCH = AstroKineticMachineUtils
            .registerKineticMachine(
                    "kinetic_input_hatch",
                    id -> new AstroKineticMachineDefinition(id, false, 4f).setFrontRotation(true),
                    holder -> new KineticInputHatch(holder, 0))
            .rotationState(RotationState.ALL)
            .langValue("Kinetic Input Box")
            .abilities(AstroPartAbility.KINETIC_INPUT)
            .blockProp(BlockBehaviour.Properties::dynamicShape)
            .blockProp(BlockBehaviour.Properties::noOcclusion)
            .overlaySteamHullModel("kinetic_input_hatch")
            .hasBER(true)
            .onBlockEntityRegister(AstroKineticMachineUtils::setupFlywheelRender)
            .register();

    public static final AstroKineticMachineDefinition KINETIC_OUTPUT_HATCH = AstroKineticMachineUtils
            .registerKineticMachine(
                    "kinetic_output_hatch",
                    id -> new AstroKineticMachineDefinition(id, true, 4f).setFrontRotation(true),
                    holder -> new KineticOutputHatch(holder, 0))
            .rotationState(RotationState.ALL)
            .langValue("Kinetic Output Box")
            .abilities(AstroPartAbility.KINETIC_OUTPUT)
            .blockProp(BlockBehaviour.Properties::dynamicShape)
            .blockProp(BlockBehaviour.Properties::noOcclusion)
            .overlaySteamHullModel("kinetic_output_hatch")
            .hasBER(true)
            .onBlockEntityRegister(AstroKineticMachineUtils::setupFlywheelRender)
            .register();

    public static final MachineDefinition[] MANA_INPUT_HATCH = registerTieredMachines("mana_input_hatch",
            (holder, tier) -> new AstroManaHatches(holder, tier),
            (tier, builder) -> {
                long capacity = AstroManaHatches.INITIAL_TANK_CAPACITY * (1L << (tier - 1));
                return builder
                        .langValue(VNF[tier] + " Arcane Sink Hatch")
                        .rotationState(RotationState.ALL)
                        .abilities(AstroPartAbility.IMPORT_EXOTIC_MATTER)
                        .modelProperty(IS_FORMED, false)
                        .colorOverlayTieredHullModel(
                                AstroCore.id("block/machines/hatches/mana_input_hatch/overlay_front"),
                                null,
                                AstroCore.id(
                                        "block/machines/hatches/mana_input_hatch/overlay_pipe_in_emissive"))
                        .tooltips(Component.translatable("astrogreg.machine.mana_input_hatch.tooltip"),
                                Component.translatable("gtceu.universal.tooltip.fluid_storage_capacity",
                                        FormattingUtil.formatNumbers(capacity)))
                        .allowCoverOnFront(true)
                        .register();
            },
            LV, MV, HV, EV, IV, LuV, ZPM, UV, UHV);

    public static final MachineDefinition[] MANA_OUTPUT_HATCH = registerTieredMachines("mana_output_hatch",
            (holder, tier) -> new AstroManaHatches(holder, tier, IO.OUT),
            (tier, builder) -> {
                long capacity = AstroManaHatches.INITIAL_TANK_CAPACITY * (1L << (tier - 1));
                return builder
                        .langValue(VNF[tier] + " Arcane Source Hatch")
                        .rotationState(RotationState.ALL)
                        .abilities(AstroPartAbility.EXPORT_EXOTIC_MATTER)
                        .modelProperty(IS_FORMED, false)
                        .colorOverlayTieredHullModel(
                                AstroCore.id("block/machines/hatches/mana_output_hatch/overlay_front"),
                                null,
                                AstroCore.id(
                                        "block/machines/hatches/mana_output_hatch/overlay_pipe_out_emissive"))
                        .tooltips(Component.translatable("astrogreg.machine.mana_output_hatch.tooltip"),
                                Component.translatable("gtceu.universal.tooltip.fluid_storage_capacity",
                                        FormattingUtil.formatNumbers(capacity * 2)))
                        .allowCoverOnFront(true)
                        .register();
            },
            LV, MV, HV, EV, IV, LuV, ZPM, UV, UHV);

    public static final MachineDefinition[] CWU_INPUT_HATCH = AstroMachineUtils.registerTieredMachines(
            "cwu_input_hatch",
            CWUInputHatch::new,
            (tier, builder) -> builder
                    .langValue("Basic Data Reception Hatch")
                    .abilities(PartAbility.COMPUTATION_DATA_RECEPTION)
                    .tooltips(Component.translatable("astrogreg.machine.cwu_input_hatch.tooltip"),
                            Component.translatable("gtceu.part_sharing.disabled"))
                    .rotationState(RotationState.ALL)
                    .modelProperty(IS_FORMED, false)
                    .overlayTieredHullModel("optical_data_hatch")
                    .register(),
            HV);

    public static final MachineDefinition OBSERVATORY_DATA_HOLDER = REGISTRATE
            .machine("observatory_object_holder", ObservatoryObjectHolderMachine::new)
            .langValue("Observatory Research Panel")
            .tier(HV)
            .rotationState(RotationState.ALL)
            .abilities(PartAbility.OBJECT_HOLDER)
            .modelProperty(IS_FORMED, false)
            .modelProperty(GTMachineModelProperties.RECIPE_LOGIC_STATUS, RecipeLogic.Status.IDLE)
            .model(createWorkableTieredHullMachineModel(GTCEu.id("block/machines/object_holder"))
                    .andThen((ctx, prov, model) -> {
                        model.addReplaceableTextures("bottom", "top", "side");
                    }))
            .register();

    public static final MachineDefinition OXYGENATED_MAINTENANCE_HATCH = REGISTRATE
            .machine("oxygenated_maintenance_hatch", OxygenatedMaintenanceHatch::new)
            .langValue("Oxygenated Maintenance Hatch")
            .rotationState(RotationState.ALL)
            .abilities(PartAbility.MAINTENANCE)
            .modelProperty(IS_FORMED, false)
            .tooltips(Component.translatable("gtceu.part_sharing.disabled"))
            .overlayTieredHullModel(AstroCore.id("block/machine/part/maintenance_hatch_oxygen"))
            .tier(EV)
            .register();

    public static final MachineDefinition ADVANCED_CONFIGURABLE_MAINTENANCE_HATCH = REGISTRATE
            .machine("advanced_configurable_maintenance_hatch", AdvancedConfigurableMaintenanceHatch::new)
            .langValue("Advanced Configurable Maintenance Hatch")
            .rotationState(RotationState.ALL)
            .abilities(PartAbility.MAINTENANCE)
            .modelProperty(IS_FORMED, false)
            .modelProperty(GTMachineModelProperties.IS_TAPED, false)
            .tooltips(
                    Component.translatable("gtceu.machine.maintenance_hatch_configurable.tooltip.0"),
                    Component.translatable("gtceu.machine.maintenance_hatch_configurable.tooltip.1"),
                    Component.translatable("gtceu.part_sharing.disabled"))
            .model(createMaintenanceModel(AstroCore.id("block/machine/part/advanced_configurable_maintenance_hatch")))
            .tier(UV)
            .register();

    public static final MachineDefinition[] PARALLEL_HATCH = registerTieredMachines("parallel_hatch",
            ParallelHatchPartMachine::new,
            (tier, builder) -> builder
                    .rotationState(RotationState.ALL)
                    .abilities(PartAbility.PARALLEL_HATCH)
                    .modelProperty(IS_FORMED, false)
                    .modelProperty(GTMachineModelProperties.RECIPE_LOGIC_STATUS, RecipeLogic.Status.IDLE)
                    .model(createWorkableTieredHullMachineModel(
                            AstroCore.id("block/machines/hatches/parallel_hatch_mk" + (tier - 4)))
                            .andThen((ctx, prov, model) -> {
                                model.addReplaceableTextures("bottom", "top", "side");
                            }))
                    .tooltips(Component.translatable("astrogreg.machine.parallel_hatch_mk" + tier + ".tooltip"),
                            Component.translatable("gtceu.part_sharing.disabled"))
                    .register(),
            UHV);

    public static final MachineDefinition ROUNDS_HATCH = REGISTRATE
            .machine("rounds_hatch", RoundsHatch::new)
            .langValue("§7Rounds Access Hatch")
            .tier(LV)
            .rotationState(RotationState.ALL)
            .abilities(AstroPartAbility.ROUNDS_INPUT)
            .modelProperty(IS_FORMED, false)
            .tooltips(Component.translatable("astrogreg.machine.rounds_hatch.tooltip.0"),
                    Component.translatable("astrogreg.machine.rounds_hatch.tooltip.1"),
                    Component.translatable("gtceu.part_sharing.disabled"))
            .overlayTieredHullModel(AstroCore.id("block/machine/part/rounds_hatch"))
            .register();

    public static void init() {}
}
