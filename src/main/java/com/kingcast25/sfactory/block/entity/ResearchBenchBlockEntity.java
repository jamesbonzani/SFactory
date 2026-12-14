package com.kingcast25.sfactory.block.entity;

import com.kingcast25.sfactory.init.ModBlockEntities;
import com.kingcast25.sfactory.init.ModItems;
import com.kingcast25.sfactory.recipe.Alternates;
import com.kingcast25.sfactory.screen.ResearchBenchMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Util;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.ArrayList;
import java.util.List;

/**
 * Reads a Hard Drive, which takes power, and then offers alternate recipes of which the player picks one.
 * Taking the drive out and putting it back reads it again, with other choices.
 */
public class ResearchBenchBlockEntity extends BaseContainerBlockEntity {

    public static final int CHOICES = 3, TICKS = 1200;
    private static final int POWER = 100;

    private NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);
    private int progress;
    /** What the drive in the bench offers. Drawn when a player looks at it, because it depends on what they know. */
    private List<Identifier> choices = List.of();

    public final PowerBuffer energyCap = new PowerBuffer(this::setChanged);

    public ResearchBenchBlockEntity(BlockPos pos, BlockState state) { super(ModBlockEntities.RESEARCH_BENCH.get(), pos, state); }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ResearchBenchBlockEntity be) {
        be.energyCap.fit(POWER);
        Transfer.pullEnergy(level, pos, be.energyCap);
        if (be.isEmpty()) be.reset();
        else if (!be.isDone() && be.energyCap.getAmountAsInt() >= POWER) {
            be.energyCap.set(be.energyCap.getAmountAsInt() - POWER);
            be.progress++;
            be.setChanged();
        }
    }

    public int progress() { return progress; }

    public boolean isDone() { return progress >= TICKS && !isEmpty(); }

    public List<Identifier> choices() { return choices; }

    private void reset() {
        if (progress == 0) return;
        progress = 0;
        choices = List.of();
        setChanged();
    }

    /** Called while a player looks at the bench. Nothing is offered if they know every alternate recipe. */
    public void offer(ServerPlayer player) {
        if (!isDone() || !choices.isEmpty()) return;
        List<Identifier> unknown = new ArrayList<>();
        for (RecipeHolder<?> recipe : Alternates.all(player.level())) {
            if (!Alternates.learned(player, recipe)) unknown.add(recipe.id().identifier());
        }
        if (unknown.isEmpty()) return;
        Util.shuffle(unknown, player.getRandom());
        choices = List.copyOf(unknown.subList(0, Math.min(CHOICES, unknown.size())));
        setChanged();
    }

    /** Uses up the drive. False if this player can't learn it from this drive. */
    public boolean learn(ServerPlayer player, RecipeHolder<?> recipe) {
        if (!isDone() || !choices.contains(recipe.id().identifier()) || Alternates.learned(player, recipe)) return false;
        player.awardRecipes(List.of(recipe));
        removeItem(0, 1);
        reset();
        return true;
    }

    // ---------------------------------------------------------------- items

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) { return stack.is(ModItems.HARD_DRIVE.get()); }

    @Override
    public boolean canTakeItem(Container target, int slot, ItemStack stack) { return false; } // not by hoppers

    @Override
    public int getContainerSize() { return items.size(); }

    @Override
    protected NonNullList<ItemStack> getItems() { return items; }

    @Override
    protected void setItems(NonNullList<ItemStack> items) { this.items = items; }

    @Override
    protected Component getDefaultName() { return getBlockState().getBlock().getName(); }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory playerInv) { return new ResearchBenchMenu(id, playerInv, this); }

    /** Read back by the client constructor of the menu. */
    public void writeMenuData(RegistryFriendlyByteBuf buf, ServerLevel level) {
        buf.writeBlockPos(worldPosition);
        List<ResearchBenchMenu.Offer> offers = new ArrayList<>();
        for (RecipeHolder<?> recipe : Alternates.all(level)) offers.add(ResearchBenchMenu.Offer.of(recipe));
        ResearchBenchMenu.Offer.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buf, offers);
    }

    // ---------------------------------------------------------------- saving

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, items);
        energyCap.serialize(output);
        output.putInt("progress", progress);
        output.store("choices", Identifier.CODEC.listOf(), choices);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        items = NonNullList.withSize(1, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, items);
        energyCap.deserialize(input);
        progress = input.getIntOr("progress", 0);
        choices = input.read("choices", Identifier.CODEC.listOf()).orElse(List.of());
    }
}
