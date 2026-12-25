package com.kingcast25.sfactory.world;

import com.kingcast25.sfactory.SFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.List;

/** Radioactive items hurt whoever carries them or is near them, on belts, in containers or on the ground. A full suit protects. */
public class Radiation {

    public static final TagKey<Item> RADIOACTIVE = tag("radioactive"), SUIT = tag("radiation_suit");
    public static final ResourceKey<DamageType> DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath(SFactory.MODID, "radiation"));
    /** In blocks. */
    public static final int RANGE = 6;
    /** Ticks between two hits. */
    private static final int PAUSE = 40;

    private static TagKey<Item> tag(String name) { return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(SFactory.MODID, name)); }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % PAUSE != 0 || player.isCreative() || player.isSpectator() || isProtected(player)) return;
        int most = most(player);
        if (most == 0) return;
        ServerLevel level = player.level();
        player.hurtServer(level, level.damageSources().source(DAMAGE), 2 + Math.min(4, most / 16));
        player.sendOverlayMessage(Component.literal("Radiation! Get away from the waste, or wear a full set of alclad armor"));
    }

    public static boolean isProtected(ServerPlayer player) {
        return List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET).stream().allMatch(slot -> player.getItemBySlot(slot).is(SUIT));
    }

    /** The largest amount in one place: on the player, in one block or in one stack on the ground. */
    private static int most(ServerPlayer player) {
        int most = count(player.getInventory());
        ServerLevel level = player.level();
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(RANGE))) most = Math.max(most, count(item.getItem()));
        BlockPos at = player.blockPosition();
        for (int x = SectionPos.blockToSectionCoord(at.getX() - RANGE); x <= SectionPos.blockToSectionCoord(at.getX() + RANGE); x++) {
            for (int z = SectionPos.blockToSectionCoord(at.getZ() - RANGE); z <= SectionPos.blockToSectionCoord(at.getZ() + RANGE); z++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(x, z);
                if (chunk == null) continue;
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    if (be instanceof Container container && be.getBlockPos().closerThan(at, RANGE)) most = Math.max(most, count(container));
                }
            }
        }
        return most;
    }

    private static int count(Container container) {
        int count = 0;
        for (int i = 0; i < container.getContainerSize(); i++) count += count(container.getItem(i));
        return count;
    }

    private static int count(ItemStack stack) { return stack.is(RADIOACTIVE) ? stack.getCount() : 0; }
}
