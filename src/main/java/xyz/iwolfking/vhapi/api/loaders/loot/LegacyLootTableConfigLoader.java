package xyz.iwolfking.vhapi.api.loaders.loot;

import iskallia.vault.config.LegacyLootTablesConfig;
import iskallia.vault.init.ModConfigs;
import net.minecraft.resources.ResourceLocation;
import xyz.iwolfking.vhapi.api.events.VaultConfigEvent;
import xyz.iwolfking.vhapi.api.loaders.lib.core.VaultConfigProcessor;
import xyz.iwolfking.vhapi.mixin.accessors.LegacyLootTablesConfigAccessor;

import java.util.HashMap;
import java.util.Map;

public class LegacyLootTableConfigLoader extends VaultConfigProcessor<LegacyLootTablesConfig> {
    public LegacyLootTableConfigLoader() {
        super(new LegacyLootTablesConfig(), "legacy_loot_tables");
    }

    @Override
    public void afterConfigsLoad(VaultConfigEvent.End event) {
        for (ResourceLocation key : this.CUSTOM_CONFIGS.keySet()) {
            LegacyLootTablesConfig config = CUSTOM_CONFIGS.get(key);
            if (!key.getPath().contains("new")) {
                Map<Integer, LegacyLootTablesConfig.Level> overridesByLevel = new HashMap<>();
                for (LegacyLootTablesConfig.Level level : ((LegacyLootTablesConfigAccessor) config).getLevels()) {
                    overridesByLevel.put(level.getLevel(), level);
                }

                for (LegacyLootTablesConfig.Level targetLevel : ((LegacyLootTablesConfigAccessor) ModConfigs.LOOT_TABLES).getLevels()) {
                    LegacyLootTablesConfig.Level sourceLevel = overridesByLevel.get(targetLevel.getLevel());
                    if (sourceLevel != null) {
                        mergeLevel(targetLevel, sourceLevel);
                    }
                }
            } else {
                ((LegacyLootTablesConfigAccessor) ModConfigs.LOOT_TABLES).getLevels()
                        .addAll(((LegacyLootTablesConfigAccessor) config).getLevels());
            }
        }
        super.afterConfigsLoad(event);
    }

    private void mergeLevel(LegacyLootTablesConfig.Level target, LegacyLootTablesConfig.Level source) {
        if (source.COMPLETION_CRATE != null) {
            if (target.COMPLETION_CRATE == null) {
                target.COMPLETION_CRATE = new HashMap<>();
            }
            target.COMPLETION_CRATE.putAll(source.COMPLETION_CRATE);
        }

        if (source.ALTAR != null) {
            target.ALTAR = source.ALTAR;
        }
        if (source.GLADIATOR_CRATE != null) {
            target.GLADIATOR_CRATE = source.GLADIATOR_CRATE;
        }
        if (source.SCAVENGER_CRATE != null) {
            target.SCAVENGER_CRATE = source.SCAVENGER_CRATE;
        }
        if (source.CHAMPION != null) {
            target.CHAMPION = source.CHAMPION;
        }
        if (source.TREASURE_GOBLIN != null) {
            target.TREASURE_GOBLIN = source.TREASURE_GOBLIN;
        }
        if (source.BOUNTY_CRATE != null) {
            target.BOUNTY_CRATE = source.BOUNTY_CRATE;
        }
        if (source.ARTIFACT_CHANCE > 0.0F) {
            target.ARTIFACT_CHANCE = source.ARTIFACT_CHANCE;
        }
    }
}