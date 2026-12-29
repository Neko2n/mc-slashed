package nekotune.minecraft.slashed.client.definition.model.animation;

import java.util.Optional;

import nekotune.minecraft.slashed.client.definition.ArmPoseAnimationsReloadListener;
import net.minecraft.resources.ResourceLocation;

public interface IArmPoseAnimationResource {

    public ResourceLocation animation();

    public default Optional<ArmPoseAnimation> lookup() {
        return Optional.ofNullable(ArmPoseAnimationsReloadListener.get(this.animation()));
    }
}
