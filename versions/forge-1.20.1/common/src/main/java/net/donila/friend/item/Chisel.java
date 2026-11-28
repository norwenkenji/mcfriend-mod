package net.donila.friend.item;


import net.donila.friend.instrument.Hooks;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class Chisel extends Item {
    public Chisel(Properties properties) {
        super(properties);
    }

    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
        ItemStack held = user.getItemInHand(hand);
        if (!world.isClientSide) {
            Hooks.debug().chiselToggle(user);
        }

        return InteractionResultHolder.success(held);
    }

    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (!context.getLevel().isClientSide && player != null) {
            if (player.isShiftKeyDown()) {
                Hooks.clientDebug().sliceDump(player, context.getClickedPos());
            } else {
                Hooks.debug().chiselToggle(player);
            }

            return InteractionResult.SUCCESS;
        } else {
            return InteractionResult.SUCCESS;
        }
    }
}
