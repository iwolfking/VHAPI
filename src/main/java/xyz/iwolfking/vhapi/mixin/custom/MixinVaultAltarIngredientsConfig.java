package xyz.iwolfking.vhapi.mixin.custom;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import iskallia.vault.altar.AltarInfusionRecipe;
import iskallia.vault.altar.RequiredItems;
import iskallia.vault.config.altar.VaultAltarIngredientsConfig;
import iskallia.vault.config.altar.entry.AltarIngredientEntry;
import iskallia.vault.research.ResearchTree;
import iskallia.vault.util.data.WeightedList;
import iskallia.vault.world.data.PlayerResearchesData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xyz.iwolfking.vhapi.api.util.ConditionalModUtils;
import xyz.iwolfking.vhapi.init.ModConfigs;

import java.util.*;

@Mixin(value = VaultAltarIngredientsConfig.class, remap = false)
public class MixinVaultAltarIngredientsConfig {

    @Unique
    private ServerPlayer vhapi$capturedPlayer;

    @WrapOperation(method = "rollEntry", at = @At(value = "INVOKE", target = "Ljava/util/Map;get(Ljava/lang/Object;)Ljava/lang/Object;"))
    private <V> V removeModded(Map<String, WeightedList<AltarIngredientEntry>> instance, Object o, Operation<WeightedList<AltarIngredientEntry>> original){
        WeightedList<AltarIngredientEntry> rv = original.call(instance,  o);

        var ingredientListCopy = new WeightedList<AltarIngredientEntry>();
        PlayerResearchesData researchData = PlayerResearchesData.get(vhapi$capturedPlayer.getLevel());
        ResearchTree playerResearchTree = researchData.getResearches(vhapi$capturedPlayer);
        for (var entry : rv) {
            if (entry.value != null) {
                List<ItemStack> itemsCopy = null;
                if (entry.value.items != null) {
                    itemsCopy = new ArrayList<>(entry.value.items);
                    itemsCopy.removeIf(is -> vhapi$shouldRemove(is, playerResearchTree));
                }
                var altarEntryCopy = new AltarIngredientEntry(itemsCopy, entry.value.amount.getMin(), entry.value.amount.getMax(), entry.value.scale);
                altarEntryCopy.tags = entry.value.tags;
                altarEntryCopy.exclude = entry.value.exclude;
                altarEntryCopy.amount = entry.value.amount;
                ingredientListCopy.add(altarEntryCopy, entry.weight);
            }
        }
        // TODO: filter tags?
        return (V) ingredientListCopy;
    }


    @Inject(method = "getIngredients(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/core/BlockPos;Liskallia/vault/altar/AltarInfusionRecipe;)Ljava/util/List;", at = @At("HEAD"))
    private void capturePlayer(ServerPlayer player, BlockPos pos, AltarInfusionRecipe previous, CallbackInfoReturnable<List<RequiredItems>> cir){
        vhapi$capturedPlayer = player;
    }

    @Inject(method = "getPlainIngredients", at = @At("HEAD"))
    private void capturePlayer(ServerPlayer player, AltarInfusionRecipe previous, CallbackInfoReturnable<List<RequiredItems>> cir){
        vhapi$capturedPlayer = player;
    }

    @Inject(method = "rerollLine", at = @At("HEAD"))
    private void capturePlayer(ServerPlayer player, RequiredItems line, AltarInfusionRecipe previous, CallbackInfoReturnable<Optional<RequiredItems>> cir){
        vhapi$capturedPlayer = player;
    }

    @Unique
    private static boolean vhapi$shouldRemove(ItemStack is, ResearchTree playerResearchTree) {
        return is == null || is.getItem().getRegistryName() == null || vhapi$isFromNonResearched(is.getItem().getRegistryName().getNamespace(), playerResearchTree);
    }
    @Unique
    private static boolean vhapi$isFromNonResearched(String itemNamespace, ResearchTree playerResearchTree) {
        if(!ConditionalModUtils.isModPresent(itemNamespace)) {
            return true;
        }
        if (ModConfigs.VAULTAR_RESEARCH_GATES.entries.containsKey(Objects.requireNonNull(itemNamespace))) {
            return !playerResearchTree.isResearched(ModConfigs.VAULTAR_RESEARCH_GATES.entries.get(itemNamespace));
        }
        return false;
    }
}
