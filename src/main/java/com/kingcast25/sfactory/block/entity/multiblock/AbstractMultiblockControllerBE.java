package com.kingcast25.sfactory.block.entity.multiblock;

import com.kingcast25.sfactory.block.entity.Clock;
import com.kingcast25.sfactory.block.entity.PowerBuffer;
import com.kingcast25.sfactory.block.entity.Transfer;
import com.kingcast25.sfactory.recipe.Alternates;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.Comparator;
import java.util.List;

/**
 * Base class for the crafting machines (Smelter, Constructor, Assembler, Foundry).
 *
 * Handles crafting, power and the selected recipe; {@link MultiblockBE} does the rest.
 * Slots: 0..inputs-1 are ingredients, the last slot is the output.
 * Subclasses supply the recipe type, input count, power draw and menu.
 */
public abstract class AbstractMultiblockControllerBE extends MultiblockBE implements Clock.Owner {

    /** Synced menu values. Energy and capacity stay last; the screens read them from the end. */
    public static final int DATA_COUNT = 7;

    public final PowerBuffer energyCap = new PowerBuffer(this::setChanged);

    private final Clock clock = new Clock(this::setChanged);

    private final RecipeType<? extends MachineRecipe> recipeType;
    private final int inputs;
    private final int powerPerTick;

    private int progress    = 0;
    private int maxProgress = 200;
    /** Recipe picked by the player; null until one is needed. */
    private @Nullable Identifier selectedRecipe;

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
        super(type, pos, state, inputs + 1);
        this.recipeType   = recipeType;
        this.inputs       = inputs;
        this.powerPerTick = powerPerTick;
    }

    @Override
    protected boolean accepts(int slot, ItemStack stack) { return slot < inputs && acceptsInput(slot, stack); }

    @Override
    public SimpleEnergyHandler energy() { return energyCap; }

    @Override
    protected void dropExtras() { clock.drop(level, worldPosition); }

    @Override
    public Clock clock() { return clock; }

    @Override
    public int outputSlot() { return inputs; }

    // -------------------------------------------------------------------------
    // Recipes
    // -------------------------------------------------------------------------

    /** All recipes for this machine, in the order the menu shows them. */
    protected List<? extends RecipeHolder<? extends MachineRecipe>> recipes() {
        return level instanceof ServerLevel server ? recipes(server, recipeType) : List.of();
    }

    private static <T extends MachineRecipe> List<RecipeHolder<T>> recipes(ServerLevel level, RecipeType<T> type) {
        return level.recipeAccess().recipeMap().byType(type).stream()
                .sorted(Comparator.comparing((RecipeHolder<T> r) -> Alternates.is(r.id().identifier())).thenComparing(r -> r.id().identifier().toString()))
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
        if (index < 0 || index >= all.size() || !Alternates.canPick(player, all.get(index))) return;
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

    @Override
    protected void tick(BlockState state) {
        if (formed) running.tick(level, worldPosition, state, work());
    }

    /** Crafts for a tick if it can, and returns whether it did. */
    private boolean work() {
        int power = clock.power(powerPerTick * tier.power());
        energyCap.fit(power);
        Transfer.pullEnergy(level, worldPosition, energyCap);

        MachineRecipe recipe = currentRecipe();
        if (recipe == null || !hasIngredients(recipe)) {
            if (progress != 0) { progress = 0; setChanged(); }
            return false;
        }
        maxProgress = craftTicks(recipe);

        if (!fits(recipe) || energyCap.getAmountAsInt() < power) return false;

        energyCap.set(energyCap.getAmountAsInt() - power);
        progress += clock.work(1);
        if (progress >= maxProgress) {
            progress -= maxProgress;
            craft(recipe);
        }
        setChanged();
        return true;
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

    @Override
    public void openMenu(Player player) {
        player.openMenu(this, buf -> writeMenuData(buf, player));
    }

    /** Read back by the client constructor of AbstractMachineMenu. */
    public void writeMenuData(RegistryFriendlyByteBuf buf, Player player) {
        List<RecipeInfo> infos = new ArrayList<>();
        BitSet locked = new BitSet();
        for (var holder : recipes()) {
            MachineRecipe recipe = holder.value();
            if (!Alternates.canPick(player, holder)) locked.set(infos.size());
            infos.add(RecipeInfo.of(recipe, craftTicks(recipe)).named(holder.id().identifier()));
        }
        buf.writeBlockPos(worldPosition);
        RecipeInfo.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buf, infos);
        buf.writeBitSet(locked);
    }

    // -------------------------------------------------------------------------
    // NBT persistence
    // -------------------------------------------------------------------------

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("progress", progress);
        if (selectedRecipe != null) output.putString("recipe", selectedRecipe.toString());
        clock.save(output);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        progress = input.getIntOr("progress", 0);
        String recipe = input.getStringOr("recipe", "");
        selectedRecipe = recipe.isEmpty() ? null : Identifier.tryParse(recipe);
        clock.load(input);
    }
}
