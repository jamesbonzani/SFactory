package com.kingcast25.satisfactorycraft.network;

import com.kingcast25.satisfactorycraft.SatisfactoryCraft;
import com.kingcast25.satisfactorycraft.block.entity.multiblock.AbstractMultiblockControllerBE;
import com.kingcast25.satisfactorycraft.screen.multiblock.AbstractMachineMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Sent client → server when the player clicks a recipe in a machine's grid.
 * Acts on the machine whose menu the player has open, so it can't reach any other block.
 */
public record SelectRecipePayload(int index) implements CustomPacketPayload {

    public static final Type<SelectRecipePayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(SatisfactoryCraft.MODID, "select_recipe"));

    public static final StreamCodec<ByteBuf, SelectRecipePayload> CODEC =
            ByteBufCodecs.VAR_INT.map(SelectRecipePayload::new, SelectRecipePayload::index);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SelectRecipePayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            Player player = ctx.player();
            if (player.containerMenu instanceof AbstractMachineMenu menu && menu.stillValid(player)
                    && player.level().getBlockEntity(menu.blockPos) instanceof AbstractMultiblockControllerBE machine) {
                machine.pickRecipe(payload.index(), player);
            }
        });
    }
}
