package xyz.iwolfking.vhapi.api.datagen;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import iskallia.vault.config.Config;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.HashCache;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.ForgeConfigSpec;
import org.jetbrains.annotations.Nullable;
import xyz.iwolfking.vhapi.api.LoaderRegistry;
import xyz.iwolfking.vhapi.api.data.core.ConfigData;
import xyz.iwolfking.vhapi.api.datagen.lib.IPatchableProvider;
import xyz.iwolfking.vhapi.api.datagen.lib.VaultConfigBuilder;
import xyz.iwolfking.vhapi.api.lib.core.conditions.ConfigLoadCondition;
import xyz.iwolfking.vhapi.api.patches.ConfigPatch;
import xyz.iwolfking.vhapi.api.patches.ConfigPatches;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

public abstract class AbstractVaultConfigDataProvider<B extends VaultConfigBuilder<?>> implements DataProvider {
    private static final String CONDITIONS_KEY = "vhapi:conditions";

    private final DataGenerator generator;
    public final String modid;
    private final Gson gson = ConfigData.CONFIG_LOADER_GSON;
    protected final Map<String, Config> configMap = new LinkedHashMap<>();
    protected final Map<String, Map.Entry<String, Config>> extendedConfigMap = new LinkedHashMap<>();

    private final Map<String, List<JsonObject>> configJsonConditions = new LinkedHashMap<>();
    private final Map<String, List<JsonObject>> patchJsonConditions = new LinkedHashMap<>();

    private final Map<String, ConfigLoadCondition> patchRuntimeConditions = new LinkedHashMap<>();

    private final String configPath;
    private final Supplier<B> builderFactory;
    protected final Map<String, ConfigPatch> patchMap = new LinkedHashMap<>();

    protected AbstractVaultConfigDataProvider(DataGenerator generator, String modid, String configPath, Supplier<B> builderFactory) {
        this.generator = generator;
        this.modid = modid;
        this.configPath = configPath;
        this.builderFactory = builderFactory;
    }

    public void addConfig(String fileName, Config config) {
        configMap.put(fileName, config);
    }

    protected void addModLoadedCondition(String fileName, String modId) {
        addModLoadedCondition(fileName, modId, null);
    }

    protected void addModLoadedCondition(String fileName, String modId, @Nullable String versionRange) {
        JsonObject condObj = new JsonObject();
        condObj.addProperty("type", "mod_loaded");
        condObj.addProperty("modid", modId);
        if (versionRange != null && !versionRange.isBlank()) {
            condObj.addProperty("version", versionRange);
        }
        configJsonConditions.computeIfAbsent(stripJsonExtension(fileName), k -> new ArrayList<>()).add(condObj);
    }

    protected void addConfigFlagCondition(String fileName, String flagKey) {
        JsonObject condObj = new JsonObject();
        condObj.addProperty("type", "config_flag");
        condObj.addProperty("flag", flagKey);
        configJsonConditions
                .computeIfAbsent(stripJsonExtension(fileName), k -> new ArrayList<>())
                .add(condObj);
    }

    protected void addPatchModLoadedCondition(String fileName, String modId) {
        addPatchModLoadedCondition(fileName, modId, null);
    }

    protected void addPatchModLoadedCondition(String fileName, String modId, @Nullable String versionRange) {
        JsonObject condObj = new JsonObject();
        condObj.addProperty("type", "mod_loaded");
        condObj.addProperty("modid", modId);
        if (versionRange != null && !versionRange.isBlank()) {
            condObj.addProperty("version", versionRange);
        }
        patchJsonConditions.computeIfAbsent(normalizePatchKey(fileName), k -> new ArrayList<>()).add(condObj);
    }

    protected void addPatchCondition(String fileName, ConfigLoadCondition condition) {
        String key = normalizePatchKey(fileName);
        this.patchRuntimeConditions.merge(key, condition, ConfigLoadCondition::and);
    }

    protected void addPatchConfigFlagCondition(String fileName, ForgeConfigSpec.BooleanValue flag) {
        addPatchCondition(fileName, ConfigLoadCondition.configFlag(flag));
    }

    protected <C extends Config> void add(String fileName, Consumer<B> consumer) {
        B builder = this.builderFactory.get();
        consumer.accept(builder);

        C newConfig = (C) builder.build();

        if (this.configMap.containsKey(fileName)) {
            Config existingConfig = this.configMap.get(fileName);

            if (builder instanceof MergableBuilder) {
                MergableBuilder rawBuilder = (MergableBuilder) builder;

                rawBuilder.mergeInto(existingConfig, newConfig);
            } else {
                this.configMap.put(fileName, newConfig);
            }
        } else {
            this.configMap.put(fileName, newConfig);
        }
    }

    public abstract void registerConfigs();

    @Override
    public void run(HashCache cache) throws IOException {
        configMap.clear();
        extendedConfigMap.clear();
        configJsonConditions.clear();
        patchJsonConditions.clear();
        patchRuntimeConditions.clear();

        registerConfigs();

        if (this instanceof IPatchableProvider<?> patchable) {
            IPatchableProvider.PatchCollector collector = new IPatchableProvider.PatchCollector();
            patchable.registerPatches(collector);
            this.patchMap.putAll(collector.build());
        }

        configMap.forEach((s, t) -> {
            Path out = generator.getOutputFolder()
                    .resolve("data/" + modid + "/vault_configs/" + configPath + "/" + s + ".json");

            JsonElement json = gson.toJsonTree(t);
            List<JsonObject> conds = configJsonConditions.get(stripJsonExtension(s));
            if (conds != null && !conds.isEmpty() && json.isJsonObject()) {
                json = attachConditions(json.getAsJsonObject(), conds);
            }

            try {
                DataProvider.save(gson, cache, json, out);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });

        if (!patchMap.isEmpty()) {
            Map<String, ConfigPatch> dataRunPatches = new LinkedHashMap<>();
            patchMap.forEach((fileName, patch) -> {
                String targetKey = resolveTargetKey(fileName);
                String normalizedKey = normalizePatchKey(fileName);

                dataRunPatches.put(targetKey, patch);

                ConfigLoadCondition runtimeCond = patchRuntimeConditions.get(normalizedKey);
                if (runtimeCond != null) {
                    ConfigPatches.registerCondition(targetKey, runtimeCond);
                }

                Path patchOut = generator.getOutputFolder()
                        .resolve("data/" + modid + "/vault_configs/patches/" + targetKey);

                JsonElement patchJson = patch.toJson();
                List<JsonObject> conds = patchJsonConditions.get(normalizedKey);
                if (conds != null && !conds.isEmpty() && patchJson.isJsonObject()) {
                    patchJson = attachConditions(patchJson.getAsJsonObject(), conds);
                }

                try {
                    DataProvider.save(gson, cache, patchJson, patchOut);
                } catch (IOException e) {
                    throw new RuntimeException("Failed to save config patch: " + targetKey, e);
                }
            });

            ConfigPatches.useDataRunPatches(this.modid, dataRunPatches);
        }
    }

    public void addPatch(String fileName, ConfigPatch patch) {
        this.patchMap.put(fileName, patch);
    }

    protected void patch(String fileName, Consumer<IPatchableProvider.PatchBuilder> consumer) {
        IPatchableProvider.PatchBuilder builder = new IPatchableProvider.PatchBuilder();
        consumer.accept(builder);
        this.patchMap.put(fileName, builder.build());
    }

    private String resolveTargetKey(String fileName) {
        boolean rootPatch = fileName.startsWith("/");
        String cleanName = rootPatch ? fileName.substring(1) : fileName;
        String normalizedName = cleanName.endsWith(".json") ? cleanName : cleanName + ".json";

        return (rootPatch || cleanName.contains("/"))
                ? normalizedName
                : configPath + "/" + normalizedName;
    }

    private String normalizePatchKey(String fileName) {
        String clean = fileName.startsWith("/") ? fileName.substring(1) : fileName;
        String normalized = clean.endsWith(".json") ? clean : clean + ".json";
        return (fileName.startsWith("/") || clean.contains("/")) ? normalized : configPath + "/" + normalized;
    }

    private static String stripJsonExtension(String name) {
        return name.endsWith(".json") ? name.substring(0, name.length() - 5) : name;
    }

    private static JsonObject attachConditions(JsonObject original, List<JsonObject> newConditions) {
        JsonObject copy = original.deepCopy();
        JsonArray array = copy.has(CONDITIONS_KEY) && copy.get(CONDITIONS_KEY).isJsonArray()
                ? copy.getAsJsonArray(CONDITIONS_KEY)
                : new JsonArray();
        for (JsonObject cond : newConditions) {
            array.add(cond.deepCopy());
        }
        copy.add(CONDITIONS_KEY, array);
        return copy;
    }

    public interface Buildable<C extends Config> {
        C build();
    }

    public interface MergableBuilder<C extends Config> {
        void mergeInto(C existingConfig, C newConfig);
    }
}