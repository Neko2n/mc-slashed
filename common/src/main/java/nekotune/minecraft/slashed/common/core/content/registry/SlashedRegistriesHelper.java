package nekotune.minecraft.slashed.common.core.content.registry;

import nekotune.minecraft.slashed.common.core.content.registry.custom.SlashedCritConditions;
import nekotune.minecraft.slashed.common.core.definition.WeaponType;
import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.platform_api.api.Platform;

public interface SlashedRegistriesHelper {

    public static void createDynamicRegistries() {
        Platform.get().createDynamicRegistry(Slashed.MOD_ID, WeaponType.DYNAMIC_REGISTRY_KEY, WeaponType.DIRECT_CODEC);
    }

    public static void registerAll() {
        SlashedItems.ITEMS.register();
        SlashedSoundEvents.SOUND_EVENTS.register();
        SlashedParticleTypes.PARTICLE_TYPES.register();
        SlashedDestructionActions.DESTRUCTION_ACTIONS.register();
        SlashedCritConditions.CRIT_CONDITIONS.register();
    }
}
