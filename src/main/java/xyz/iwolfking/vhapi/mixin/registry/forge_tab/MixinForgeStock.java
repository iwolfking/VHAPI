package xyz.iwolfking.vhapi.mixin.registry.forge_tab;

import iskallia.vault.config.recipe.ForgeRecipeType;
import iskallia.vault.container.VaultForgeContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xyz.iwolfking.vhapi.api.extensions.client.VaultForgeTabFactory;

@Mixin(targets = "iskallia.vault.client.gui.screen.block.forge.ForgeStock", remap = false)
public class MixinForgeStock {
    @Inject(method = "tabOf", at = @At("HEAD"), cancellable = true)
    private static void woldsVaults$mapWeavingTab(ForgeRecipeType type, CallbackInfoReturnable<VaultForgeContainer.Tab> cir) {
        VaultForgeContainer.Tab tab = VaultForgeTabFactory.INSTANCE.getAssociatedTab(type);
        if(tab != null) {
            cir.setReturnValue(tab);
        }
    }
}