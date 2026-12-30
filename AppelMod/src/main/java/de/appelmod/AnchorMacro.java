package de.appelmod;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** Anchor setzen -> mit Glowstone aufladen -> zünden. */
final class AnchorMacro {
    private enum Step { IDLE, CHARGE, DETONATE }

    private static final int TIMEOUT = 20;

    private Step step = Step.IDLE;
    private BlockPos pos;
    private int oldSlot;
    private int wait;
    private int age;

    boolean isRunning() {
        return step != Step.IDLE;
    }

    void reset() {
        step = Step.IDLE;
    }

    void stop(Minecraft mc) {
        if (isRunning()) {
            mc.player.getInventory().setSelectedSlot(oldSlot);
            reset();
        }
    }

    void start(Minecraft mc) {
        if (mc.level.dimension() == Level.NETHER) {
            AppelModClient.message(mc, "Anchor explodieren im Nether nicht.");
            return;
        }
        if (mc.player.isShiftKeyDown()) {
            AppelModClient.message(mc, "Anchor-Makro geht nicht beim Schleichen.");
            return;
        }
        if (!(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
            AppelModClient.message(mc, "Schau auf einen Block.");
            return;
        }
        oldSlot = mc.player.getInventory().getSelectedSlot();
        BlockPos looked = hit.getBlockPos();
        BlockState state = mc.level.getBlockState(looked);
        if (state.is(Blocks.RESPAWN_ANCHOR)) {
            pos = looked;
        } else {
            if (Actions.hotbarSlot(mc, Items.GLOWSTONE) < 0 || !Actions.select(mc, Items.RESPAWN_ANCHOR)) {
                AppelModClient.message(mc, "Anchor und Glowstone müssen in der Hotbar sein.");
                return;
            }
            pos = state.canBeReplaced() ? looked : looked.relative(hit.getDirection());
            Actions.use(mc, hit);
        }
        next(Step.CHARGE);
    }

    void tick(Minecraft mc) {
        if (step == Step.IDLE) {
            return;
        }
        if (++age > TIMEOUT || mc.player.isShiftKeyDown()) {
            stop(mc);
            return;
        }
        if (wait-- > 0) {
            return;
        }
        BlockState state = mc.level.getBlockState(pos);
        if (!state.is(Blocks.RESPAWN_ANCHOR)) {
            return; // noch nicht gesetzt
        }
        int charge = state.getValue(RespawnAnchorBlock.CHARGE);
        if (step == Step.CHARGE) {
            if (charge == 0) {
                if (!Actions.select(mc, Items.GLOWSTONE)) {
                    AppelModClient.message(mc, "Kein Glowstone in der Hotbar.");
                    stop(mc);
                    return;
                }
                Actions.use(mc, Actions.top(pos));
            }
            next(Step.DETONATE);
        } else if (charge > 0) {
            mc.player.getInventory().setSelectedSlot(detonateSlot(mc));
            Actions.use(mc, Actions.top(pos));
            stop(mc);
        }
    }

    /** Mit Glowstone in der Hand würde weiter aufgeladen statt gezündet. */
    private int detonateSlot(Minecraft mc) {
        if (!mc.player.getInventory().getItem(oldSlot).is(Items.GLOWSTONE)) {
            return oldSlot;
        }
        for (int i = 0; i < 9; i++) {
            if (!mc.player.getInventory().getItem(i).is(Items.GLOWSTONE)) {
                return i;
            }
        }
        return oldSlot;
    }

    private void next(Step newStep) {
        step = newStep;
        wait = Math.max(0, AppelModClient.config.anchorDelay - 1);
        age = 0;
    }
}
