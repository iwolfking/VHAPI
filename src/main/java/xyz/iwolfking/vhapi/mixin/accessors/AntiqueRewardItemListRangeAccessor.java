package xyz.iwolfking.vhapi.mixin.accessors;

import iskallia.vault.antique.reward.AntiqueRewardItemList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = AntiqueRewardItemList.Range.class, remap = false)
public interface AntiqueRewardItemListRangeAccessor {
    @Accessor("min")
    int getMin();

    @Accessor("max")
    int getMax();
}