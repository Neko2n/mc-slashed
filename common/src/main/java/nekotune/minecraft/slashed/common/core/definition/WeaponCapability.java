package nekotune.minecraft.slashed.common.core.definition;

import java.util.List;
import java.util.Locale;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;

import net.minecraft.util.StringRepresentable;

public enum WeaponCapability implements StringRepresentable {
    HEAVY_ATTACK,
    BLOCK,
    DISABLE_SHIELD,
    DUAL_WIELD,
    HEAT;

    public static final Codec<WeaponCapability> CODEC = StringRepresentable
            .fromEnum(WeaponCapability::values);

    public static final Codec<ImmutableSet<WeaponCapability>> SET_CODEC = CODEC.listOf()
            .xmap(Sets::immutableEnumSet, List::copyOf);

    @Override
    public String getSerializedName() {
        return this.name().toLowerCase(Locale.ROOT);
    }
}