package xyz.iwolfking.vhapi.api.lib.core.conditions;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.ModList;
import org.apache.maven.artifact.versioning.ArtifactVersion;
import org.apache.maven.artifact.versioning.InvalidVersionSpecificationException;
import org.apache.maven.artifact.versioning.VersionRange;
import org.jetbrains.annotations.Nullable;
import xyz.iwolfking.vhapi.VHAPI;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BooleanSupplier;

@FunctionalInterface
public interface ConfigLoadCondition extends BooleanSupplier {

    ConfigLoadCondition ALWAYS_TRUE = () -> true;

    boolean test();

    @Override
    default boolean getAsBoolean() {
        return test();
    }

    default ConfigLoadCondition and(ConfigLoadCondition other) {
        return () -> this.test() && other.test();
    }

    default ConfigLoadCondition or(ConfigLoadCondition other) {
        return () -> this.test() || other.test();
    }

    static ConfigLoadCondition modLoaded(String modId) {
        return modLoaded(modId, null);
    }

    static ConfigLoadCondition modLoaded(String modId, @Nullable String versionRange) {
        if (versionRange == null || versionRange.isBlank()) {
            return () -> ModList.get().isLoaded(modId);
        }

        VersionRange range;
        try {
            range = VersionRange.createFromVersionSpec(versionRange);
        } catch (InvalidVersionSpecificationException e) {
            VHAPI.LOGGER.error("Invalid version range '{}' for mod condition '{}'; failing condition", versionRange, modId, e);
            return () -> false;
        }

        return () -> {
            Optional<? extends ModContainer> container = ModList.get().getModContainerById(modId);
            if (container.isEmpty()) {
                return false;
            }
            ArtifactVersion version = container.get().getModInfo().getVersion();
            return range.containsVersion(version);
        };
    }

    static ConfigLoadCondition modNotLoaded(String modId) {
        return () -> !ModList.get().isLoaded(modId);
    }

    static ConfigLoadCondition configFlag(ForgeConfigSpec.BooleanValue flag) {
        return flag::get;
    }

    static ConfigLoadCondition fromSupplier(BooleanSupplier supplier) {
        return supplier::getAsBoolean;
    }

    static ConfigLoadCondition fromJson(JsonElement element) {
        if (!element.isJsonObject()) {
            return ALWAYS_TRUE;
        }
        JsonObject obj = element.getAsJsonObject();
        JsonElement raw = obj.remove("vhapi:conditions");
        if (raw == null || !raw.isJsonArray()) {
            return ALWAYS_TRUE;
        }

        List<ConfigLoadCondition> conditions = new ArrayList<>();
        JsonArray array = raw.getAsJsonArray();
        for (JsonElement entry : array) {
            if (!entry.isJsonObject()) continue;
            JsonObject condObj = entry.getAsJsonObject();
            String type = condObj.has("type") ? condObj.get("type").getAsString() : "";
            switch (type) {
                case "mod_loaded" -> {
                    if (obj.has("modid")) {
                        String modId = obj.get("modid").getAsString();
                        String versionRange = obj.has("version") && !obj.get("version").isJsonNull()
                                ? obj.get("version").getAsString()
                                : null;
                        conditions.add(modLoaded(modId, versionRange));
                    }
                }
                case "mod_not_loaded" -> {
                    if (condObj.has("modid")) {
                        conditions.add(modNotLoaded(condObj.get("modid").getAsString()));
                    }
                }
                default -> {
                }
            }
        }

        return () -> {
            for (ConfigLoadCondition c : conditions) {
                if (!c.test()) return false;
            }
            return true;
        };
    }
}