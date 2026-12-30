package com.kingcast25.sfactory.world;

import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.init.ModItems;
import com.kingcast25.sfactory.recipe.Alternates;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * What the aliens take and give, from {@code data/<pack>/sfactory/alien_trade/}. A plain trade is always open, as many times as fit into the rocket.
 * A {@code contract} is offered now and then, to those who have its {@code advancement}, and is done once.
 */
public record AlienTrade(String name, List<Goods> wants, List<Goods> gives, Optional<Identifier> advancement, boolean contract) {

    public static final ResourceKey<Registry<AlienTrade>> KEY = ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath(SFactory.MODID, "alien_trade"));
    /** Slots of the rocket. */
    public static final int CARGO = 27;

    public record Goods(Holder<Item> item, int count) {
        private static final Codec<Goods> CODEC = RecordCodecBuilder.create(i -> i.group(
                BuiltInRegistries.ITEM.holderByNameCodec().fieldOf("item").forGetter(Goods::item),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("count", 1).forGetter(Goods::count)).apply(i, Goods::new));

        public ItemStack stack() { return new ItemStack(item); }

        private int slots(int times) { return Math.ceilDiv(times * count, item.value().getDefaultMaxStackSize()); }

        /** How many are in the rocket. */
        public int loaded(Container cargo) {
            int all = 0;
            for (int slot = 0; slot < CARGO; slot++) if (fits(cargo.getItem(slot))) all += cargo.getItem(slot).getCount();
            return all;
        }

        private boolean fits(ItemStack stack) { return stack.is(item) && stack.getComponentsPatch().isEmpty(); }
    }

    public static final Codec<AlienTrade> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.fieldOf("name").forGetter(AlienTrade::name),
            ExtraCodecs.nonEmptyList(Goods.CODEC.listOf()).fieldOf("wants").forGetter(AlienTrade::wants),
            ExtraCodecs.nonEmptyList(Goods.CODEC.listOf()).fieldOf("gives").forGetter(AlienTrade::gives),
            Identifier.CODEC.optionalFieldOf("advancement").forGetter(AlienTrade::advancement),
            Codec.BOOL.optionalFieldOf("contract", false).forGetter(AlienTrade::contract)).apply(i, AlienTrade::new));

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, SFactory.MODID);

    /** On the Overworld: whether anybody has launched a satellite, which everyone then sees in the night sky. */
    public static final Supplier<AttachmentType<Boolean>> SATELLITE = ATTACHMENTS.register("satellite",
            () -> AttachmentType.builder(() -> false).serialize(Codec.BOOL.fieldOf("launched")).sync(ByteBufCodecs.BOOL).build());

    public static Registry<AlienTrade> all(Level level) { return level.registryAccess().lookupOrThrow(KEY); }

    /** How many times it fits into one rocket. */
    public int most() {
        if (contract) return 1;
        int times = 1;
        while (slots(times + 1) <= CARGO) times++;
        return times;
    }

    private int slots(int times) { return wants.stream().mapToInt(goods -> goods.slots(times)).sum(); }

    /** Whether it has to fly more than once, which nobody could do. */
    public boolean isTooMuch() { return slots(1) > CARGO; }

    /** How many times what is in the rocket is enough for. */
    public int loaded(Container cargo) { return Math.min(most(), wants.stream().mapToInt(goods -> goods.loaded(cargo) / goods.count).min().orElse(0)); }

    /** Whether the rocket needs more of this. */
    public boolean takes(Container cargo, ItemStack stack) {
        return wants.stream().anyMatch(goods -> goods.fits(stack) && goods.loaded(cargo) < goods.count * most());
    }

    /** Takes what so many trades need out of the rocket. */
    public void take(Container cargo, int times) {
        for (Goods goods : wants) {
            int left = goods.count * times;
            for (int slot = 0; slot < CARGO && left > 0; slot++) if (goods.fits(cargo.getItem(slot))) left -= cargo.removeItem(slot, left).getCount();
        }
    }

    /** Whether this player can make what it asks for and has a use for what it gives. */
    boolean suits(ServerPlayer player) {
        if (gives.stream().anyMatch(goods -> goods.item.value() == ModItems.HARD_DRIVE.get())
                && Alternates.all(player.level()).stream().allMatch(recipe -> Alternates.learned(player, recipe))) return false;
        if (advancement.isEmpty()) return true;
        AdvancementHolder needed = player.level().getServer().getAdvancements().get(advancement.get());
        return needed != null && player.getAdvancements().getOrStartProgress(needed).isDone();
    }
}
