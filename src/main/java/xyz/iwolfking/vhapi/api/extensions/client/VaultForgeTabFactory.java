package xyz.iwolfking.vhapi.api.extensions.client;

import iskallia.vault.client.gui.screen.canvas.CanvasBigSlot;
import iskallia.vault.config.recipe.ForgeRecipeType;
import iskallia.vault.container.VaultForgeContainer;
import net.minecraft.resources.ResourceLocation;
import xyz.iwolfking.vhapi.api.client.ui.ForgeRecipeGrid;
import xyz.iwolfking.vhapi.api.extensions.lib.IEnumFactory;

import java.util.HashMap;
import java.util.Map;

public class VaultForgeTabFactory implements IEnumFactory {
    public static final VaultForgeTabFactory INSTANCE = new VaultForgeTabFactory();
    private final Map<VaultForgeContainer.Tab, ForgeRecipeType> ASSOCIATED_TAB_RECIPES = new HashMap<>();
    private final Map<VaultForgeContainer.Tab, GridData> ASSOCIATED_RECIPE_GRIDS = new HashMap<>();

    private VaultForgeTabFactory() {
    }

    @Override
    public String getTargetEnumClassName() {
        return VaultForgeContainer.Tab.class.getName();
    }

    @SuppressWarnings("unchecked")
    public <E extends Enum<E>> E create(ResourceLocation id, Class<?>... switchUsers) {
        return (E) this.appendConstant(id, new Object[0], switchUsers);
    }

    public void associateTabWithRecipeType(VaultForgeContainer.Tab tab, ForgeRecipeType recipeType) {
        ASSOCIATED_TAB_RECIPES.put(tab, recipeType);
    }

    public void associateTabWithRecipeGrid(VaultForgeContainer.Tab tab, GridData data) {
        ASSOCIATED_RECIPE_GRIDS.put(tab, data);
    }

    public ForgeRecipeType getAssociatedRecipeType(VaultForgeContainer.Tab tab) {
        return ASSOCIATED_TAB_RECIPES.get(tab);
    }

    public VaultForgeContainer.Tab getAssociatedTab(ForgeRecipeType type) {
        Map.Entry<VaultForgeContainer.Tab, ForgeRecipeType> entry = ASSOCIATED_TAB_RECIPES.entrySet().stream().filter(tabForgeRecipeTypeEntry -> tabForgeRecipeTypeEntry.getValue().equals(type)).findFirst().orElse(null);
        if(entry == null) {
            return null;
        }

        return entry.getKey();
    }

    public Map<VaultForgeContainer.Tab, ForgeRecipeType> getAssociatedRecipes() {
        return new HashMap<>(ASSOCIATED_TAB_RECIPES);
    }

    public Map<VaultForgeContainer.Tab, GridData> getGridData() {
        return new HashMap<>(ASSOCIATED_RECIPE_GRIDS);
    }

    public record GridData(String tabTitle, String header, CanvasBigSlot.EmptyIcon emptyIcon ) {}
}