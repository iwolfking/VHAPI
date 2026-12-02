package xyz.iwolfking.vhapi.api.loaders.lib;

import com.google.gson.JsonElement;
import iskallia.vault.init.ModConfigs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import xyz.iwolfking.vhapi.VHAPI;
import xyz.iwolfking.vhapi.api.LoaderRegistry;
import xyz.iwolfking.vhapi.api.data.core.ConfigData;
import xyz.iwolfking.vhapi.api.lib.core.conditions.ConfigLoadCondition;
import xyz.iwolfking.vhapi.api.lib.core.processors.IConfigProcessor;
import xyz.iwolfking.vhapi.api.lib.core.processors.IPreProcessor;
import xyz.iwolfking.vhapi.api.util.vhapi.VHAPILoggerUtils;
import xyz.iwolfking.vhapi.config.VHAPIConfig;
import xyz.iwolfking.vhapi.networking.util.StringCompressor;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class VHAPIDataLoader extends SimpleJsonResourceReloadListener {
    private boolean isInitialized = false;
    public final Map<ResourceLocation, JsonElement> JSON_DATA = new HashMap<>();
    public final Map<ResourceLocation, JsonElement> MANUAL_JSON_DATA = new HashMap<>();
    public Map<ResourceLocation, byte[]> TEMPLATES = new HashMap<>();
    private final Set<ResourceLocation> CONFIGS_TO_IGNORE = new HashSet<>();
    private final Map<ResourceLocation, ConfigLoadCondition> CONFIG_CONDITIONS = new HashMap<>();

    public VHAPIDataLoader() {
        super(ConfigData.CONFIG_LOADER_GSON, "vault_configs");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> dataMap, ResourceManager resourceManager, ProfilerFiller profilerFiller) {
        profilerFiller.startTick();
        JSON_DATA.clear();
        mergeFilteredManualConfigs();
        dataMap.forEach((resourceLocation, jsonElement) -> {
            if (shouldLoadConfig(resourceLocation, jsonElement)) {
                JSON_DATA.put(resourceLocation, jsonElement);
            }
        });

        profilerFiller.push("process_vault_configs");

        gatherConfigsToProcessors();
        gatherGenConfigsToProcessors();

        profilerFiller.pop();

        profilerFiller.endTick();
        VHAPILoggerUtils.info("Finished processing " + dataMap.size() + " custom vault configs.");
    }

    public void addIgnoredConfig(ResourceLocation configLocation) {
        CONFIGS_TO_IGNORE.add(configLocation);
    }

    public Set<ResourceLocation> getIgnoredConfigs() {
        Set<ResourceLocation> locations = new HashSet<>(CONFIGS_TO_IGNORE);
        locations.addAll(VHAPIConfig.COMMON.getIgnoredConfigs());
        return locations;
    }

    public void addCondition(ResourceLocation configLocation, ConfigLoadCondition condition) {
        CONFIG_CONDITIONS.merge(configLocation, condition, ConfigLoadCondition::and);
    }

    public boolean isConditionMet(ResourceLocation id) {
        ConfigLoadCondition registered = CONFIG_CONDITIONS.get(id);
        return registered == null || registered.test();
    }

    public boolean shouldLoadConfig(ResourceLocation id, JsonElement element) {
        if (getIgnoredConfigs().contains(id)) {
            return false;
        }

        if (!isConditionMet(id)) {
            VHAPI.LOGGER.debug("Skipping config {} due to registered loader condition", id);
            return false;
        }

        if (element == null || !element.isJsonObject()) {
            return true;
        }

        boolean allowed = ConfigLoadCondition.fromJson(element.getAsJsonObject()).test();

        if (!allowed) {
            VHAPI.LOGGER.debug("Skipping config {} due to JSON conditions", id);
        }

        return allowed;
    }

    private void mergeFilteredManualConfigs() {
        MANUAL_JSON_DATA.forEach((id, element) -> {
            if (shouldLoadConfig(id, element)) {
                JSON_DATA.put(id, element);
            } else {
                JSON_DATA.remove(id);
            }
        });
    }

    public Map<ResourceLocation, byte[]> getCompressedConfigMap() {
        Map<ResourceLocation, byte[]> returnMap = new HashMap<>();
        mergeFilteredManualConfigs();
        for (ResourceLocation loc : JSON_DATA.keySet()) {
            JsonElement element = JSON_DATA.get(loc);
            if (!shouldLoadConfig(loc, element)) {
                continue;
            }
            returnMap.put(loc, StringCompressor.compress(element.toString()));
        }
        return returnMap;
    }

    public void gatherConfigsToProcessors() {
        long start = System.currentTimeMillis();
        if (!isInitialized) {
            isInitialized = true;
            LoaderRegistry.initProcessors();
        }

        mergeFilteredManualConfigs();
        for (int i = 0; i < LoaderRegistry.CONFIG_PROCESSORS.size(); i++) {
            IConfigProcessor configProcessor = LoaderRegistry.CONFIG_PROCESSORS.get(i);
            configProcessor.processMatchingConfigs();

            if (configProcessor instanceof IPreProcessor preConfigProcessor) {
                preConfigProcessor.preProcessStep();
            }
        }

        ModConfigs.register();
        long end = System.currentTimeMillis();
        VHAPI.LOGGER.debug("GCTP took {}ms", end - start);
    }

    public void gatherGenConfigsToProcessors() {
        long start = System.currentTimeMillis();
        if (!isInitialized) {
            isInitialized = true;
            LoaderRegistry.initProcessors();
        }

        mergeFilteredManualConfigs();
        for (int i = 0; i < LoaderRegistry.GEN_CONFIG_PROCESSORS.size(); i++) {
            IConfigProcessor configProcessor = LoaderRegistry.GEN_CONFIG_PROCESSORS.get(i);
            configProcessor.processMatchingConfigs();

            if (configProcessor instanceof IPreProcessor preConfigProcessor) {
                preConfigProcessor.preProcessStep();
            }
        }

        ModConfigs.registerGen();
        long end = System.currentTimeMillis();
        VHAPI.LOGGER.debug("GCTP GEN took {}ms", end - start);
    }
}