package xyz.iwolfking.vhapi.mixin.accessors;

import iskallia.vault.antique.reward.AntiqueRewardItemList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AntiqueRewardItemList.Range.class)
public interface AntiqueRewardItemListRangeAccessor {
    @Accessor("min")
    int getMin();

    @Accessor("max")
    int getMax();
}