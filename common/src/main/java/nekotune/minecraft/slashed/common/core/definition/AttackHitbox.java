package nekotune.minecraft.slashed.common.core.definition;

import java.util.Comparator;
import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import nekotune.minecraft.slashed.common.core.util.OrientedBox;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Represents the hitbox of an attack.
 * 
 * @param offsetBlocks     The offset, in blocks, to move the hitbox from the
 *                         attacker
 * @param widthBlocks      The width of the hitbox, in blocks
 * @param heightBlocks     The height of the hitbox, in blocks
 * @param depthMultiplier  The depth of the hitbox as a proportion of the
 *                         attacker's entity interaction range attribute
 * @param addedDepthBlocks The depth of the hitbox, in blocks, to add to the
 *                         depth calculated from the attacker's entity
 *                         interaction range
 * @param overridesHitscan Whether the hitscan result that vanilla uses should
 *                         be ignored in favor of this hitbox
 */
public record AttackHitbox(
        Vec3 offsetBlocks,
        float widthBlocks,
        float heightBlocks,
        float depthMultiplier,
        float addedDepthBlocks,
        boolean overridesHitscan) {

    public static final Codec<AttackHitbox> CODEC = RecordCodecBuilder.create(i -> i.group(
            Vec3.CODEC.optionalFieldOf("offset_blocks", Vec3.ZERO)
                    .forGetter(AttackHitbox::offsetBlocks),
            Codec.FLOAT.fieldOf("width_blocks")
                    .forGetter(AttackHitbox::widthBlocks),
            Codec.FLOAT.fieldOf("height_blocks")
                    .forGetter(AttackHitbox::heightBlocks),
            Codec.FLOAT.fieldOf("depth_multiplier")
                    .forGetter(AttackHitbox::depthMultiplier),
            Codec.FLOAT.optionalFieldOf("added_depth_blocks", 0f)
                    .forGetter(AttackHitbox::addedDepthBlocks),
            Codec.BOOL.optionalFieldOf("overrides_hitscan", false)
                    .forGetter(AttackHitbox::overridesHitscan))
            .apply(i, AttackHitbox::new));

    /**
     * Gets the depth of the hitbox for the given attacker.
     * 
     * @param attacker The attacker to calculate the hitbox depth for
     * @return The depth of the hitbox, in blocks
     * @implNote Calculates the depth based on the attacker's entity interaction
     *           range attribute
     */
    public double getDepth(final LivingEntity attacker) {
        return attacker.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE)
                * this.depthMultiplier() + this.addedDepthBlocks();
    }

    /**
     * Finds all entities that are within the hitbox of the attack.
     * 
     * @param attacker    The attacker to simulate the hitbox for
     * @param partialTick Time offset in partial ticks
     * @return Collection of entities which are within the hitbox of the attack,
     *         sorted by distance to the attacker
     * @implNote Uses joml to perform an oriented bounding box intersection test
     */
    public List<Entity> findTargets(final LivingEntity attacker, final float partialTick) {
        final OrientedBox box = this.getBox(attacker, partialTick);
        final Vec3 eye = attacker.getEyePosition(partialTick);
        final double size = box.half().length() * 2D;
        return attacker.level().getEntities(attacker, AABB.ofSize(box.center(), size, size, size),
                e -> !e.isSpectator() && e.isPickable()
                        && !e.isPassengerOfSameVehicle(attacker)
                        && box.intersects(e.getBoundingBox())
                        && attacker.hasLineOfSight(e))
                .stream()
                .sorted(Comparator.comparingDouble(e -> e.getBoundingBox().distanceToSqr(eye)))
                .toList();
    }

    /**
     * Gets the oriented box representing this hitbox in world space for the given
     * attacker.
     * 
     * @param attacker    The attacker to get the box for
     * @param partialTick Time offset in partial ticks
     * @return Oriented box representing this hitbox in world space
     * @implNote Uses joml to create the oriented bounding box
     */
    public OrientedBox getBox(final LivingEntity attacker, final float partialTick) {
        final double yaw = Math.toRadians(attacker.getViewYRot(partialTick));
        final Vec3 forward = attacker.getViewVector(partialTick);
        final Vec3 right = new Vec3(-Math.cos(yaw), 0D, -Math.sin(yaw));
        final Vec3 up = right.cross(forward);
        final Vec3 half = new Vec3(this.widthBlocks() / 2D, this.heightBlocks() / 2D, this.getDepth(attacker) / 2D);
        final Vec3 center = attacker.getEyePosition(partialTick)
                .add(right.scale(this.offsetBlocks().x))
                .add(up.scale(this.offsetBlocks().y))
                .add(forward.scale(this.offsetBlocks().z + half.z));
        return new OrientedBox(center, right, up, forward, half);
    }
}