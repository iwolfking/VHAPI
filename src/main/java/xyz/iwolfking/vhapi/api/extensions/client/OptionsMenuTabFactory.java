package xyz.iwolfking.vhapi.api.extensions.client;

import iskallia.vault.client.atlas.TextureAtlasRegion;
import net.minecraft.resources.ResourceLocation;
import xyz.iwolfking.vhapi.api.extensions.lib.IEnumFactory;

public class OptionsMenuTabFactory implements IEnumFactory {
    public static final OptionsMenuTabFactory INSTANCE = new OptionsMenuTabFactory();

    private static final String TAB_CLASS = "iskallia.vault.client.gui.screen.options.OptionsMenuTab";

    private OptionsMenuTabFactory() {
    }

    @Override
    public String getTargetEnumClassName() {
        return TAB_CLASS;
    }

    @Override
    public Object[] getFieldSpec() {
        return new Object[] {
                0, String.class,
                0, TextureAtlasRegion.class
        };
    }

    public <E extends Enum<E>> E create(
            ResourceLocation id,
            String displayName,
            TextureAtlasRegion icon,
            Class<?>... switchUsers
    ) {
        return appendConstant(id, new Object[] { displayName, icon }, switchUsers);
    }
}