package com.kingcast25.sfactory.item;

import com.kingcast25.sfactory.init.ModDataComponents;
import com.kingcast25.sfactory.world.Links;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;

/**
 * Changes which link ends belong together: click one end and then another of the same kind to link them, or sneak and click an end
 * to take it from its partner. Works only on the user's own ends.
 */
public class DimensionalWrenchItem extends Item {

    public DimensionalWrenchItem(Properties props) { super(props); }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        if (!(ctx.getLevel() instanceof ServerLevel level) || ctx.getPlayer() == null) return InteractionResult.SUCCESS;
        Player player = ctx.getPlayer();
        ItemStack stack = ctx.getItemInHand();
        BlockPos pos = ctx.getClickedPos();
        if (!Links.isKnown(level, pos) && Links.isKnown(level, pos.below())) pos = pos.below(); // the upper half of a Hypertube Gate
        UUID owner = Links.owner(level, pos);
        if (owner == null) return InteractionResult.PASS;
        if (!owner.equals(player.getUUID())) return say(player, "This belongs to someone else");
        GlobalPos here = GlobalPos.of(level.dimension(), pos), picked = stack.get(ModDataComponents.WRENCH_PICK.get());

        if (player.isShiftKeyDown()) {
            Links.unlink(level, pos);
            stack.remove(ModDataComponents.WRENCH_PICK.get());
            return say(player, "Unlinked. The next one of its kind you place links to it");
        }
        if (picked == null || picked.equals(here)) {
            if (picked != null) {
                stack.remove(ModDataComponents.WRENCH_PICK.get());
                return say(player, "Nothing picked");
            }
            stack.set(ModDataComponents.WRENCH_PICK.get(), here);
            return say(player, "Picked. Click another end of the same kind to link the two");
        }
        stack.remove(ModDataComponents.WRENCH_PICK.get());
        return say(player, Links.link(level, picked, here) ? "Linked to " + Links.describe(picked, level)
                : "Those two can not be linked. Only two ends of the same kind link");
    }

    private static InteractionResult say(Player player, String text) {
        player.sendOverlayMessage(Component.literal(text));
        return InteractionResult.SUCCESS;
    }
}
