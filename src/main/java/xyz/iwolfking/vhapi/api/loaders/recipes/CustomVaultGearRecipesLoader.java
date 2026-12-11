package xyz.iwolfking.vhapi.api.loaders.recipes;

import iskallia.vault.config.recipe.GearRecipesConfig;
import iskallia.vault.init.ModConfigs;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Item;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.server.ServerLifecycleHooks;
import xyz.iwolfking.vhapi.api.events.VaultConfigEvent;
import xyz.iwolfking.vhapi.api.loaders.lib.core.VaultConfigProcessor;
import xyz.iwolfking.vhapi.api.lib.core.processors.IRecipeSyncer;
import xyz.iwolfking.vhapi.mixin.accessors.ForgeRecipesConfigAccessor;

@Mod.EventBusSubscriber(modid = "vhapi", bus = Mod.EventBusSubscriber.Bus.FORGE)
public class CustomVaultGearRecipesLoader extends VaultConfigProcessor<GearRecipesConfig> implements IRecipeSyncer {
    public CustomVaultGearRecipesLoader() {
        super(new GearRecipesConfig(), "vault_recipes/gear");
    }

    @Override
    public void afterConfigsLoad(VaultConfigEvent.End event) {
        for (ResourceLocation key : this.CUSTOM_CONFIGS.keySet()) {
            GearRecipesConfig config = CUSTOM_CONFIGS.get(key);
            if (key.getPath().contains("overwrite")) {
                ModConfigs.GEAR_RECIPES = config;
            } else {
                ModConfigs.GEAR_RECIPES.getConfigRecipes().addAll(config.getConfigRecipes());
            }
        }

        rebuildGearInputCache();
        syncRecipes();
        super.afterConfigsLoad(event);
    }

    private static void rebuildGearInputCache() {
        if (ModConfigs.GEAR_RECIPES instanceof ForgeRecipesConfigAccessor accessor) {
            accessor.vhapi$invokeOnLoad(null);
            Set<Item> cache = accessor.vhapi$getInputItemCache();
            ModConfigs.GEAR_RECIPES.getConfigRecipes().forEach(recipe ->
                    recipe.makeRecipe().getInputs().forEach(inputStack -> {
                        if (!inputStack.isEmpty()) {
                            cache.add(inputStack.getItem());
                        }
                    })
            );
        }
    }

    public void syncRecipes() {
        MinecraftServer srv = ServerLifecycleHooks.getCurrentServer();
        if (srv != null) {
            srv.getPlayerList().getPlayers().forEach((player) -> {
                ModConfigs.GEAR_RECIPES.syncTo(ModConfigs.GEAR_RECIPES, player);
            });
        }
    }
}