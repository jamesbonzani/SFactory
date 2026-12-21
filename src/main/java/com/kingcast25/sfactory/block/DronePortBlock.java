package com.kingcast25.sfactory.block;

import com.kingcast25.sfactory.block.entity.DronePortBlockEntity;
import com.kingcast25.sfactory.world.Links;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** A link whose two ends trade items by drone. Using it opens its menu instead of saying where the other end is. */
public class DronePortBlock extends LinkBlock {

    public DronePortBlock(BlockBehaviour.Properties props) { super(props, DronePortBlockEntity::new); }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server && level.getBlockEntity(pos) instanceof DronePortBlockEntity port) {
            if (!Links.isKnown(server, pos)) Links.place(server, pos, this, player.getUUID()); // placed by something that isn't a player
            player.openMenu(port, buf -> {
                buf.writeUtf(port.partner());
                net.minecraft.network.codec.ByteBufCodecs.<io.netty.buffer.ByteBuf, BlockPos>list().apply(BlockPos.STREAM_CODEC).encode(buf, port.ports());
                net.minecraft.network.codec.ByteBufCodecs.<io.netty.buffer.ByteBuf, String>list().apply(net.minecraft.network.codec.ByteBufCodecs.STRING_UTF8)
                        .encode(buf, port.ports().stream().map(at -> DronePortBlockEntity.label(server, at)).toList());
            });
        }
        return InteractionResult.SUCCESS;
    }
}
