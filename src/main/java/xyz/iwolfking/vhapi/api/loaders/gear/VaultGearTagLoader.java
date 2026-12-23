package xyz.iwolfking.vhapi.api.loaders.gear;

import iskallia.vault.config.gear.VaultGearTagConfig;
import iskallia.vault.init.ModConfigs;
import net.minecraft.resources.ResourceLocation;
import xyz.iwolfking.vhapi.api.events.VaultConfigEvent;
import xyz.iwolfking.vhapi.api.loaders.lib.core.VaultConfigProcessor;
import xyz.iwolfking.vhapi.mixin.accessors.VaultGearTagConfigAccessor;

import java.util.Map;

import static xyz.iwolfking.vhapi.api.datagen.AbstractVaultGearTagProvider.Builder.mergeTagGroups;

public class VaultGearTagLoader extends VaultConfigProcessor<VaultGearTagConfig> {
    public VaultGearTagLoader() {
        super(new VaultGearTagConfig(), "gear/gear_tags");;
    }

    @Override
    public void afterConfigsLoad(VaultConfigEvent.End event) {
        var allTags = ((VaultGearTagConfigAccessor)ModConfigs.VAULT_GEAR_TAG_CONFIG).getAllTags();
        for(ResourceLocation key : this.CUSTOM_CONFIGS.keySet()) {
            VaultGearTagConfig config = CUSTOM_CONFIGS.get(key);
            for(Map.Entry<String, VaultGearTagConfig.ModTagGroup> entry : ((VaultGearTagConfigAccessor)config).getAllTags().entrySet()) {
                var existing = allTags.get(entry.getKey());
                if(existing != null) {
                    mergeTagGroups(existing, entry.getValue());
                } else {
                    allTags.put(entry.getKey(), entry.getValue());
                }
            }
        }
        super.afterConfigsLoad(event);
    }
}
