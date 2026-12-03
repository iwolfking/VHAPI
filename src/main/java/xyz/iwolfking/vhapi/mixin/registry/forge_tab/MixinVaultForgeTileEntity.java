package xyz.iwolfking.vhapi.mixin.registry.forge_tab;

import iskallia.vault.block.entity.VaultForgeTileEntity;
import iskallia.vault.config.recipe.ForgeRecipeType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import xyz.iwolfking.vhapi.api.extensions.client.VaultForgeTabFactory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Mixin(value = VaultForgeTileEntity.class, remap = false)
public class MixinVaultForgeTileEntity {
    @ModifyArg(
            method = "<init>(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Liskallia/vault/block/entity/base/ForgeRecipeTileEntity;<init>(Lnet/minecraft/world/level/block/entity/BlockEntityType;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I[Liskallia/vault/config/recipe/ForgeRecipeType;)V"
            ),
            index = 4
    )
    private static ForgeRecipeType[] vhapi$addRegisteredForgeRecipeTypes(ForgeRecipeType[] supportedRecipeTypes) {
        List<ForgeRecipeType> existing = Arrays.asList(supportedRecipeTypes);
        List<ForgeRecipeType> additions = new ArrayList<>();

        for (ForgeRecipeType registeredType : VaultForgeTabFactory.INSTANCE.getAssociatedRecipes().values()) {
            if (!existing.contains(registeredType) && !additions.contains(registeredType)) {
                additions.add(registeredType);
            }
        }

        if (additions.isEmpty()) {
            return supportedRecipeTypes;
        }

        ForgeRecipeType[] expanded = Arrays.copyOf(supportedRecipeTypes, supportedRecipeTypes.length + additions.size());
        for (int i = 0; i < additions.size(); i++) {
            expanded[supportedRecipeTypes.length + i] = additions.get(i);
        }
        return expanded;
    }
}