package xyz.iwolfking.vhapi.api.extensions.client;

import iskallia.vault.client.atlas.TextureAtlasRegion;
import iskallia.vault.client.gui.screen.options.WorldRulesTab;
import iskallia.vault.container.VaultForgeContainer;
import net.minecraft.resources.ResourceLocation;
import xyz.iwolfking.vhapi.api.extensions.lib.IEnumFactory;

public class WorldRulesTabFactory implements IEnumFactory {
    public static final WorldRulesTabFactory INSTANCE = new WorldRulesTabFactory();

    private WorldRulesTabFactory() {
    }

    @Override
    public String getTargetEnumClassName() {
        return WorldRulesTab.class.getName();
    }

    @Override
    public Object[] getFieldSpec() {
        return new Object[]{0, String.class, 0, TextureAtlasRegion.class};
    }

    @SuppressWarnings("unchecked")
    public <E extends Enum<E>> E create(ResourceLocation id, String displayName, TextureAtlasRegion icon, Class<?>... switchUsers) {
        return (E) this.appendConstant(id, new Object[]{displayName, icon}, switchUsers);
    }
}