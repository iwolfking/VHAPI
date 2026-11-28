package xyz.iwolfking.vhapi.api.datagen.lib;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import xyz.iwolfking.vhapi.api.datagen.lib.VaultConfigBuilder;
import xyz.iwolfking.vhapi.api.patches.ConfigPatch;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public interface IPatchableProvider<B extends VaultConfigBuilder<?>> {
    default void registerPatches(PatchCollector collector) {
    }

    final class PatchCollector {
        private final Map<String, ConfigPatch> patches = new LinkedHashMap<>();

        public void put(String targetRelativePath, ConfigPatch patch) {
            this.patches.put(targetRelativePath, patch);
        }

        public void patch(String targetRelativePath, Consumer<PatchBuilder> consumer) {
            PatchBuilder builder = new PatchBuilder();
            consumer.accept(builder);
            this.patches.put(targetRelativePath, builder.build());
        }

        public Map<String, ConfigPatch> build() {
            return this.patches;
        }
    }

    final class PatchBuilder {
        @Nullable
        private JsonElement create;
        private final List<ConfigPatch.Op> ops = new ArrayList<>();

        public PatchBuilder create(JsonElement createJson) {
            this.create = createJson;
            return this;
        }

        public PatchBuilder op(String type, JsonArray path, @Nullable JsonElement value) {
            this.ops.add(new ConfigPatch.Op(type, path, value));
            return this;
        }

        public PatchBuilder set(JsonArray path, JsonElement value) {
            return op(ConfigPatch.SET, path, value);
        }

        public PatchBuilder add(JsonArray path, JsonElement value) {
            return op(ConfigPatch.ADD, path, value);
        }

        public PatchBuilder remove(JsonArray path) {
            return op(ConfigPatch.REMOVE, path, null);
        }

        public PatchBuilder append(JsonArray path, JsonElement value) {
            return op(ConfigPatch.APPEND, path, value);
        }

        public PatchBuilder scale(JsonArray path, Number factor) {
            return op(ConfigPatch.SCALE, path, new JsonPrimitive(factor));
        }

        public static JsonArray path(Object... steps) {
            JsonArray array = new JsonArray();
            for (Object step : steps) {
                if (step instanceof JsonElement element) {
                    array.add(element.deepCopy());
                } else if (step instanceof Number number) {
                    array.add(number);
                } else if (step instanceof Boolean bool) {
                    array.add(bool);
                } else if (step != null) {
                    array.add(step.toString());
                }
            }
            return array;
        }

        public static JsonObject valueSelector(JsonElement value) {
            JsonObject selector = new JsonObject();
            selector.add(ConfigPatch.VALUE_SELECTOR, value.deepCopy());
            return selector;
        }

        public static JsonObject fieldSelector(String field, JsonElement value) {
            JsonObject selector = new JsonObject();
            selector.add(field, value.deepCopy());
            return selector;
        }

        public ConfigPatch build() {
            return new ConfigPatch(this.create, this.ops);
        }
    }
}