package xyz.iwolfking.vhapi.api.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import iskallia.vault.antique.Antique;
import iskallia.vault.antique.condition.AntiqueCondition;
import iskallia.vault.antique.reward.AntiqueReward;
import iskallia.vault.config.AntiquesConfig;
import net.minecraft.data.DataGenerator;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import xyz.iwolfking.vhapi.api.datagen.lib.BasicListBuilder;
import xyz.iwolfking.vhapi.api.datagen.lib.IPatchableProvider;
import xyz.iwolfking.vhapi.api.datagen.lib.VaultConfigBuilder;
import xyz.iwolfking.vhapi.api.patches.ConfigPatch;
import xyz.iwolfking.vhapi.mixin.accessors.AntiquesConfigAccessor;
import xyz.iwolfking.vhapi.mixin.accessors.AntiquesConfigEntryAccessor;
import xyz.iwolfking.vhapi.mixin.accessors.AntiquesConfigInfoAccessor;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public abstract class AbstractAntiquesProvider
        extends AbstractVaultConfigDataProvider<AbstractAntiquesProvider.Builder>
        implements IPatchableProvider<AbstractAntiquesProvider.Builder> {

    private final List<ConfigPatch.Op> patchOps = new ArrayList<>();

    protected AbstractAntiquesProvider(DataGenerator generator, String modid) {
        super(generator, modid, "antiques", Builder::new);
    }

    public abstract void registerConfigs();

    @Override
    public String getName() {
        return this.modid + " Antiques Data Provider";
    }

    @Override
    public void registerPatches(PatchCollector collector) {
        if (!this.patchOps.isEmpty()) {
            collector.put("/antiques.json", new ConfigPatch(null, this.patchOps));
        }
    }

    public void addPatchOp(String type, JsonArray path, @Nullable JsonElement value) {
        this.patchOps.add(new ConfigPatch.Op(type, path, value));
    }

    public void removeAntiqueEntry(ResourceLocation id) {
        JsonArray path = new JsonArray();
        path.add("antiques");
        path.add(id.toString());
        addPatchOp(ConfigPatch.REMOVE, path, null);
    }

    public void setRequiredCount(ResourceLocation id, int count) {
        JsonArray path = new JsonArray();
        path.add("antiques");
        path.add(id.toString());
        path.add("info");
        path.add("requiredCount");
        addPatchOp(ConfigPatch.SET, path, new JsonPrimitive(count));
    }

    public void replaceItemListRewards(ResourceLocation antiqueId, Consumer<BasicListBuilder<ItemStack>> configurer) {
        replaceItemListRewards(antiqueId, 1, 1, 1.0, configurer);
    }

    public void replaceItemListRewards(
            ResourceLocation antiqueId,
            int minCount,
            int maxCount,
            double defaultWeight,
            Consumer<BasicListBuilder<ItemStack>> configurer
    ) {
        BasicListBuilder<ItemStack> builder = new BasicListBuilder<>();
        configurer.accept(builder);

        JsonArray resultsArray = builder.buildJsonArray(stack -> {
            JsonObject itemObj = new JsonObject();
            ResourceLocation itemKey = ForgeRegistries.ITEMS.getKey(stack.getItem());
            if (itemKey == null) {
                throw new IllegalArgumentException("Unregistered item in stack: " + stack);
            }
            itemObj.addProperty("item", itemKey.toString());

            CompoundTag tag = stack.getTag();
            if (tag != null && !tag.isEmpty()) {
                itemObj.addProperty("nbt", tag.toString());
            }

            JsonObject entryObj = new JsonObject();
            entryObj.add("item", itemObj);
            entryObj.addProperty("weight", defaultWeight);
            return entryObj;
        });

        JsonObject countObj = new JsonObject();
        countObj.addProperty("min", minCount);
        countObj.addProperty("max", maxCount);

        JsonObject rewardObj = new JsonObject();
        rewardObj.add("results", resultsArray);
        rewardObj.add("count", countObj);
        rewardObj.addProperty("type", "the_vault:item_list");

        JsonArray path = new JsonArray();
        path.add("antiques");
        path.add(antiqueId.toString());
        path.add("reward");

        addPatchOp(ConfigPatch.SET, path, rewardObj);
    }

    public static class Builder extends VaultConfigBuilder<AntiquesConfig> {
        public final Map<ResourceLocation, AntiquesConfig.Entry> antiques = new LinkedHashMap<>();

        public Builder() {
            super(AntiquesConfig::new);
        }

        public Builder addAntique(
                ResourceLocation id,
                String name,
                String subtext,
                String rewardDescription,
                int requiredCount,
                AntiqueReward reward,
                AntiqueCondition condition
        ) {
            AntiquesConfig.Info info = new AntiquesConfig.Info();
            AntiquesConfigInfoAccessor infoAccessor = (AntiquesConfigInfoAccessor) info;
            infoAccessor.vhapi$setName(name);
            infoAccessor.vhapi$setSubtext(subtext);
            infoAccessor.vhapi$setRewardDescription(rewardDescription);
            infoAccessor.vhapi$setRequiredCount(requiredCount);

            AntiquesConfig.Entry entry = new AntiquesConfig.Entry();
            AntiquesConfigEntryAccessor entryAccessor = (AntiquesConfigEntryAccessor) entry;
            entryAccessor.vhapi$setInfo(info);
            entryAccessor.vhapi$setReward(reward);
            entryAccessor.vhapi$setCondition(condition);

            this.antiques.put(id, entry);
            return this;
        }

        public Builder addAntique(
                Antique antique,
                int requiredCount,
                AntiqueReward reward,
                AntiqueCondition condition
        ) {
            ResourceLocation id = antique.getRegistryName();
            String path = id.getPath();
            return addAntique(
                    id,
                    path,
                    path + "_subtext",
                    path + "_reward",
                    requiredCount,
                    reward,
                    condition
            );
        }

        @Override
        protected void configureConfig(AntiquesConfig config) {
            ((AntiquesConfigAccessor) config).vhapi$setAntiques(new LinkedHashMap<>(this.antiques));
        }
    }
}