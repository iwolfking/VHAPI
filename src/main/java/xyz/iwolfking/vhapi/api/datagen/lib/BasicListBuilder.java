package xyz.iwolfking.vhapi.api.datagen.lib;

    import com.google.gson.JsonArray;
import com.google.gson.JsonElement;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

public class BasicListBuilder<T> {
    List<T> entries = new ArrayList<>();


    public BasicListBuilder<T> add(T entry) {
        entries.add(entry);
        return this;
    }

    public List<T> build() {
        return entries;
    }

    public JsonArray buildJsonArray(Function<T, JsonElement> mapper) {
        Objects.requireNonNull(mapper, "mapper");
        JsonArray array = new JsonArray();
        for (T entry : this.entries) {
            array.add(mapper.apply(entry));
        }
        return array;
    }
}
