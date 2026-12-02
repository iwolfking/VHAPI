package xyz.iwolfking.vhapi.api.lib.core.conditions;

import net.minecraftforge.common.ForgeConfigSpec;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import xyz.iwolfking.vhapi.VHAPI;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public final class ConfigFlagConditions {
    private static final Map<String, Supplier<Boolean>> FLAGS = new ConcurrentHashMap<>();

    private ConfigFlagConditions() {
    }

    public static void register(String key, Supplier<Boolean> supplier) {
        Objects.requireNonNull(key, "Config flag key cannot be null");
        Objects.requireNonNull(supplier, "Config flag supplier cannot be null");
        FLAGS.put(key, supplier);
    }

    public static void register(String key, ForgeConfigSpec.ConfigValue<Boolean> configValue) {
        Objects.requireNonNull(key, "Config flag key cannot be null");
        Objects.requireNonNull(configValue, "Config flag value cannot be null");
        FLAGS.put(key, configValue::get);
    }

    public static boolean unregister(String key) {
        return FLAGS.remove(key) != null;
    }

    public static boolean hasFlag(String key) {
        return FLAGS.containsKey(key);
    }

    public static boolean test(String key) {
        if (key == null || key.isBlank()) {
            return false;
        }
        Supplier<Boolean> supplier = FLAGS.get(key);
        if (supplier == null) {
            VHAPI.LOGGER.warn("Unregistered config flag condition key '{}'; defaulting to false", key);
            return false;
        }
        try {
            Boolean value = supplier.get();
            return Boolean.TRUE.equals(value);
        } catch (IllegalStateException e) {
            VHAPI.LOGGER.warn("Config flag '{}' queried before Forge config spec was loaded; defaulting to false", key);
            return false;
        }
    }
}