package xyz.iwolfking.vhapi.mixin.accessors;

import iskallia.vault.antique.reward.AntiqueRewardSpecificGear;
import javax.annotation.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = AntiqueRewardSpecificGear.class, remap = false)
public interface AntiqueRewardSpecificGearAccessor {
    @Accessor("guaranteedModifier")
    @Nullable
    String getGuaranteedModifier();

    @Accessor("referenceType")
    @Nullable
    AntiqueRewardSpecificGear.ModifierReferenceType getReferenceType();

    @Accessor("operation")
    @Nullable
    AntiqueRewardSpecificGear.ModifierOperation getOperation();
}