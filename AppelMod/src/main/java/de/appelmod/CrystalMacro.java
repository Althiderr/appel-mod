package de.appelmod;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;

import java.util.List;

/** Hit -> Gegner fliegt -> Crystal setzen und zünden -> Pause -> nächster Crystal, bis die eingestellte Anzahl erreicht ist. */
final class CrystalMacro {
    private enum Step { IDLE, WAIT_AIR, PLACE, EXPLODE, PAUSE }

    private static final int TIMEOUT = 20;
    private static final double MAX_CRYSTAL_DISTANCE = 4.0;

    private Step step = Step.IDLE;
    private LivingEntity target;
    private BlockPos base;
    private int oldSlot;
    private int age;
    private int crystalsDone;
    private boolean obsidianPlaced;

    boolean isRunning() {
        return step != Step.IDLE;
    }

    void reset() {
        step = Step.IDLE;
        target = null;
    }

    void stop(Minecraft mc) {
        if (isRunning()) {
            mc.player.getInventory().setSelectedSlot(oldSlot);
            reset();
        }
    }

    void start(Minecraft mc) {
        if (!(mc.hitResult instanceof EntityHitResult hit) || !(hit.getEntity() instanceof LivingEntity living)) {
            AppelModClient.message(mc, "Schau auf einen Gegner.");
            return;
        }
        if (Actions.hotbarSlot(mc, Items.END_CRYSTAL) < 0) {
            AppelModClient.message(mc, "Keine End-Crystals in der Hotbar.");
            return;
        }
        target = living;
        oldSlot = mc.player.getInventory().getSelectedSlot();
        crystalsDone = 0;
        obsidianPlaced = false;
        Actions.attack(mc, target);
        next(Step.WAIT_AIR);
    }

    void tick(Minecraft mc) {
        if (step == Step.IDLE) {
            return;
        }
        age++;
        if (target.isRemoved() || !target.isAlive()) {
            stop(mc);
            return;
        }
        if (step != Step.PAUSE && age > TIMEOUT) {
            AppelModClient.message(mc, "Crystal-Pop abgebrochen: kein passender Platz oder Gegner zu weit weg.");
            stop(mc);
            return;
        }
        switch (step) {
            case WAIT_AIR -> {
                if (!target.onGround()) {
                    next(Step.PLACE);
                }
            }
            case PLACE -> place(mc);
            case EXPLODE -> explode(mc);
            case PAUSE -> {
                if (age >= AppelModClient.config.popDelay) {
                    next(Step.PLACE);
                }
            }
            default -> {
            }
        }
    }

    private void place(Minecraft mc) {
        base = findBase(mc, false);
        if (base != null) {
            if (Actions.select(mc, Items.END_CRYSTAL)) {
                Actions.use(mc, Actions.top(base));
                next(Step.EXPLODE);
            } else {
                stop(mc);
            }
            return;
        }
        // Kein Obsidian in der Nähe: einmal selbst welches setzen.
        if (!obsidianPlaced) {
            BlockPos ground = findBase(mc, true);
            if (ground != null && Actions.select(mc, Items.OBSIDIAN)) {
                Actions.use(mc, Actions.top(ground));
                obsidianPlaced = true;
            }
        }
    }

    private void explode(Minecraft mc) {
        List<Entity> crystals = mc.level.getEntities((Entity) null, new AABB(base.above()).inflate(0.5),
                e -> e.getType() == EntityType.END_CRYSTAL);
        for (Entity crystal : crystals) {
            if (Actions.canReach(mc, crystal)) {
                Actions.attack(mc, crystal);
                crystalsDone++;
                if (crystalsDone >= AppelModClient.config.pops) {
                    stop(mc);
                } else {
                    next(Step.PAUSE);
                }
                return;
            }
        }
    }

    /**
     * Sucht den Block, der dem Gegner am nächsten ist.
     * forObsidian = false: Obsidian/Bedrock für einen Crystal.
     * forObsidian = true: normaler Boden, auf den Obsidian (und darauf ein Crystal) passt.
     */
    private BlockPos findBase(Minecraft mc, boolean forObsidian) {
        BlockPos center = target.blockPosition();
        BlockPos best = null;
        double bestDistance = MAX_CRYSTAL_DISTANCE * MAX_CRYSTAL_DISTANCE;
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-3, -4, -3), center.offset(3, 1, 3))) {
            BlockState state = mc.level.getBlockState(p);
            boolean baseOk = forObsidian
                    ? state.isFaceSturdy(mc.level, p, Direction.UP)
                    : state.is(Blocks.OBSIDIAN) || state.is(Blocks.BEDROCK);
            if (!baseOk || !Actions.canReachTop(mc, p)) {
                continue;
            }
            int height = forObsidian ? 3 : 2;
            boolean free = true;
            for (int i = 1; i <= height && free; i++) {
                free = mc.level.getBlockState(p.above(i)).isAir();
            }
            if (!free) {
                continue;
            }
            AABB space = new AABB(p.getX(), p.getY() + 1, p.getZ(),
                    p.getX() + 1, p.getY() + 1 + height, p.getZ() + 1);
            if (!mc.level.getEntities((Entity) null, space, e -> !e.isSpectator()).isEmpty()) {
                continue;
            }
            double distance = Actions.top(p).getLocation().distanceToSqr(target.position());
            if (distance < bestDistance) {
                bestDistance = distance;
                best = p.immutable();
            }
        }
        return best;
    }

    private void next(Step newStep) {
        step = newStep;
        age = 0;
    }
}
