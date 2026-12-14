package com.kingcast25.sfactory.block.entity.multiblock;

import com.kingcast25.sfactory.block.entity.Clock;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import com.kingcast25.sfactory.block.MachineFrameBlock;
import com.kingcast25.sfactory.block.MachineTier;
import com.kingcast25.sfactory.block.entity.Transfer;
import com.kingcast25.sfactory.recipe.MachineRecipe;
import com.kingcast25.sfactory.recipe.RecipeInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Prediction;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Base class for the crafting machines (Smelter, Constructor, Assembler, Foundry).
 *
 * Handles crafting, power, the selected recipe, saving, and taking the structure apart.
 * Slots: 0..inputs-1 are ingredients, the last slot is the output.
 * Subclasses supply the recipe type, input count, power draw and menu.
 */
public abstract class AbstractMultiblockControllerBE extends BlockEntity implements MenuProvider, Clock.Owner {

    private static final int MAX_ENERGY  = 2000;
    private static final int MAX_RECEIVE = 1000;

    /** Synced menu values. Energy and capacity stay last; the screens read them from the end. */
    public static final int DATA_COUNT = 7;

    public boolean formed = false;
    public List<BlockPos> structurePositions = new ArrayList<>();
    public MachineTier tier = MachineTier.BASIC;

    public final SimpleContainer inventory;
    public final SimpleEnergyHandler energyCap = new SimpleEnergyHandler(MAX_ENERGY, MAX_RECEIVE, 0) {
        @Override protected void onEnergyChanged(int previousAmount) { setChanged(); }
    };

    private final Clock clock = new Clock(this::setChanged);

    private final RecipeType<? extends MachineRecipe> recipeType;
    private final int inputs;
    private final int powerPerTick;

    private int progress    = 0;
    private int maxProgress = 200;
    /** Recipe picked by the player; null until one is needed. */
    private @Nullable Identifier selectedRecipe;

    private boolean disassembling = false;
    private boolean isChunkUnloading = false;

    public final ContainerData containerData = new ContainerData() {
        @Override public int get(int i) {
            return switch (i) {
                case 0 -> progress;
                case 1 -> maxProgress;
                case 2 -> selectedIndex();
                case 3 -> tank(false) == null ? 0 : tank(false).getAmountAsInt(0);
                case 4 -> tank(true) == null ? 0 : tank(true).getAmountAsInt(0);
                case 5 -> energyCap.getAmountAsInt();
                case 6 -> energyCap.getCapacityAsInt();
                default -> 0;
            };
        }
        @Override public void set(int i, int v) {} // the client menu keeps its own copy
        @Override public int getCount() { return DATA_COUNT; }
    };

    protected AbstractMultiblockControllerBE(BlockEntityType<?> type, BlockPos pos, BlockState state,
                                             RecipeType<? extends MachineRecipe> recipeType,
                                             int inputs, int powerPerTick) {
        super(type, pos, state);
        this.recipeType   = recipeType;
        this.inputs       = inputs;
        this.powerPerTick = powerPerTick;
        this.inventory = new SimpleContainer(inputs + 1) {
            @Override
            public void setChanged() {
                super.setChanged();
                AbstractMultiblockControllerBE.this.setChanged();
            }
            @Override
            public boolean canPlaceItem(int slot, ItemStack stack) {
                return slot < inputs && acceptsInput(slot, stack);
            }
        };
    }

    @Override
    public Clock clock() { return clock; }

    public int outputSlot() { return inputs; }

    public boolean isFormed() { return formed; }

    /** The tank behind the machine's fluid ports, if it has any. */
    public @Nullable FluidStacksResourceHandler tank(boolean output) { return null; }

    // -------------------------------------------------------------------------
    // Recipes
    // -------------------------------------------------------------------------

    /** All recipes for this machine, in the order the menu shows them. */
    protected List<? extends RecipeHolder<? extends MachineRecipe>> recipes() {
        return level instanceof ServerLevel server ? recipes(server, recipeType) : List.of();
    }

    private static <T extends MachineRecipe> List<RecipeHolder<T>> recipes(ServerLevel level, RecipeType<T> type) {
        return level.recipeAccess().recipeMap().byType(type).stream()
                .sorted(Comparator.comparing(r -> r.id().identifier().toString()))
                .toList();
    }

    /** The recipe to craft now, or null. Falls back to the first recipe if none is picked or it was removed. */
    public @Nullable MachineRecipe currentRecipe() {
        if (!(level instanceof ServerLevel server)) return null;
        if (selectedRecipe != null) {
            RecipeHolder<?> holder = server.recipeAccess().recipeMap()
                    .byKey(ResourceKey.create(Registries.RECIPE, selectedRecipe));
            if (holder != null && holder.value().getType() == recipeType) return (MachineRecipe) holder.value();
        }
        var all = recipes();
        if (all.isEmpty()) return null;
        selectedRecipe = all.getFirst().id().identifier();
        setChanged();
        return all.getFirst().value();
    }

    private int selectedIndex() {
        var all = recipes();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).id().identifier().equals(selectedRecipe)) return i;
        }
        return 0;
    }

    /** Switch to a recipe from the list, handing ingredients it can't use back to the player. */
    public void pickRecipe(int index, Player player) {
        var all = recipes();
        if (index < 0 || index >= all.size()) return;
        selectRecipe(all.get(index).id().identifier());
        for (int slot = 0; slot < inputs; slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (!stack.isEmpty() && !acceptsInput(slot, stack)) {
                player.getInventory().placeItemBackInInventory(inventory.removeItemNoUpdate(slot), Prediction.SERVER_ONLY);
            }
        }
    }

    /** The recipe picked in the menu; null for the Smelter, which picks its own. */
    public @Nullable Identifier getSelectedRecipe() { return selectedRecipe; }

    public void selectRecipe(Identifier id) {
        if (id.equals(selectedRecipe)) return;
        selectedRecipe = id;
        progress = 0;
        setChanged();
    }

    /** Whether this item is an ingredient for this slot. The client can't see recipes, so it lets the server decide. */
    protected boolean acceptsInput(int slot, ItemStack stack) {
        if (level == null || level.isClientSide()) return true;
        MachineRecipe recipe = currentRecipe();
        return recipe != null && slot < recipe.ingredients().size() && recipe.ingredients().get(slot).ingredient().test(stack);
    }

    // -------------------------------------------------------------------------
    // Server tick
    // -------------------------------------------------------------------------

    public static void serverTick(Level level, BlockPos pos, BlockState state, AbstractMultiblockControllerBE be) {
        if (!be.formed) return;
        Transfer.pullEnergy(level, pos, be.energyCap, MAX_RECEIVE);

        MachineRecipe recipe = be.currentRecipe();
        if (recipe == null || !be.hasIngredients(recipe)) {
            if (be.progress != 0) { be.progress = 0; be.setChanged(); }
            return;
        }
        be.maxProgress = be.craftTicks(recipe);

        int power = be.clock.power(be.powerPerTick * be.tier.power());
        if (!be.fits(recipe) || be.energyCap.getAmountAsInt() < power) return;

        be.energyCap.set(be.energyCap.getAmountAsInt() - power);
        be.progress += be.clock.work(1);
        if (be.progress >= be.maxProgress) {
            be.progress -= be.maxProgress;
            be.craft(recipe);
        }
        be.setChanged();
    }

    /** At normal speed. */
    private int craftTicks(MachineRecipe recipe) {
        return Math.max(1, (int) (recipe.duration() / tier.speed()));
    }

    /** What it makes now, at the speed it has now. */
    public @Nullable RecipeInfo making() {
        MachineRecipe recipe = currentRecipe();
        return recipe == null ? null : RecipeInfo.of(recipe, craftTicks(recipe)).atSpeed(clock.speed());
    }

    /** Why it stands still, or null if it runs. */
    public @Nullable String problem() {
        MachineRecipe recipe = currentRecipe();
        if (recipe == null) return null;
        if (!hasIngredients(recipe)) return "Waiting for ingredients";
        if (!fits(recipe)) return "No room for what it makes";
        return energyCap.getAmountAsInt() < clock.power(powerPerTick * tier.power()) ? "Not enough power" : null;
    }

    /** Whether there is room for what one craft makes. */
    protected boolean fits(MachineRecipe recipe) { return itemFits(recipe); }

    protected final boolean itemFits(MachineRecipe recipe) {
        if (recipe.result() == null) return true;
        ItemStack result = recipe.result().create(), output = inventory.getItem(outputSlot());
        return output.isEmpty() || (ItemStack.isSameItemSameComponents(output, result)
                && output.getCount() + result.getCount() <= output.getMaxStackSize());
    }

    /** Uses the ingredients and adds the result, as far as there is room for it. */
    protected void craft(MachineRecipe recipe) {
        for (int slot = 0; slot < recipe.ingredients().size(); slot++) inventory.removeItem(slot, recipe.ingredients().get(slot).count());
        if (recipe.result() == null || !itemFits(recipe)) return;
        ItemStack result = recipe.result().create();
        inventory.setItem(outputSlot(), result.copyWithCount(inventory.getItem(outputSlot()).getCount() + result.getCount()));
    }

    protected boolean hasIngredients(MachineRecipe recipe) {
        for (int slot = 0; slot < recipe.ingredients().size(); slot++) {
            if (!recipe.ingredients().get(slot).test(inventory.getItem(slot))) return false;
        }
        return true;
    }

    // -------------------------------------------------------------------------
    // Menu
    // -------------------------------------------------------------------------

    /** Block name plus tier, e.g. "Smelter Mk.1 - Steel". */
    @Override
    public Component getDisplayName() {
        return Component.empty().append(getBlockState().getBlock().getName()).append(" - " + tier.displayName());
    }

    public void openMenu(Player player) {
        player.openMenu(this, this::writeMenuData);
    }

    /** Read back by the client constructor of AbstractMachineMenu. */
    public void writeMenuData(RegistryFriendlyByteBuf buf) {
        List<RecipeInfo> infos = new ArrayList<>();
        for (var holder : recipes()) {
            MachineRecipe recipe = holder.value();
            infos.add(RecipeInfo.of(recipe, craftTicks(recipe)));
        }
        buf.writeBlockPos(worldPosition);
        RecipeInfo.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buf, infos);
    }

    // -------------------------------------------------------------------------
    // Lifecycle
    // -------------------------------------------------------------------------

    @Override
    public void onChunkUnloaded() {
        isChunkUnloading = true;
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level == null || level.isClientSide() || !formed || isChunkUnloading) return;
        disassemble(level);
    }

    // -------------------------------------------------------------------------
    // Disassembly
    // -------------------------------------------------------------------------

    public void disassemble(Level level) {
        if (disassembling) return;
        disassembling = true;

        formed = false;
        List<BlockPos> posToRemove = structurePositions;
        structurePositions = new ArrayList<>();
        setChanged();

        // Drop inventory contents
        SimpleContainer inv = inventory;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (!stack.isEmpty()) Block.popResource(level, worldPosition, stack);
        }
        inv.clearContent();
        clock.drop(level, worldPosition);

        // Drop and remove frame blocks — use the actual block's item to preserve tier
        for (BlockPos framePos : posToRemove) {
            if (level.getBlockState(framePos).getBlock() instanceof MachineFrameBlock) {
                Block.popResource(level, framePos, new ItemStack(level.getBlockState(framePos).getBlock().asItem()));
                level.setBlock(framePos, Blocks.AIR.defaultBlockState(), 3);
            }
        }

        // Drop controller block if it hasn't already been removed
        Block machine = getBlockState().getBlock();
        if (level.getBlockState(worldPosition).is(machine)) {
            Block.popResource(level, worldPosition, new ItemStack(machine));
            level.setBlock(worldPosition, Blocks.AIR.defaultBlockState(), 3);
        }
    }

    // -------------------------------------------------------------------------
    // NBT persistence
    // -------------------------------------------------------------------------

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putString("tier", tier.serialName());
        output.putInt("formed", formed ? 1 : 0);
        output.putInt("frame_count", structurePositions.size());
        for (int i = 0; i < structurePositions.size(); i++) {
            BlockPos p = structurePositions.get(i);
            output.putInt("fx" + i, p.getX());
            output.putInt("fy" + i, p.getY());
            output.putInt("fz" + i, p.getZ());
        }
        ContainerHelper.saveAllItems(output, inventory.getItems());
        output.putInt("progress", progress);
        if (selectedRecipe != null) output.putString("recipe", selectedRecipe.toString());
        energyCap.serialize(output);
        clock.save(output);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        tier = MachineTier.fromName(input.getStringOr("tier", "basic"));
        formed = input.getIntOr("formed", 0) != 0;
        int count = input.getIntOr("frame_count", 0);
        structurePositions = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            structurePositions.add(new BlockPos(
                    input.getIntOr("fx" + i, 0),
                    input.getIntOr("fy" + i, 0),
                    input.getIntOr("fz" + i, 0)
            ));
        }
        ContainerHelper.loadAllItems(input, inventory.getItems());
        progress = input.getIntOr("progress", 0);
        String recipe = input.getStringOr("recipe", "");
        selectedRecipe = recipe.isEmpty() ? null : Identifier.tryParse(recipe);
        energyCap.deserialize(input);
        clock.load(input);
    }
}
