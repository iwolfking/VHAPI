package xyz.iwolfking.vhapi.api.patches;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.data.loading.DatagenModLoader;
import xyz.iwolfking.vhapi.VHAPI;
import xyz.iwolfking.vhapi.api.lib.core.conditions.ConfigLoadCondition;

import javax.annotation.Nullable;
import java.io.File;
import java.io.Reader;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

public final class ConfigPatches {
    public static final String DIRECTORY = "patches";
    private static final String CONFIG_ROOT = "config/the_vault/";
    private static final String JSON = ".json";
    private static Map<String, List<Entry>> loaded = Collections.emptyMap();
    private static final Map<String, List<Entry>> DATA_RUN = new TreeMap<>();
    private static final Map<String, ConfigLoadCondition> RUNTIME_CONDITIONS = new ConcurrentHashMap<>();

    private ConfigPatches() {
    }

    public record Entry(String namespace, ConfigPatch patch, ConfigLoadCondition condition) {
        public Entry(String namespace, ConfigPatch patch) {
            this(namespace, patch, ConfigLoadCondition.alwaysTrue());
        }

        public boolean isEnabled(String targetPath) {
            if (condition != null && !condition.test()) {
                return false;
            }
            ConfigLoadCondition runtimeCond = RUNTIME_CONDITIONS.get(normalize(targetPath));
            return runtimeCond == null || runtimeCond.test();
        }
    }

    public static void registerCondition(String patchPath, ConfigLoadCondition condition) {
        RUNTIME_CONDITIONS.merge(normalize(patchPath), condition, ConfigLoadCondition::and);
    }

    public static void clearConditions() {
        RUNTIME_CONDITIONS.clear();
    }

    public static void reload(Map<ResourceLocation, JsonElement> configs) {
        Map<String, List<Entry>> patches = new TreeMap<>();
        configs.forEach((id, json) -> {
            if (!id.getPath().startsWith(DIRECTORY + "/")) {
                return;
            }
            String path = normalize(id.getPath().substring(DIRECTORY.length() + 1) + JSON);
            try {
                JsonObject jsonObj = json.getAsJsonObject();
                ConfigLoadCondition condition = ConfigLoadCondition.fromJson(jsonObj);
                ConfigPatch patch = ConfigPatch.fromJson(jsonObj);
                patches.computeIfAbsent(path, p -> new ArrayList<>()).add(new Entry(id.getNamespace(), patch, condition));
            } catch (RuntimeException e) {
                VHAPI.LOGGER.error("Config patch {} could not be read; {} loads without it", id, path, e);
            }
        });
        patches.values().forEach(entries -> entries.sort(Comparator.comparing(Entry::namespace)));
        loaded = patches;
    }

    public static void useDataRunPatches(String namespace, Map<String, ConfigPatch> patches) {
        useDataRunPatches(namespace, patches, ConfigLoadCondition.alwaysTrue());
    }

    public static void useDataRunPatches(String namespace, Map<String, ConfigPatch> patches, ConfigLoadCondition condition) {
        patches.forEach((path, patch) -> {
            String normalized = normalize(path);
            List<Entry> entries = DATA_RUN.computeIfAbsent(normalized, p -> new ArrayList<>());
            entries.removeIf(entry -> entry.namespace().equals(namespace));
            entries.add(new Entry(namespace, patch, condition));
            entries.sort(Comparator.comparing(Entry::namespace));
        });
    }

    @Nullable
    public static String relativePath(File file) {
        return relativePath(file.getPath());
    }

    @Nullable
    public static String relativePath(String path) {
        String normalized = path.replace('\\', '/');
        int at = normalized.indexOf(CONFIG_ROOT);
        return at < 0 ? null : normalized.substring(at + CONFIG_ROOT.length());
    }

    public static List<Entry> find(@Nullable String path) {
        if (path == null) {
            return List.of();
        }
        String normalized = normalize(path);
        Map<String, List<Entry>> source = DatagenModLoader.isRunningDataGen() ? DATA_RUN : loaded;

        List<Entry> matches = source.get(normalized);
        if (matches == null || matches.isEmpty()) {
            int slash = normalized.lastIndexOf('/');
            if (slash >= 0) {
                matches = source.get(normalized.substring(slash + 1));
            }
        }
        if (matches == null || matches.isEmpty()) {
            return List.of();
        }

        return matches.stream().filter(entry -> entry.isEnabled(normalized)).toList();
    }

    @Nullable
    public static JsonElement created(String path) {
        List<Entry> entries = find(path);
        Entry creator = null;
        for (Entry entry : entries) {
            if (entry.patch().create() == null) {
                continue;
            }
            if (creator == null) {
                creator = entry;
            } else {
                VHAPI.LOGGER.error("Config patches from {} and {} both create {}; using {}", creator.namespace(), entry.namespace(), path, creator.namespace());
            }
        }
        return creator == null ? null : apply(path, entries, creator.patch().create());
    }

    public static JsonElement apply(String path, List<Entry> entries, JsonElement base) {
        JsonElement json = base;
        for (Entry entry : entries) {
            if (!entry.isEnabled(path)) {
                continue;
            }
            ConfigPatch patch = entry.patch();
            ConfigPatch.Result result = patch.apply(json);
            for (String failure : result.failures()) {
                VHAPI.LOGGER.error("Config patch {} for {} did not apply {}; the upstream value stays", entry.namespace(), path, failure);
            }
            VHAPI.LOGGER.debug("Applied config patch {} to {} ({} of {} ops)", entry.namespace(), path, patch.ops().size() - result.failures().size(), patch.ops().size());
            json = result.json();
        }
        return json;
    }

    public static Object deserializePatched(String path, List<Entry> entries, Reader reader, Function<Reader, Object> deserialize) {
        JsonElement base = JsonParser.parseReader(reader);
        JsonElement patched = apply(path, entries, base);
        try {
            return deserialize.apply(new StringReader(patched.toString()));
        } catch (RuntimeException e) {
            VHAPI.LOGGER.error("Config patches for {} produced a config the base mod cannot read; loading the unpatched file", path, e);
            return deserialize.apply(new StringReader(base.toString()));
        }
    }

    private static String normalize(String path) {
        String normalized = path.replace('\\', '/');
        while (normalized.startsWith("/")) {
            normalized = normalized.substring(1);
        }
        return normalized;
    }
}