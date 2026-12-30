package de.appelmod;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Kleine Helfer für die Makros. */
final class Actions {
    private Actions() {
    }

    static int hotbarSlot(Minecraft mc, Item item) {
        Inventory inv = mc.player.getInventory();
        for (int i = 0; i < 9; i++) {
            if (inv.getItem(i).is(item)) {
                return i;
            }
        }
        return -1;
    }

    static boolean select(Minecraft mc, Item item) {
        int slot = hotbarSlot(mc, item);
        if (slot < 0) {
            return false;
        }
        mc.player.getInventory().setSelectedSlot(slot);
        return true;
    }

    static void use(Minecraft mc, BlockHitResult hit) {
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
        mc.player.swing(InteractionHand.MAIN_HAND);
    }

    static void attack(Minecraft mc, Entity target) {
        mc.gameMode.attack(mc.player, target);
        mc.player.swing(InteractionHand.MAIN_HAND);
    }

    static BlockHitResult top(BlockPos pos) {
        return new BlockHitResult(Vec3.atCenterOf(pos).add(0.0, 0.5, 0.0), Direction.UP, pos, false);
    }

    static boolean canReachTop(Minecraft mc, BlockPos pos) {
        double range = mc.player.blockInteractionRange();
        return mc.player.getEyePosition().distanceToSqr(top(pos).getLocation()) <= range * range;
    }

    static boolean canReach(Minecraft mc, Entity entity) {
        double range = mc.player.entityInteractionRange();
        return entity.getBoundingBox().distanceToSqr(mc.player.getEyePosition()) <= range * range;
    }
}
