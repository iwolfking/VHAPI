package xyz.iwolfking.vhapi.api.lib.core.conditions;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModList;
import org.apache.maven.artifact.versioning.ArtifactVersion;
import org.apache.maven.artifact.versioning.InvalidVersionSpecificationException;
import org.apache.maven.artifact.versioning.VersionRange;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

@FunctionalInterface
public interface ConfigLoadCondition {
    String CONDITIONS_KEY = "vhapi:conditions";

    boolean test();

    static ConfigLoadCondition alwaysTrue() {
        return () -> true;
    }

    static ConfigLoadCondition alwaysFalse() {
        return () -> false;
    }

    static ConfigLoadCondition configFlag(String key) {
        Objects.requireNonNull(key, "Config flag key cannot be null");
        return () -> ConfigFlagConditions.test(key);
    }

    static ConfigLoadCondition configFlag(ForgeConfigSpec.ConfigValue<Boolean> flag) {
        Objects.requireNonNull(flag, "Config flag cannot be null");
        return () -> {
            try {
                return Boolean.TRUE.equals(flag.get());
            } catch (IllegalStateException e) {
                return false;
            }
        };
    }

    static ConfigLoadCondition configFlag(Supplier<Boolean> supplier) {
        Objects.requireNonNull(supplier, "Config flag supplier cannot be null");
        return () -> {
            try {
                return Boolean.TRUE.equals(supplier.get());
            } catch (IllegalStateException e) {
                return false;
            }
        };
    }

    static ConfigLoadCondition modLoaded(String modId, @Nullable String versionRangeSpec) {
        Objects.requireNonNull(modId, "modId cannot be null");
        return () -> isModLoadedWithRange(modId, versionRangeSpec);
    }

    static ConfigLoadCondition modNotLoaded(String modId, @Nullable String versionRangeSpec) {
        Objects.requireNonNull(modId, "modId cannot be null");
        return () -> !isModLoadedWithRange(modId, versionRangeSpec);
    }

    default ConfigLoadCondition and(ConfigLoadCondition other) {
        Objects.requireNonNull(other);
        return () -> this.test() && other.test();
    }

    default ConfigLoadCondition or(ConfigLoadCondition other) {
        Objects.requireNonNull(other);
        return () -> this.test() || other.test();
    }

    default ConfigLoadCondition negate() {
        return () -> !this.test();
    }

    static ConfigLoadCondition fromJson(JsonObject json) {
        if (json == null) {
            return alwaysTrue();
        }

        if (!json.has(CONDITIONS_KEY)) {
            return alwaysTrue();
        }

        JsonElement conditionsEl = json.get(CONDITIONS_KEY);
        if (conditionsEl == null || conditionsEl.isJsonNull()) {
            return alwaysTrue();
        }

        if (conditionsEl.isJsonArray()) {
            ConfigLoadCondition combined = alwaysTrue();
            for (JsonElement element : conditionsEl.getAsJsonArray()) {
                if (element == null || !element.isJsonObject()) {
                    return alwaysFalse();
                }
                combined = combined.and(parseSingleCondition(element.getAsJsonObject()));
            }
            return combined;
        }

        if (conditionsEl.isJsonObject()) {
            return parseSingleCondition(conditionsEl.getAsJsonObject());
        }

        return alwaysFalse();
    }

    static ConfigLoadCondition parseSingleCondition(JsonObject condJson) {
        if (condJson == null || !condJson.has("type")) {
            return alwaysFalse();
        }

        String type = getOptionalString(condJson, "type");
        if (type == null) {
            return alwaysFalse();
        }

        return switch (type) {
            case "config_flag" -> {
                String flagKey = getOptionalString(condJson, "flag");
                if (flagKey == null || flagKey.isBlank()) {
                    yield alwaysFalse();
                }
                yield configFlag(flagKey);
            }
            case "mod_loaded" -> {
                String modId = getOptionalString(condJson, "modid");
                if (modId == null || modId.isBlank()) {
                    yield alwaysFalse();
                }
                String range = firstNonBlank(
                        getOptionalString(condJson, "version"),
                        getOptionalString(condJson, "versionRange")
                );
                yield modLoaded(modId, range);
            }
            case "mod_not_loaded" -> {
                String modId = getOptionalString(condJson, "modid");
                if (modId == null || modId.isBlank()) {
                    yield alwaysFalse();
                }
                String range = firstNonBlank(
                        getOptionalString(condJson, "version"),
                        getOptionalString(condJson, "versionRange")
                );
                yield modNotLoaded(modId, range);
            }
            case "and" -> parseChildList(condJson, "conditions", "values").stream()
                    .reduce(alwaysTrue(), ConfigLoadCondition::and);
            case "or" -> parseChildList(condJson, "conditions", "values").stream()
                    .reduce(alwaysFalse(), ConfigLoadCondition::or);
            case "not" -> {
                JsonElement inner = condJson.has("condition")
                        ? condJson.get("condition")
                        : condJson.get("value");
                if (inner == null || !inner.isJsonObject()) {
                    yield alwaysFalse();
                }
                yield parseSingleCondition(inner.getAsJsonObject()).negate();
            }
            default -> alwaysTrue();
        };
    }

    private static java.util.List<ConfigLoadCondition> parseChildList(JsonObject parent, String primaryKey, String fallbackKey) {
        JsonElement el = parent.has(primaryKey) ? parent.get(primaryKey) : parent.get(fallbackKey);
        if (el == null || !el.isJsonArray()) {
            return java.util.List.of(alwaysFalse());
        }
        List<ConfigLoadCondition> list = new ArrayList<>();
        for (JsonElement child : el.getAsJsonArray()) {
            if (child == null || !child.isJsonObject()) {
                return java.util.List.of(alwaysFalse());
            }
            list.add(parseSingleCondition(child.getAsJsonObject()));
        }
        return list;
    }

    private static boolean isModLoadedWithRange(String modId, @Nullable String versionRangeSpec) {
        ModList modList = ModList.get();
        if (!modList.isLoaded(modId)) {
            return false;
        }
        if (versionRangeSpec == null || versionRangeSpec.isBlank()) {
            return true;
        }
        return modList.getModContainerById(modId)
                .map(container -> {
                    try {
                        VersionRange range = VersionRange.createFromVersionSpec(versionRangeSpec);
                        ArtifactVersion installed = container.getModInfo().getVersion();
                        return range.containsVersion(installed);
                    } catch (InvalidVersionSpecificationException e) {
                        return false;
                    }
                })
                .orElse(false);
    }

    @Nullable
    private static String getOptionalString(JsonObject obj, String key) {
        if (!obj.has(key) || obj.get(key).isJsonNull()) {
            return null;
        }
        JsonElement el = obj.get(key);
        return el.isJsonPrimitive() ? el.getAsString() : null;
    }

    @Nullable
    private static String firstNonBlank(@Nullable String a, @Nullable String b) {
        if (a != null && !a.isBlank()) {
            return a;
        }
        if (b != null && !b.isBlank()) {
            return b;
        }
        return null;
    }
}