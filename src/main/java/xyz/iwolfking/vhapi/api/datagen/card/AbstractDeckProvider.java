
package xyz.iwolfking.vhapi.api.datagen.card;

import iskallia.vault.config.card.CardDeckConfig;
import net.minecraft.data.DataGenerator;
import xyz.iwolfking.vhapi.api.datagen.AbstractVaultConfigDataProvider;
import xyz.iwolfking.vhapi.api.datagen.lib.VaultConfigBuilder;
import xyz.iwolfking.vhapi.mixin.accessors.CardDeckConfigAccessor;

import java.util.HashMap;
import java.util.Map;

public abstract class AbstractDeckProvider extends AbstractVaultConfigDataProvider<AbstractDeckProvider.Builder> {
    protected AbstractDeckProvider(DataGenerator generator, String modid) {
        super(generator, modid, "card/decks", Builder::new);
    }

    public abstract void registerConfigs();

    @Override
    public String getName() {
        return modid + " Card Decks Data Provider";
    }

    public static class Builder extends VaultConfigBuilder<CardDeckConfig> {
        Map<String, CardDeckConfig.Entry> entries = new HashMap<>();

        public Builder() {
            super(CardDeckConfig::new);
        }

        public Builder addEntry(String id, String model, String name) {
            CardDeckConfig.Entry entry = new CardDeckConfig.Entry(model, name);
            entries.put(id, entry);
            return this;
        }

        @Override
        protected void configureConfig(CardDeckConfig config) {
            ((CardDeckConfigAccessor)config).setValues(entries);
        }
    }
}
