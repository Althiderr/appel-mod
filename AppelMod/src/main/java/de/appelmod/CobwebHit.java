package de.appelmod;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Zielt man auf ein Spinnennetz, wird der Gegner dahinter getroffen. Echte Wände blocken weiter. */
public final class CobwebHit {
    private CobwebHit() {
    }

    public static void apply(Minecraft mc) {
        if (!AppelModClient.isActive() || !AppelModClient.config.hitThroughCobwebs
                || mc.player == null || mc.level == null
                || !(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK
                || !mc.level.getBlockState(hit.getBlockPos()).is(Blocks.COBWEB)) {
            return;
        }
        Entity player = mc.player;
        double range = mc.player.entityInteractionRange();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getViewVector(1.0F).scale(range);
        // Spinnennetze haben keine Kollision, feste Blöcke schon.
        HitResult wall = mc.level.clip(new ClipContext(eye, eye.add(look),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 end = wall.getLocation();
        AABB area = player.getBoundingBox().expandTowards(look).inflate(1.0);
        EntityHitResult entity = ProjectileUtil.getEntityHitResult(player, eye, end, area,
                e -> !e.isSpectator() && e.isPickable(), eye.distanceToSqr(end));
        if (entity != null) {
            mc.hitResult = entity;
        }
    }
}
