package xyz.iwolfking.vhapi.mixin.accessors;

import iskallia.vault.antique.condition.AntiqueCondition;
import iskallia.vault.antique.reward.AntiqueReward;
import iskallia.vault.config.AntiquesConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = AntiquesConfig.Entry.class, remap = false)
public interface AntiquesConfigEntryAccessor {

    @Accessor("info")
    void vhapi$setInfo(AntiquesConfig.Info info);

    @Accessor("reward")
    void vhapi$setReward(AntiqueReward reward);

    @Accessor("condition")
    void vhapi$setCondition(AntiqueCondition condition);
}