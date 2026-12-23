package xyz.iwolfking.vhapi.api.datagen;

import iskallia.vault.config.gear.VaultGearTagConfig;
import net.minecraft.data.DataGenerator;
import xyz.iwolfking.vhapi.api.datagen.lib.VaultConfigBuilder;
import xyz.iwolfking.vhapi.mixin.accessors.VaultGearTagConfigAccessor;

import java.util.LinkedHashMap;
import java.util.Map;

public abstract class AbstractVaultGearTagProvider extends AbstractVaultConfigDataProvider<AbstractVaultGearTagProvider.Builder> {

    protected AbstractVaultGearTagProvider(DataGenerator generator, String modid) {
        super(generator, modid, "gear/gear_tags", Builder::new);
    }

    @Override
    public String getName() {
        return modid + " Gear Tag Provider";
    }

    public static class Builder extends VaultConfigBuilder<VaultGearTagConfig>{

        private Map<String, VaultGearTagConfig.ModTagGroup> tags = new LinkedHashMap<>();
        public Builder() {
            super(VaultGearTagConfig::new);
        }

        public Builder add(String tag, VaultGearTagConfig.ModTagGroup modTagGroup) {
            var existing = tags.get(tag);
            if (existing != null) {
                mergeTagGroups(existing, modTagGroup);
            } else  {
                tags.put(tag, modTagGroup);
            }
            return this;
        }


        @Override
        protected void configureConfig(VaultGearTagConfig config) {
            var allTags = ((VaultGearTagConfigAccessor)config).getAllTags();
            allTags.putAll(tags);
        }

        public static void mergeTagGroups(VaultGearTagConfig.ModTagGroup existing, VaultGearTagConfig.ModTagGroup newGroup) {
            for (var newTag : newGroup.getTags()) {
                if (!existing.getTags().contains(newTag)) {
                    existing.addTag(newTag);
                }
            };
            for (var newAffixType : newGroup.getAffixType()) {
                if (!existing.getAffixType().contains(newAffixType)) {
                    existing.getAffixType().add(newAffixType);
                }
            }
        }
    }
}
