package com.kingcast25.satisfactorycraft.network;

import com.kingcast25.satisfactorycraft.SatisfactoryCraft;
import com.kingcast25.satisfactorycraft.block.entity.ConstructorBlockEntity;
import com.kingcast25.satisfactorycraft.init.ModRecipeTypes;
import com.kingcast25.satisfactorycraft.recipe.ConstructorRecipe;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Comparator;
import java.util.List;

/**
 * Sent client → server when the player clicks < or > in the Constructor recipe selector.
 * delta = +1 (next) or -1 (previous).
 */
public record SetConstructorRecipePayload(BlockPos pos, int delta) implements CustomPacketPayload {

    public static final Type<SetConstructorRecipePayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(SatisfactoryCraft.MODID, "set_constructor_recipe"));

    public static final StreamCodec<ByteBuf, SetConstructorRecipePayload> CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC, SetConstructorRecipePayload::pos,
                    ByteBufCodecs.INT,     SetConstructorRecipePayload::delta,
                    SetConstructorRecipePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SetConstructorRecipePayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player().level() instanceof ServerLevel serverLevel)) return;
            if (!(serverLevel.getBlockEntity(payload.pos()) instanceof ConstructorBlockEntity be)) return;

            List<RecipeHolder<ConstructorRecipe>> recipes = serverLevel.recipeAccess()
                    .recipeMap().byType(ModRecipeTypes.CONSTRUCTOR.get())
                    .stream()
                    .sorted(Comparator.comparing(r -> r.id().toString()))
                    .toList();

            if (recipes.isEmpty()) return;

            be.selectedRecipeIndex = Math.floorMod(be.selectedRecipeIndex + payload.delta(), recipes.size());
            be.setChanged();
        });
    }
}
