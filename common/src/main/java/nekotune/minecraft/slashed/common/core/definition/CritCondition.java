package nekotune.minecraft.slashed.common.core.definition;

import javax.annotation.ParametersAreNonnullByDefault;

import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.slashed.common.core.extension.player.SlashedPlayer_;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

@ParametersAreNonnullByDefault
public final class CritCondition {

    public static final ResourceKey<Registry<CritCondition>> REGISTRY_KEY = ResourceKey.createRegistryKey(
            ResourceLocation.fromNamespaceAndPath(Slashed.MOD_ID, "crit_condition"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CritCondition> STREAM_CODEC = ByteBufCodecs
            .registry(REGISTRY_KEY);

    private final CritPredicate predicate;

    private CritCondition(final CritPredicate predicate) {
        this.predicate = predicate;
    }

    public boolean shouldCrit(final Player player, final Entity target) {
        return this.predicate.test(player, target);
    }

    @FunctionalInterface
    public static interface CritPredicate {

        public boolean test(final Player player, final Entity target);
    }

    public static final class Builder {

        private CritPredicate predicate = (player, target) -> true;
        private boolean standard = false;

        public Builder() {
        }

        /**
         * Runs standard checks for whether or not an attack should critically hit.
         * Standard checks are things like whether the player has the blindness effect,
         * whether the target is a LivingEntity, and whether the player has sufficient
         * attack power.
         * 
         * @return The builder instance
         */
        public Builder standard() {
            this.standard = true;
            return this;
        }

        /**
         * Adds a predicate to the crit condition.
         * 
         * @param predicate The predicate to test against when checking if an attack
         *                  should critically hit
         * @return The builder instance
         */
        public Builder condition(final CritPredicate predicate) {
            final CritPredicate compound = this.predicate;
            this.predicate = (player, target) -> predicate.test(player, target)
                    && compound.test(player, target);
            return this;
        }

        /**
         * @return Finalized crit condition
         */
        public CritCondition build() {
            final CritPredicate compound = this.predicate;
            final CritPredicate predicate = this.standard
                    ? (player, target) -> SlashedPlayer_.get(player).attackStrength() > 0.8f
                            && !player.hasEffect(MobEffects.BLINDNESS)
                            && target instanceof LivingEntity
                            && compound.test(player, target)
                    : this.predicate;
            return new CritCondition(predicate);
        }
    }
}
