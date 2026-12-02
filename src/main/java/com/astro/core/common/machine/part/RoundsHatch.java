package com.astro.core.common.machine.part;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.stack.MaterialStack;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.gui.UITemplate;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.feature.IMachineLife;
import com.gregtechceu.gtceu.api.machine.multiblock.part.TieredPartMachine;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableItemStackHandler;

import com.gregtechceu.gtceu.config.ConfigHolder;
import com.lowdragmc.lowdraglib.gui.modular.ModularUI;
import com.lowdragmc.lowdraglib.gui.texture.ItemStackTexture;
import com.lowdragmc.lowdraglib.gui.widget.ImageWidget;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.lowdragmc.lowdraglib.gui.widget.SlotWidget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.lowdragmc.lowdraglib.side.item.IItemTransfer;
import com.lowdragmc.lowdraglib.side.item.forge.ItemTransferHelperImpl;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.jetbrains.annotations.Nullable;

import java.text.DecimalFormat;
import java.util.*;

import static com.astro.core.common.data.materials.AstroMaterials.ELECTROLYTE;
import static com.gregtechceu.gtceu.api.GTValues.HV;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;

@SuppressWarnings("all")
public class RoundsHatch extends TieredPartMachine implements IMachineLife {

    public static final String FAIL_LANG_KEY = "astrogreg.rounds_hatch.fail";

    public static final int SLOTS = 16;
    public static final int REQUIRED_ROUNDS = 16;

    private static final Map<Material, Float> CONSUMPTION = new LinkedHashMap<>();
    static {
        CONSUMPTION.put(Iron, 0.60f);
        CONSUMPTION.put(CobaltBrass, 0.35f);
        CONSUMPTION.put(Ultimet, 0.20f);
        CONSUMPTION.put(TungstenCarbide, 0.20f);
        CONSUMPTION.put(Osmiridium, 0.10f);
        CONSUMPTION.put(Netherite, 0.10f);
        CONSUMPTION.put(HSSS, 0.05f);
        CONSUMPTION.put(Tritanium, 0.02f);
        CONSUMPTION.put(ELECTROLYTE, 0.0f);
    }

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            RoundsHatch.class, TieredPartMachine.MANAGED_FIELD_HOLDER);

    @Persisted
    public final NotifiableItemStackHandler inventory;

    public RoundsHatch(IMachineBlockEntity holder) {
        super(holder, HV);
        this.inventory = new NotifiableItemStackHandler(this, SLOTS, IO.NONE, IO.IN);
        this.inventory.setFilter(RoundsHatch::isRound);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    @Override
    public boolean canShared() {
        return false;
    }

    @Override
    public void onMachineRemoved() {
        clearInventory(inventory.storage);
    }

    public static Map<Material, Float> getConsumptionTable() {
        return Collections.unmodifiableMap(CONSUMPTION);
    }

    public static boolean isRound(ItemStack stack) {
        return !stack.isEmpty() && ChemicalHelper.getPrefix(stack.getItem()) == TagPrefix.round;
    }

    @Nullable
    public static Material getRoundMaterial(ItemStack stack) {
        if (!isRound(stack)) return null;
        MaterialStack ms = ChemicalHelper.getMaterialStack(stack.getItem());
        return (ms == null || ms.isEmpty()) ? null : ms.material();
    }

    public int getFirstRoundSlot() {
        for (int i = 0; i < inventory.getSlots(); i++) {
            if (!inventory.storage.getStackInSlot(i).isEmpty()) return i;
        }
        return -1;
    }

    @Nullable
    public Material getFirstRoundMaterial() {
        int slot = getFirstRoundSlot();
        return slot < 0 ? null : getRoundMaterial(inventory.storage.getStackInSlot(slot));
    }

    public int countRounds(Material material) {
        int total = 0;
        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack s = inventory.storage.getStackInSlot(i);
            if (!s.isEmpty() && getRoundMaterial(s) == material) total += s.getCount();
        }
        return total;
    }

    public boolean hasValidRounds() {
        Material m = getFirstRoundMaterial();
        if (m == null || !CONSUMPTION.containsKey(m)) return false;
        return countRounds(m) >= REQUIRED_ROUNDS;
    }

    public boolean rollConsume() {
        if (!hasValidRounds()) return false;
        Material m = getFirstRoundMaterial();
        float chance = CONSUMPTION.get(m);
        if (chance <= 0f) return false;
        var level = getLevel();
        if (level == null || level.getRandom().nextFloat() >= chance) return false;
        return !inventory.storage.extractItem(getFirstRoundSlot(), 1, false).isEmpty();
    }

    private static final int HELP_WRAP_WIDTH = 190;

    private static List<Component> buildHelpTooltip() {
        DecimalFormat fmt = new DecimalFormat("0.##");

        List<Component> chances = new ArrayList<>();
        chances.add(Component.translatable("astrogreg.rounds_hatch.help.header")
                .withStyle(ChatFormatting.YELLOW));
        for (Map.Entry<Material, Float> e : CONSUMPTION.entrySet()) {
            chances.add(Component.translatable("astrogreg.rounds_hatch.help.entry",
                            e.getKey().getLocalizedName(),
                            Component.literal(fmt.format(e.getValue() * 100.0) + "%").withStyle(ChatFormatting.WHITE))
                    .withStyle(ChatFormatting.GRAY));
        }

        List<Component> rules = new ArrayList<>();
        rules.add(Component.translatable("astrogreg.rounds_hatch.help.rule.0", REQUIRED_ROUNDS)
                .withStyle(ChatFormatting.GRAY));
        rules.add(Component.translatable("astrogreg.rounds_hatch.help.rule.1")
                .withStyle(ChatFormatting.GRAY));

        boolean client = FMLEnvironment.dist == Dist.CLIENT;
        List<Component> out = new ArrayList<>(client ? ClientWrap.wrap(chances, HELP_WRAP_WIDTH) : chances);
        out.add(Component.empty());
        out.addAll(client ? ClientWrap.wrap(rules, HELP_WRAP_WIDTH) : rules);
        return out;
    }

    private static final class ClientWrap {

        static List<Component> wrap(List<Component> lines, int width) {
            var splitter = Minecraft.getInstance().font.getSplitter();
            List<Component> out = new ArrayList<>();
            for (Component line : lines) {
                for (FormattedText part : splitter.splitLines(line, width, Style.EMPTY)) {
                    MutableComponent piece = Component.empty();
                    part.visit((style, text) -> {
                        piece.append(Component.literal(text).setStyle(style));
                        return Optional.empty();
                    }, Style.EMPTY);
                    out.add(piece);
                }
            }
            return out;
        }
    }

    private static final class ClientText {

        static int width(String s) {
            return FMLEnvironment.dist == Dist.CLIENT ? ClientFont.width(s) : 0;
        }
    }

    private static final class ClientFont {

        static int width(String s) {
            return Minecraft.getInstance().font.width(s);
        }
    }

    @Override
    public ModularUI createUI(Player entityPlayer) {
        final int width = 172;
        final int panelH = 96;
        final int invH = 86;
        final int gridX = (width - 80) / 2;
        final int gridY = (panelH - 80) / 2;

        ModularUI ui = new ModularUI(width, panelH + invH, this, entityPlayer)
                .background(GuiTextures.BACKGROUND.copy()
                        .setColor(Long.decode(ConfigHolder.INSTANCE.client.defaultUIColor).intValue() | 0xFF000000));

        final int tabW = 150;
        final int tabX = (width - tabW) / 2;
        String title = Component.translatable("block.astrogreg.rounds_hatch").getString();
        int titleX = tabX + (tabW - ClientText.width(title)) / 2;

        ui.widget(new ImageWidget(tabX, -16, tabW, 17, GuiTextures.TITLE_BAR_BACKGROUND));
        ui.widget(new ImageWidget(tabX + 4, -13, 11, 11, new ItemStackTexture(getDefinition().asStack())));
        ui.widget(new LabelWidget(titleX, -12, title).setTextColor(0xFFC0C0C0));

        ui.widget(new ImageWidget(width + 4, 1, 20, 20, GuiTextures.INFO_ICON)
                .setHoverTooltips(buildHelpTooltip().toArray(Component[]::new)));

        IItemTransfer slotTransfer = ItemTransferHelperImpl.toItemTransfer(inventory.storage);
        WidgetGroup grid = new WidgetGroup(gridX, gridY, 80, 80);
        grid.setBackground(GuiTextures.BACKGROUND_INVERSE);
        int idx = 0;
        for (int y = 0; y < 4; y++) {
            for (int x = 0; x < 4; x++) {
                grid.addWidget(new SlotWidget(slotTransfer, idx++, 4 + x * 18, 4 + y * 18, true, true)
                        .setBackgroundTexture(GuiTextures.SLOT));
            }
        }
        ui.widget(grid);

        ui.widget(UITemplate.bindPlayerInventory(entityPlayer.getInventory(),
                GuiTextures.SLOT, (width - 162) / 2, panelH + 5, true));
        return ui;
    }
}