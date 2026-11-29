package xyz.iwolfking.vhapi.mixin.accessors;

import iskallia.vault.config.AntiquesConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = AntiquesConfig.Info.class, remap = false)
public interface AntiquesConfigInfoAccessor {

    @Accessor("name")
    void vhapi$setName(String name);

    @Accessor("subtext")
    void vhapi$setSubtext(String subtext);

    @Accessor("rewardDescription")
    void vhapi$setRewardDescription(String rewardDescription);

    @Accessor("requiredCount")
    void vhapi$setRequiredCount(int requiredCount);
}