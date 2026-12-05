package xyz.iwolfking.vhapi.api.events.vault.impl.client;

import iskallia.vault.client.gui.screen.options.WorldRules;
import iskallia.vault.client.gui.screen.options.WorldRulesTab;
import iskallia.vault.client.gui.screen.options.entry.CycleEntry;
import iskallia.vault.client.gui.screen.options.entry.OptionEntry;
import iskallia.vault.client.gui.screen.options.entry.SliderEntry;
import iskallia.vault.client.gui.screen.options.entry.ToggleEntry;
import iskallia.vault.core.event.Event;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleFunction;
import java.util.function.Supplier;

public class WorldRulesEntriesEvent extends Event<WorldRulesEntriesEvent, WorldRulesEntriesEvent.Data> {
    public WorldRulesEntriesEvent() {
    }

    private WorldRulesEntriesEvent(WorldRulesEntriesEvent parent) {
        super(parent);
    }

    @Override
    public WorldRulesEntriesEvent createChild() {
        return new WorldRulesEntriesEvent(this);
    }

    public Data invoke(WorldRules rules, List<OptionEntry> entries) {
        return this.invoke(new Data(rules, entries));
    }

    public static final class Data {
        private final WorldRules rules;
        private final List<OptionEntry> entries;

        public Data(WorldRules rules, List<OptionEntry> entries) {
            this.rules = rules;
            this.entries = entries;
        }

        public WorldRules getRules() {
            return this.rules;
        }

        public List<OptionEntry> getEntries() {
            return this.entries;
        }

        public void addEntry(OptionEntry entry) {
            this.entries.add(entry);
        }

        public ToggleEntry addToggle(
                String id,
                WorldRulesTab tab,
                String section,
                String label,
                String description,
                BooleanSupplier getter,
                Consumer<Boolean> setter,
                boolean defaultValue
        ) {
            ToggleEntry entry = new ToggleEntry(id, tab, section, label, description, getter, setter, defaultValue);
            this.entries.add(entry);
            return entry;
        }

        public <T> CycleEntry<T> addCycle(
                String id,
                WorldRulesTab tab,
                String section,
                String label,
                String description,
                List<CycleEntry.Choice<T>> choices,
                Supplier<T> getter,
                Consumer<T> setter,
                T defaultValue
        ) {
            CycleEntry<T> entry = new CycleEntry<>(id, tab, section, label, description, choices, getter, setter, defaultValue);
            this.entries.add(entry);
            return entry;
        }

        public SliderEntry addSlider(
                String id,
                WorldRulesTab tab,
                String section,
                String label,
                String description,
                Supplier<Integer> getter,
                Consumer<Integer> setter,
                int min,
                int max,
                int defaultValue,
                DoubleFunction<String> format
        ) {
            SliderEntry entry = new SliderEntry(
                    id, tab, section, label, description, getter::get, value -> setter.accept((int) Math.round(value)),
                    min, max, 1.0, format, defaultValue
            );
            this.entries.add(entry);
            return entry;
        }
    }
}