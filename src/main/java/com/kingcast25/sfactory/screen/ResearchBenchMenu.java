package com.kingcast25.sfactory.screen;

import com.kingcast25.sfactory.block.entity.ResearchBenchBlockEntity;
import com.kingcast25.sfactory.init.ModMenuTypes;
import com.kingcast25.sfactory.recipe.Alternates;
import com.kingcast25.sfactory.recipe.MachineRecipe;
import com.kingcast25.sfactory.recipe.RecipeInfo;
import com.kingcast25.sfactory.screen.multiblock.AbstractMachineMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ResearchBenchMenu extends AbstractContainerMenu {

    /** An alternate recipe and the language key of its machine. */
    public record Offer(RecipeInfo info, String machine) {
        public static final StreamCodec<RegistryFriendlyByteBuf, Offer> STREAM_CODEC = StreamCodec.composite(
                RecipeInfo.STREAM_CODEC, Offer::info, ByteBufCodecs.STRING_UTF8, Offer::machine, Offer::new);

        public static Offer of(RecipeHolder<?> holder) {
            MachineRecipe recipe = (MachineRecipe) holder.value();
            return new Offer(RecipeInfo.of(recipe, recipe.duration()).named(holder.id().identifier()),
                    BuiltInRegistries.RECIPE_TYPE.getKey(recipe.getType()).toLanguageKey("block"));
        }
    }

    /** Synced: progress, energy, capacity, then for each choice its place in {@link #offers}, or -1. {@link #KNOWN} is added if the player knows it. */
    private static final int ENERGY = 1, CAPACITY = 2, FIRST = 3, KNOWN = 10_000;

    private final BlockPos pos;
    private final Player player;
    private final ContainerData data = new SimpleContainerData(FIRST + ResearchBenchBlockEntity.CHOICES);
    private final @Nullable ResearchBenchBlockEntity bench;
    /** Every alternate recipe, in the same order on both sides. */
    private List<Offer> offers = List.of();
    private List<RecipeHolder<?>> recipes = List.of();

    /** Client side. */
    public ResearchBenchMenu(int id, Inventory playerInv, RegistryFriendlyByteBuf buf) {
        this(id, playerInv, buf.readBlockPos(), null, new SimpleContainer(1));
        offers = Offer.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(buf);
    }

    public ResearchBenchMenu(int id, Inventory playerInv, ResearchBenchBlockEntity bench) {
        this(id, playerInv, bench.getBlockPos(), bench, bench);
        if (player instanceof ServerPlayer server) recipes = Alternates.all(server.level());
        refresh();
    }

    private ResearchBenchMenu(int id, Inventory playerInv, BlockPos pos, @Nullable ResearchBenchBlockEntity bench, Container container) {
        super(ModMenuTypes.RESEARCH_BENCH_MENU.get(), id);
        this.pos = pos;
        this.player = playerInv.player;
        this.bench = bench;
        addSlot(new Slot(container, 0, 46, 34) {
            @Override public boolean mayPlace(ItemStack stack) { return container.canPlaceItem(0, stack); }
        });
        addStandardInventorySlots(playerInv, 8, 84);
        addDataSlots(data);
    }

    /** Server side: what this player should see now. */
    private void refresh() {
        if (bench == null || !(player instanceof ServerPlayer server)) return;
        bench.offer(server);
        data.set(0, bench.progress());
        data.set(ENERGY, bench.energyCap.getAmountAsInt());
        data.set(CAPACITY, bench.energyCap.getCapacityAsInt());
        for (int i = 0; i < ResearchBenchBlockEntity.CHOICES; i++) {
            int place = -1;
            for (int r = 0; r < recipes.size() && i < bench.choices().size(); r++) {
                if (recipes.get(r).id().identifier().equals(bench.choices().get(i))) place = Alternates.learned(server, recipes.get(r)) ? KNOWN + r : r;
            }
            data.set(FIRST + i, place);
        }
    }

    @Override
    public void broadcastChanges() {
        refresh();
        super.broadcastChanges();
    }

    public int progress() { return data.get(0); }
    public int energy()   { return data.get(ENERGY); }
    public int capacity() { return data.get(CAPACITY); }
    public boolean done() { return progress() >= ResearchBenchBlockEntity.TICKS; }

    /** Client side: choice 0 to 2, or null if there is none. */
    public @Nullable Offer choice(int i) {
        int place = data.get(FIRST + i);
        return place < 0 || place % KNOWN >= offers.size() ? null : offers.get(place % KNOWN);
    }

    public boolean isKnown(int i) { return data.get(FIRST + i) >= KNOWN; }

    /** The button's number is the choice. */
    @Override
    public boolean clickMenuButton(Player clicker, int choice) {
        if (bench == null || !(clicker instanceof ServerPlayer server) || choice < 0 || choice >= ResearchBenchBlockEntity.CHOICES) return false;
        int place = data.get(FIRST + choice);
        if (place < 0 || place >= recipes.size()) return false;
        RecipeHolder<?> recipe = recipes.get(place);
        if (!bench.learn(server, recipe)) return false;
        server.level().playSound(null, pos, SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 0.6f, 1.2f);
        server.sendSystemMessage(Component.literal("Learned ").append(Alternates.name(recipe.id().identifier()).copy().withStyle(ChatFormatting.LIGHT_PURPLE))
                .append(", a recipe for the ").append(Component.translatable(Offer.of(recipe).machine())));
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem(), before = stack.copy();
        if (!(index == 0 ? moveItemStackTo(stack, 1, slots.size(), true) : moveItemStackTo(stack, 0, 1, false))) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return before;
    }

    @Override
    public boolean stillValid(Player player) { return AbstractMachineMenu.isInReach(player, pos); }
}
