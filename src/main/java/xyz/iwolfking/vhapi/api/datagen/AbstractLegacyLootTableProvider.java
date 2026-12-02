package xyz.iwolfking.vhapi.api.datagen;

import iskallia.vault.config.LegacyLootTablesConfig;
import iskallia.vault.config.entry.LevelEntryList;
import net.minecraft.data.DataGenerator;
import xyz.iwolfking.vhapi.api.datagen.lib.VaultConfigBuilder;
import xyz.iwolfking.vhapi.mixin.accessors.LegacyLootTablesConfigAccessor;

import java.util.LinkedHashMap;
import java.util.Map;

public abstract class AbstractLegacyLootTableProvider extends AbstractVaultConfigDataProvider<AbstractLegacyLootTableProvider.Builder> {
    protected AbstractLegacyLootTableProvider(DataGenerator generator, String modid) {
        super(generator, modid, "legacy_loot_tables", Builder::new);
    }

    public abstract void registerConfigs();

    @Override
    public String getName() {
        return modid + " Legacy Loot Tables Data Provider";
    }

    public static class Builder extends VaultConfigBuilder<LegacyLootTablesConfig> {
        private final Map<Integer, LegacyLootTablesConfig.Level> levelsByMin = new LinkedHashMap<>();

        public Builder() {
            super(LegacyLootTablesConfig::new);
        }

        public LegacyLootTablesConfig.Level level(int minLevel) {
            return levelsByMin.computeIfAbsent(minLevel, lvl -> {
                LegacyLootTablesConfig.Level entry = new LegacyLootTablesConfig.Level(lvl);
                entry.COMPLETION_CRATE = new LinkedHashMap<>();
                return entry;
            });
        }

        public Builder addLevel(LegacyLootTablesConfig.Level level) {
            LegacyLootTablesConfig.Level existing = level(level.getLevel());
            if (level.COMPLETION_CRATE != null) {
                existing.COMPLETION_CRATE.putAll(level.COMPLETION_CRATE);
            }
            if (level.ALTAR != null) {
                existing.ALTAR = level.ALTAR;
            }
            if (level.GLADIATOR_CRATE != null) {
                existing.GLADIATOR_CRATE = level.GLADIATOR_CRATE;
            }
            if (level.SCAVENGER_CRATE != null) {
                existing.SCAVENGER_CRATE = level.SCAVENGER_CRATE;
            }
            if (level.CHAMPION != null) {
                existing.CHAMPION = level.CHAMPION;
            }
            if (level.TREASURE_GOBLIN != null) {
                existing.TREASURE_GOBLIN = level.TREASURE_GOBLIN;
            }
            if (level.BOUNTY_CRATE != null) {
                existing.BOUNTY_CRATE = level.BOUNTY_CRATE;
            }
            if (level.ARTIFACT_CHANCE > 0.0F) {
                existing.ARTIFACT_CHANCE = level.ARTIFACT_CHANCE;
            }
            return this;
        }

        public Builder addCompletionCrate(int minLevel, String objective, String crate) {
            level(minLevel).COMPLETION_CRATE.put(objective, crate);
            return this;
        }

        public Builder addCompletionCrates(int minLevel, Map<String, String> crates) {
            level(minLevel).COMPLETION_CRATE.putAll(crates);
            return this;
        }

        public Builder setAltar(int minLevel, String altar) {
            level(minLevel).ALTAR = altar;
            return this;
        }

        public Builder setGladiatorCrate(int minLevel, String gladiatorCrate) {
            level(minLevel).GLADIATOR_CRATE = gladiatorCrate;
            return this;
        }

        public Builder setScavengerCrate(int minLevel, String scavengerCrate) {
            level(minLevel).SCAVENGER_CRATE = scavengerCrate;
            return this;
        }

        public Builder setChampion(int minLevel, String champion) {
            level(minLevel).CHAMPION = champion;
            return this;
        }

        public Builder setTreasureGoblin(int minLevel, String treasureGoblin) {
            level(minLevel).TREASURE_GOBLIN = treasureGoblin;
            return this;
        }

        public Builder setBountyCrate(int minLevel, String bountyCrate) {
            level(minLevel).BOUNTY_CRATE = bountyCrate;
            return this;
        }

        public Builder setArtifactChance(int minLevel, float artifactChance) {
            level(minLevel).ARTIFACT_CHANCE = artifactChance;
            return this;
        }

        @Override
        protected void configureConfig(LegacyLootTablesConfig config) {
            LevelEntryList<LegacyLootTablesConfig.Level> targetLevels = ((LegacyLootTablesConfigAccessor) config).getLevels();
            targetLevels.addAll(levelsByMin.values());
        }
    }
}