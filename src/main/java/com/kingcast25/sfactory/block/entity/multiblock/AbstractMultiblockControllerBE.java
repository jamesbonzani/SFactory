package com.kingcast25.sfactory.block.entity.multiblock;

import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.fluids.FluidStack;
import com.kingcast25.sfactory.block.entity.Monitored;
import com.kingcast25.sfactory.block.entity.Running;
import com.kingcast25.sfactory.world.Overview;
import com.kingcast25.sfactory.block.entity.Clock;
import com.kingcast25.sfactory.block.entity.PowerBuffer;
import com.kingcast25.sfactory.block.entity.Transfer;
import com.kingcast25.sfactory.recipe.Alternates;
import com.kingcast25.sfactory.recipe.MachineRecipe;
import com.kingcast25.sfactory.recipe.RecipeInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Base class for the crafting machines (Smelter, Constructor, Assembler, Foundry).
 *
 * Handles crafting, power and the selected recipe; {@link MultiblockBE} does the rest.
 * Slots: 0..inputs-1 are ingredients, the last slot is the output.
 * Subclasses supply the recipe type, input count, power draw and menu.
 */
public abstract class AbstractMultiblockControllerBE extends MultiblockBE implements Clock.Owner, Monitored {

    /** Synced menu values. Energy and capacity stay last; the screens read them from the end. */
    public static final int DATA_COUNT = 7;

    public final PowerBuffer energyCap = new PowerBuffer(this::setChanged);

    private final Clock clock = new Clock(this::setChanged, amplifierSlots());

    private final RecipeType<? extends MachineRecipe> recipeType;
    private final int inputs;
    private final int powerPerTick;

    /** Parts of a tick at Basic speed that progress is counted in, so that every tier's speed is a whole number of them. */
    private static final int STEPS = 2;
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

    /** How many Umbrite Amplifiers it takes to make twice as much. Asked before the machine is complete. */
    protected int amplifierSlots() { return 1; }

    /** Parts of an item that amplifiers made so far, in amplifier slots, and of which item. */
    private int extra;
    private Item extraOf = Items.AIR;

    /** What one craft makes, which has to fit into the output. */
    protected final ItemStack made(MachineRecipe recipe) {
        ItemStack made = MachineRecipe.create(recipe.result());
        if (clock.amplifiers() > 0) made.setCount(Math.max(made.getCount(), Math.min(made.getCount() + extraParts(made) / clock.mostAmplifiers(), inventory.getMaxStackSize(made))));
        return made;
    }

    private int extraParts(ItemStack normal) { return (normal.is(extraOf) ? extra : 0) + normal.getCount() * clock.amplifiers(); }

    /** Puts what one craft makes into the output and keeps what is left of an item. */
    protected final void output(MachineRecipe recipe) {
        ItemStack made = made(recipe), normal = MachineRecipe.create(recipe.result());
        if (clock.amplifiers() > 0) {
            extra = extraParts(normal) % clock.mostAmplifiers();
            extraOf = normal.getItem();
        }
        inventory.setItem(outputSlot(), made.copyWithCount(inventory.getItem(outputSlot()).getCount() + made.getCount()));
    }

    @Override
    public int outputSlot() { return inputs; }

    // -------------------------------------------------------------------------
    // Recipes
    // -------------------------------------------------------------------------

    /** All recipes for this machine, in the order the menu shows them. */
    protected List<? extends RecipeHolder<? extends MachineRecipe>> recipes() {
        return level instanceof ServerLevel server ? recipes(server, recipeType) : List.of();
    }

    /** The sorted recipes of each type, until the recipes are reloaded. */
    private static final Map<RecipeType<?>, List<?>> SORTED = new HashMap<>();
    private static @Nullable RecipeMap sortedFor;

    @SuppressWarnings("unchecked")
    private static <T extends MachineRecipe> List<RecipeHolder<T>> recipes(ServerLevel level, RecipeType<T> type) {
        RecipeMap now = level.recipeAccess().recipeMap();
        if (now != sortedFor) {
            SORTED.clear();
            sortedFor = now;
        }
        return (List<RecipeHolder<T>>) SORTED.computeIfAbsent(type, t -> now.byType(type).stream()
                .sorted(Comparator.comparing((RecipeHolder<T> r) -> Alternates.is(r.id().identifier())).thenComparing(r -> r.id().identifier().toString()))
                .toList());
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

    /** Crafts for a tick if it can, and returns what stops it if it can't. */
    private Running.@Nullable Stop work() {
        int power = clock.power(powerPerTick * tier.power());
        energyCap.fit(power);
        Transfer.pullEnergy(level, worldPosition, energyCap);

        MachineRecipe recipe = currentRecipe();
        Running.Stop stop = stop(recipe, power);
        if (recipe == null || stop == Running.Stop.INGREDIENTS) {
            if (progress != 0) { progress = 0; setChanged(); }
            return stop;
        }
        maxProgress = Math.max(1, recipe.duration() * STEPS);

        if (stop != null) return stop;

        energyCap.set(energyCap.getAmountAsInt() - power);
        progress += clock.work((int) (tier.speed() * STEPS));
        if (progress >= maxProgress) {
            progress %= maxProgress;
            craft(recipe);
        }
        setChanged();
        return null;
    }

    private Running.@Nullable Stop stop(@Nullable MachineRecipe recipe, int power) {
        if (isStopped()) return Running.Stop.REDSTONE;
        if (recipe == null) return Running.Stop.NOTHING_TO_DO;
        if (!hasIngredients(recipe)) return Running.Stop.INGREDIENTS;
        if (!fits(recipe)) return Running.Stop.NO_ROOM;
        return energyCap.getAmountAsInt() < power ? Running.Stop.NO_POWER : null;
    }

    /** At normal speed, not in whole ticks. */
    private double craftTicks(MachineRecipe recipe) {
        return Math.max(1, recipe.duration() / tier.speed());
    }

    /** What it makes now, at the speed it has now. */
    public @Nullable RecipeInfo making() {
        MachineRecipe recipe = currentRecipe();
        return recipe == null ? null : RecipeInfo.of(recipe, craftTicks(recipe)).atSpeed(clock.speed()).amplified(clock.boost());
    }

    /** Why it stands still, or null if it runs. */
    public @Nullable String problem() {
        Running.Stop stop = stop(currentRecipe(), mostPower());
        return stop == null ? null : stop.text;
    }

    @Override
    public int mostPower() { return clock.power(powerPerTick * tier.power()); }

    @Override
    public List<Overview.Flow> flows() {
        RecipeInfo making = making();
        if (making == null) return List.of();
        double crafts = 1200 / making.ticks(); // per minute
        List<Overview.Flow> flows = new ArrayList<>();
        if (making.result().isPresent()) flows.add(Overview.Flow.of(making.resultStack(), crafts * making.resultCount()));
        if (making.fluidResult().isPresent()) flows.add(making.fluidIsMain() ? 0 : flows.size(), Overview.Flow.of(making.fluidOut(), crafts * making.fluidOut().getAmount()));
        for (int slot = 0; slot < making.ingredients().size(); slot++) {
            var needed = making.ingredients().get(slot);
            ItemStack here = inventory.getItem(slot);
            flows.add(Overview.Flow.of(needed.ingredient().test(here) ? here : making.ingredientIcon(slot), -crafts * needed.count()));
        }
        if (making.fluidIngredient().isPresent()) {
            FluidStack here = tank(false).getResource(0).toStack(1);
            flows.add(Overview.Flow.of(making.fluidIngredient().get().ingredient().test(here) ? here : making.fluidIn(), -crafts * making.fluidIn().getAmount()));
        }
        return flows;
    }

    @Override
    protected int measure() {
        ItemStack output = inventory.getItem(outputSlot());
        FluidStacksResourceHandler tank = tank(true);
        double fluid = tank == null ? 0 : (double) tank.getAmountAsInt(0) / tank.getCapacityAsInt(0, FluidResource.EMPTY);
        return strength(Math.max(fluid, (double) output.getCount() / inventory.getMaxStackSize(output)));
    }

    /** Whether there is room for what one craft makes. */
    protected boolean fits(MachineRecipe recipe) { return itemFits(recipe); }

    protected final boolean itemFits(MachineRecipe recipe) {
        if (recipe.result() == null) return true;
        ItemStack result = made(recipe), output = inventory.getItem(outputSlot());
        return output.isEmpty() || (ItemStack.isSameItemSameComponents(output, result)
                && output.getCount() + result.getCount() <= inventory.getMaxStackSize(output));
    }

    /** Uses the ingredients and adds the result, as far as there is room for it. */
    protected void craft(MachineRecipe recipe) {
        for (int slot = 0; slot < recipe.ingredients().size(); slot++) inventory.removeItem(slot, recipe.ingredients().get(slot).count());
        if (recipe.result() == null || !itemFits(recipe)) return;
        output(recipe);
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

    /** Block name plus tier, e.g. "Smelter - Steel". */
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
        if (extra > 0) {
            output.putInt("extra", extra);
            output.store("extra_of", BuiltInRegistries.ITEM.byNameCodec(), extraOf);
        }
        if (selectedRecipe != null) output.putString("recipe", selectedRecipe.toString());
        clock.save(output);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        progress = input.getIntOr("progress", 0);
        extra = input.getIntOr("extra", 0);
        extraOf = input.read("extra_of", BuiltInRegistries.ITEM.byNameCodec()).orElse(Items.AIR);
        String recipe = input.getStringOr("recipe", "");
        selectedRecipe = recipe.isEmpty() ? null : Identifier.tryParse(recipe);
        clock.load(input);
    }
}
