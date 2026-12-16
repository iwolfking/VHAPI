package xyz.iwolfking.vhapi.mixin.accessors;

import iskallia.vault.antique.reward.AntiqueRewardItemList;
import iskallia.vault.core.util.WeightedList;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = AntiqueRewardItemList.class, remap = false)
public interface AntiqueRewardItemListAccessor {
    @Accessor("results")
    WeightedList<ItemStack> getResults();

    @Accessor("count")
    AntiqueRewardItemList.Range getCount();
}