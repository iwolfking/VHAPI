package xyz.iwolfking.vhapi.api.loaders.lib.core;

import com.google.gson.JsonElement;
import iskallia.vault.config.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import xyz.iwolfking.vhapi.api.LoaderRegistry;
import xyz.iwolfking.vhapi.api.events.VaultConfigEvent;
import xyz.iwolfking.vhapi.api.events.VaultGenConfigEvent;
import xyz.iwolfking.vhapi.api.lib.core.readers.CustomVaultConfigReader;
import xyz.iwolfking.vhapi.api.lib.core.processors.IConfigProcessor;
import xyz.iwolfking.vhapi.api.util.ResourceLocUtils;

import java.util.HashMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = "vhapi", bus = Mod.EventBusSubscriber.Bus.FORGE)
public abstract class VaultConfigProcessor<T extends Config> implements IConfigProcessor {
    private final T instance;
    public final String directory;
    public final Map<ResourceLocation, T> CUSTOM_CONFIGS = new HashMap<>();
    private final Map<ResourceLocation, T> MANUAL_CONFIGS = new HashMap<>();

    public VaultConfigProcessor(T instance, String directory) {
        this.instance = instance;
        this.directory = directory;
    }

    @Override
    public void afterConfigsLoad(VaultConfigEvent.End event) {

    }

    @Override
    public void afterGenConfigsRegistriesBuilt(VaultGenConfigEvent.RegistriesBuilt event) {

    }

    public void addManualConfig(ResourceLocation key, T config) {
        this.MANUAL_CONFIGS.put(key, config);
    }

    public void processMatchingConfigs() {
        this.CUSTOM_CONFIGS.clear();
        this.MANUAL_CONFIGS.forEach((key, config) -> {
            ResourceLocation fullId = ResourceLocation.fromNamespaceAndPath(
                    key.getNamespace(),
                    directory + "/" + key.getPath()
            );
            if (LoaderRegistry.VHAPI_DATA_LOADER.isConditionMet(fullId)
                    && !LoaderRegistry.VHAPI_DATA_LOADER.getIgnoredConfigs().contains(fullId)) {
                this.CUSTOM_CONFIGS.put(key, config);
            }
        });

        CustomVaultConfigReader<T> configReader = new CustomVaultConfigReader<>();
        for (Map.Entry<ResourceLocation, JsonElement> entry : LoaderRegistry.VHAPI_DATA_LOADER.JSON_DATA.entrySet()) {
            ResourceLocation key = entry.getKey();
            if (key.getPath().startsWith(directory)) {
                JsonElement element = entry.getValue();
                if (!LoaderRegistry.VHAPI_DATA_LOADER.shouldLoadConfig(key, element)) {
                    continue;
                }
                T config = configReader.readCustomConfig(key.getPath(), element, instance.getClass());
                if (config != null) {
                    CUSTOM_CONFIGS.put(
                            ResourceLocation.fromNamespaceAndPath(
                                    key.getNamespace(),
                                    ResourceLocUtils.removePrefixFromId(directory + "/", key).getPath()
                            ),
                            config
                    );
                }
            }
        }
    }
}