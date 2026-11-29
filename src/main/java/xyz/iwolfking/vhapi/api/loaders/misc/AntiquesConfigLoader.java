package xyz.iwolfking.vhapi.api.loaders.misc;

import iskallia.vault.config.AntiquesConfig;
import iskallia.vault.init.ModConfigs;
import net.minecraft.resources.ResourceLocation;
import xyz.iwolfking.vhapi.api.events.VaultConfigEvent;
import xyz.iwolfking.vhapi.api.loaders.lib.core.VaultConfigProcessor;
import xyz.iwolfking.vhapi.mixin.accessors.AntiquesConfigAccessor;

import java.util.HashMap;
import java.util.Map;

public class AntiquesConfigLoader extends VaultConfigProcessor<AntiquesConfig> {

    public AntiquesConfigLoader() {
        super(new AntiquesConfig(), "antiques");
    }

    @Override
    public void afterConfigsLoad(VaultConfigEvent.End event) {
        AntiquesConfig baseConfig = ModConfigs.ANTIQUES;
        if (baseConfig == null) {
            super.afterConfigsLoad(event);
            return;
        }

        AntiquesConfigAccessor baseAccessor = (AntiquesConfigAccessor) baseConfig;
        Map<ResourceLocation, AntiquesConfig.Entry> baseMap = baseAccessor.vhapi$getAntiques();
        if (baseMap == null) {
            baseMap = new HashMap<>();
            baseAccessor.vhapi$setAntiques(baseMap);
        }

        for (AntiquesConfig customConfig : this.CUSTOM_CONFIGS.values()) {
            Map<ResourceLocation, AntiquesConfig.Entry> customMap =
                    ((AntiquesConfigAccessor) customConfig).vhapi$getAntiques();
            if (customMap == null || customMap.isEmpty()) {
                continue;
            }

            for (Map.Entry<ResourceLocation, AntiquesConfig.Entry> entry : customMap.entrySet()) {
                ResourceLocation id = entry.getKey();
                AntiquesConfig.Entry customEntry = entry.getValue();
                if (id != null && customEntry != null) {
                    baseMap.put(id, customEntry);
                }
            }
        }

        super.afterConfigsLoad(event);
    }
}