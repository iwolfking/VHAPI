package xyz.iwolfking.vhapi.api.builtins;

import iskallia.vault.config.VaultCrystalConfig;

import java.util.Arrays;

public class BuiltInMisc {
    public static VaultCrystalConfig.ThemeEntry.SeasonalWeights seasonalWeights(VaultCrystalConfig.ThemeEntry.DateRangeWeight... weights) {
        VaultCrystalConfig.ThemeEntry.SeasonalWeights seasonalWeights = new VaultCrystalConfig.ThemeEntry.SeasonalWeights();
        seasonalWeights.ranges = Arrays.stream(weights).toList();
        return seasonalWeights;
    }

    public static VaultCrystalConfig.ThemeEntry.DateRangeWeight dateRangeWeight(String from, String to, double weight) {
        VaultCrystalConfig.ThemeEntry.DateRangeWeight dateRangeWeight = new VaultCrystalConfig.ThemeEntry.DateRangeWeight();
        dateRangeWeight.from = from;
        dateRangeWeight.to = to;
        dateRangeWeight.weight = weight;
        return dateRangeWeight;
    }
}
