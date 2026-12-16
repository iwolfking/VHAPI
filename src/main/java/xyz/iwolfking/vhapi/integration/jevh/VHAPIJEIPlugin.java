package xyz.iwolfking.vhapi.integration.jevh;

import iskallia.vault.VaultMod;
import iskallia.vault.antique.AntiqueRegistry;
import iskallia.vault.antique.reward.AntiqueReward;
import iskallia.vault.antique.reward.AntiqueRewardItemList;
import iskallia.vault.antique.reward.AntiqueRewardSpecificGear;
import iskallia.vault.config.*;
import iskallia.vault.config.card.BoosterPackConfig;
import iskallia.vault.core.Version;
import iskallia.vault.core.card.CardEntry;
import iskallia.vault.core.card.modifier.deck.DeckModifier;
import iskallia.vault.core.data.key.TemplatePoolKey;
import iskallia.vault.core.random.ChunkRandom;
import iskallia.vault.core.util.WeightedList;
import iskallia.vault.core.vault.VaultRegistry;
import iskallia.vault.core.world.data.item.ItemPredicate;
import iskallia.vault.core.world.data.item.PartialItem;
import iskallia.vault.core.world.data.item.PartialStack;
import iskallia.vault.core.world.loot.LootPool;
import iskallia.vault.core.world.loot.LootTable;
import iskallia.vault.core.world.loot.entry.ItemLootEntry;
import iskallia.vault.core.world.template.data.DirectTemplateEntry;
import iskallia.vault.core.world.template.data.IndirectTemplateEntry;
import iskallia.vault.core.world.template.data.TemplateEntry;
import iskallia.vault.core.world.template.data.TemplatePool;
import iskallia.vault.entity.entity.pet.PetHelper;
import iskallia.vault.entity.entity.pet.PetModelRegistry;
import iskallia.vault.entity.entity.pet.PetModelType;
import iskallia.vault.gear.GearRollHelper;
import iskallia.vault.gear.VaultGearRarity;
import iskallia.vault.gear.VaultGearState;
import iskallia.vault.gear.data.AttributeGearData;
import iskallia.vault.gear.data.ToolGearData;
import iskallia.vault.gear.data.VaultGearData;
import iskallia.vault.gear.item.IdentifiableItem;
import iskallia.vault.gear.item.VaultGearItem;
import iskallia.vault.gear.trinket.TrinketEffectRegistry;
import iskallia.vault.init.ModBlocks;
import iskallia.vault.init.ModConfigs;
import iskallia.vault.init.ModGearAttributes;
import iskallia.vault.init.ModItems;
import iskallia.vault.item.*;
import iskallia.vault.item.crystal.CrystalData;
import iskallia.vault.item.crystal.VaultCrystalItem;
import iskallia.vault.item.crystal.properties.CapacityCrystalProperties;
import iskallia.vault.item.crystal.properties.CrystalProperties;
import iskallia.vault.item.crystal.theme.ValueCrystalTheme;
import iskallia.vault.item.data.InscriptionData;
import iskallia.vault.item.gear.TemporalShardItem;
import iskallia.vault.item.gear.TrinketItem;
import iskallia.vault.item.modification.ReforgeTagModificationFocus;
import iskallia.vault.item.tool.ToolItem;
import iskallia.vault.recipe.anvil.*;
import iskallia.vault.util.EnchantmentCost;
import iskallia.vault.util.StringUtils;
import iskallia.vault.util.VaultRarity;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.random.WeightedEntry;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.fml.loading.LoadingModList;
import net.minecraftforge.fml.loading.moddiscovery.ModFileInfo;
import net.minecraftforge.registries.ForgeRegistries;
import xyz.iwolfking.vhapi.VHAPI;
import xyz.iwolfking.vhapi.api.registry.CapstoneRecipeRegistry;
import xyz.iwolfking.vhapi.api.util.RemasteredHelper;
import xyz.iwolfking.vhapi.api.util.ResourceLocUtils;
import xyz.iwolfking.vhapi.config.VHAPIConfig;
import xyz.iwolfking.vhapi.integration.jevh.categories.CrystalWorkbenchRecipeCategory;
import xyz.iwolfking.vhapi.integration.jevh.categories.VaultAltarRecipeCategory;
import xyz.iwolfking.vhapi.integration.jevh.lib.CrystalWorkbenchRecipe;
import xyz.iwolfking.vhapi.integration.jevh.lib.VaultAltarRecipe;
import xyz.iwolfking.vhapi.integration.the_vault.VaultSealHelper;
import xyz.iwolfking.vhapi.integration.wolds.WoldsSealHelper;
import xyz.iwolfking.vhapi.mixin.accessors.*;

import javax.annotation.Nullable;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

import static mezz.jei.api.recipe.RecipeIngredientRole.*;

@JeiPlugin
public class VHAPIJEIPlugin implements IModPlugin {
    public static final RecipeType<LabeledLootInfo> THEMES = RecipeType.create(VHAPI.MODID, "themes", LabeledLootInfo.class);
    public static final RecipeType<LabeledLootInfo> OBJECTIVES = RecipeType.create(VHAPI.MODID, "objectives", LabeledLootInfo.class);
    public static final RecipeType<LabeledLootInfo> MODIFIER_POOLS = RecipeType.create(VHAPI.MODID, "modifier_pools", LabeledLootInfo.class);
    public static final RecipeType<LabeledLootInfo> TEMPORAL_RELICS = RecipeType.create(VHAPI.MODID, "temporal_relics", LabeledLootInfo.class);
    public static final RecipeType<LabeledLootInfo> INSCRIPTION_POOLS = RecipeType.create(VHAPI.MODID, "inscription_pools", LabeledLootInfo.class);
    public static final RecipeType<LabeledLootInfo> VAULT_CATALYST_POOLS = RecipeType.create(VHAPI.MODID, "catalyst_pools", LabeledLootInfo.class);
    public static final RecipeType<LabeledLootInfo> ROOM_POOLS = RecipeType.create(VHAPI.MODID, "room_pools", LabeledLootInfo.class);
    public static final RecipeType<LabeledLootInfo> TRINKETS = RecipeType.create(VHAPI.MODID, "trinkets", LabeledLootInfo.class);
    public static final RecipeType<LabeledLootInfo> PREBUILT_TOOLS = RecipeType.create(VHAPI.MODID, "prebuilt_tools", LabeledLootInfo.class);
    public static final RecipeType<LabeledLootInfo> COMPANION_RELICS = RecipeType.create(VHAPI.MODID, "companion_relics", LabeledLootInfo.class);
    public static final RecipeType<LabeledLootInfo> VAULT_PORTAL_BLOCKS = RecipeType.create(VHAPI.MODID, "vault_portal_blocks", LabeledLootInfo.class);
    public static final RecipeType<LabeledLootInfo> ABILITY_SCROLLS = RecipeType.create(VHAPI.MODID, "skill_scrolls", LabeledLootInfo.class);
    public static final RecipeType<LabeledLootInfo> TALENT_SCROLLS = RecipeType.create(VHAPI.MODID, "talent_scrolls", LabeledLootInfo.class);
    public static final RecipeType<LabeledLootInfo> ROYALE_LOOT = RecipeType.create(VHAPI.MODID, "royale_loot", LabeledLootInfo.class);
    public static final RecipeType<LabeledLootInfo> ROYALE_PRESETS = RecipeType.create(VHAPI.MODID, "royale_presets", LabeledLootInfo.class);
    public static final RecipeType<LabeledLootInfo> VAULT_DIFFUSER = RecipeType.create(VHAPI.MODID, "vault_diffuser", LabeledLootInfo.class);
    public static final RecipeType<LabeledLootInfo> VAULT_CHEST_META = RecipeType.create(VHAPI.MODID, "vault_chest_meta", LabeledLootInfo.class);
    public static final RecipeType<LabeledLootInfo> VAULT_ENCHANTER = RecipeType.create(VHAPI.MODID, "vault_enchanter", LabeledLootInfo.class);
    public static final RecipeType<LabeledLootInfo> FACETED_FOCUS = RecipeType.create(VHAPI.MODID, "faceted_focus", LabeledLootInfo.class);
    public static final RecipeType<LabeledLootInfo> BOOSTER_PACKS = RecipeType.create(VHAPI.MODID, "booster_packs", LabeledLootInfo.class);
    public static final RecipeType<LabeledLootInfo> CARD_DECKS = RecipeType.create(VHAPI.MODID, "card_decks", LabeledLootInfo.class);
    public static final RecipeType<LabeledLootInfo> DECK_SOCKETS = RecipeType.create(VHAPI.MODID, "deck_sockets", LabeledLootInfo.class);
    public static final RecipeType<LabeledLootInfo> UNIQUE_GEAR = RecipeType.create(VHAPI.MODID, "unique_gear", LabeledLootInfo.class);
    public static final RecipeType<LabeledLootInfo> GREED_CAULDRON = RecipeType.create(VHAPI.MODID, "greed_cauldron", LabeledLootInfo.class);
    public static final RecipeType<LabeledLootInfo> CHALLENGE_CRYSTALS = RecipeType.create("vhapi", "challenge_crystals", LabeledLootInfo.class);
    public static final RecipeType<LabeledLootInfo> COMPANION_RELIC_CHANCES = RecipeType.create("vhapi", "companion_relic_chances", LabeledLootInfo.class);
    public static final RecipeType<LabeledLootInfo> COSMIC_DUST_CHANCES = RecipeType.create("vhapi", "cosmic_dust_chances", LabeledLootInfo.class);
    public static final RecipeType<LabeledLootInfo> COMPANION_MODELS = RecipeType.create("vhapi", "companion_models", LabeledLootInfo.class);
    public static final RecipeType<LabeledLootInfo> ANCIENT_RELIC_CHANCES = RecipeType.create("vhapi", "ancient_relic_chances", LabeledLootInfo.class);
    public static final RecipeType<VaultAltarRecipe> VAULT_ALTAR = RecipeType.create("vhapi", "vault_altar", VaultAltarRecipe.class);
    public static final RecipeType<CrystalWorkbenchRecipe> CRYSTAL_WORKBENCH = RecipeType.create("vhapi", "crystal_workbench", CrystalWorkbenchRecipe.class);
    public static final RecipeType<LabeledLootInfo> ANTIQUES = RecipeType.create(VHAPI.MODID, "antiques", LabeledLootInfo.class);

    @Override @SuppressWarnings("removal")
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(ModItems.VAULT_CRYSTAL), THEMES);
        registration.addRecipeCatalyst(new ItemStack(ModItems.VAULT_CRYSTAL), OBJECTIVES);
        registration.addRecipeCatalyst(new ItemStack(ModItems.VAULT_CRYSTAL), MODIFIER_POOLS);
        registration.addRecipeCatalyst(new ItemStack(ModItems.TEMPORAL_SHARD), TEMPORAL_RELICS);
        registration.addRecipeCatalyst(new ItemStack(ModItems.INSCRIPTION), INSCRIPTION_POOLS);
        registration.addRecipeCatalyst(new ItemStack(ModItems.VAULT_CATALYST_INFUSED), VAULT_CATALYST_POOLS);
        registration.addRecipeCatalyst(new ItemStack(ModItems.VAULT_CRYSTAL), ROOM_POOLS);
        registration.addRecipeCatalyst(new ItemStack(ModItems.TRINKET), TRINKETS);
        registration.addRecipeCatalyst(new ItemStack(ModItems.TOOL), PREBUILT_TOOLS);
        registration.addRecipeCatalyst(new ItemStack(ModItems.COMPANION_RELIC), COMPANION_RELICS);
        registration.addRecipeCatalyst(new ItemStack(ModItems.VAULT_CRYSTAL), VAULT_PORTAL_BLOCKS);
        registration.addRecipeCatalyst(new ItemStack(ModItems.ABILITY_SCROLL), ABILITY_SCROLLS);
        registration.addRecipeCatalyst(new ItemStack(ModItems.TALENT_SCROLL), TALENT_SCROLLS);
        registration.addRecipeCatalyst(new ItemStack(ModItems.CRYSTAL_SEAL_VAULT_ROYALE), ROYALE_PRESETS);
        registration.addRecipeCatalyst(new ItemStack(ModItems.CRYSTAL_SEAL_VAULT_ROYALE_PVP), ROYALE_PRESETS);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.VAULT_DIFFUSER), VAULT_DIFFUSER);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.VAULT_HARVESTER), VAULT_DIFFUSER);
        registration.addRecipeCatalyst(new ItemStack(ModItems.VAULT_CATALYST_FRAGMENT), VAULT_CHEST_META);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.VAULT_ENCHANTER), VAULT_ENCHANTER);
        registration.addRecipeCatalyst(new ItemStack(ModItems.FACETED_FOCUS), FACETED_FOCUS);
        registration.addRecipeCatalyst(new ItemStack(ModItems.BOOSTER_PACK), BOOSTER_PACKS);
        registration.addRecipeCatalyst(new ItemStack(ModItems.CARD_DECK), CARD_DECKS);
        registration.addRecipeCatalyst(new ItemStack(ModItems.DECK_SOCKET), DECK_SOCKETS);
        registration.addRecipeCatalyst(new ItemStack(ModItems.UNIQUE_SHARD), UNIQUE_GEAR);
        registration.addRecipeCatalyst(new ItemStack(ModItems.UNIQUE_CODEX), UNIQUE_GEAR);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.GREEDY_ANCHOR), CHALLENGE_CRYSTALS);
        registration.addRecipeCatalyst(new ItemStack(ModItems.COMPANION_RELIC_FRAGMENT),  COMPANION_RELIC_CHANCES);
        registration.addRecipeCatalyst(new ItemStack(ModItems.COSMIC_DUST), COSMIC_DUST_CHANCES);
        registration.addRecipeCatalyst(new ItemStack(ModItems.COMPANION), COMPANION_MODELS);
        registration.addRecipeCatalyst(new ItemStack(ModItems.COMPANION_EGG), COMPANION_MODELS);
        registration.addRecipeCatalyst(new ItemStack(ModItems.COMPANION_RELIC_FRAGMENT), ANCIENT_RELIC_CHANCES);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.VAULT_ALTAR), VAULT_ALTAR);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.CRYSTAL_WORKBENCH), CRYSTAL_WORKBENCH);
        registration.addRecipeCatalyst(new ItemStack(ModItems.ANTIQUE), ANTIQUES);
        ModFileInfo justEnoughVHMod = LoadingModList.get().getModFileById("just_enough_vh");
        if (justEnoughVHMod == null || justEnoughVHMod.getFile().getJarVersion().getMinorVersion() < 9) {
            registration.addRecipeCatalyst(new ItemStack(ModBlocks.GREED_CAULDRON), GREED_CAULDRON );
            registration.addRecipeCatalyst(new ItemStack(ModBlocks.ROYALE_CRATE), ROYALE_LOOT );
        }
        if(!RemasteredHelper.isRemasteredVaultMod()) {
            VHAPIJEIPluginBase.registerModifierScrolls(registration);
        }
    }

    @Override @SuppressWarnings("removal")
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(THEMES, getThemesPerLevel());
        registration.addRecipes(OBJECTIVES, getObjectivesPerLevel());
        registration.addRecipes(MODIFIER_POOLS, getModifierPoolsPerLevel());
        registration.addRecipes(TEMPORAL_RELICS, getTemporalRelics());
        registration.addRecipes(INSCRIPTION_POOLS, getInscriptionPoolsPerLevel());
        registration.addRecipes(VAULT_CATALYST_POOLS, getCatalystModifierPoolsPerLevel());
        registration.addRecipes(ROOM_POOLS, getRoomPools());
        registration.addRecipes(TRINKETS, getTrinkets());
        registration.addRecipes(COMPANION_RELICS, getCompanionRelics());
        registration.addRecipes(PREBUILT_TOOLS, getPrebuiltTools());
        registration.addRecipes(VAULT_PORTAL_BLOCKS, getValidVaultPortalBlocks());
        registration.addRecipes(ABILITY_SCROLLS, getAbilityScrolls());
        registration.addRecipes(TALENT_SCROLLS, getTalentScrolls());
        registration.addRecipes(ROYALE_PRESETS, getRoyalePresets());
        registration.addRecipes(VAULT_DIFFUSER, getSoulValues());
        registration.addRecipes(VAULT_CHEST_META, getChestMetaValues());
        registration.addRecipes(VAULT_ENCHANTER, getGearEnchantments());
        registration.addRecipes(FACETED_FOCUS, getFacetedFoci());
        registration.addRecipes(BOOSTER_PACKS, getBoosterPacks());
        registration.addRecipes(CARD_DECKS, getCardDecks());
        registration.addRecipes(DECK_SOCKETS, getDeckSockets());
        registration.addRecipes(UNIQUE_GEAR, getUniqueGear());
        registration.addRecipes(CHALLENGE_CRYSTALS, getChallengeCrystals());
        registration.addRecipes(COMPANION_RELIC_CHANCES, getCompanionRelicMetaValues());
        registration.addRecipes(COSMIC_DUST_CHANCES, getCosmicDustChances());
        registration.addRecipes(ANCIENT_RELIC_CHANCES, getAncientRelicChances());
        registration.addRecipes(COMPANION_MODELS, getCompanionModels());
        registration.addRecipes(ANTIQUES, getAntiques());

        List<VaultAltarRecipe> altarRecipes = new ArrayList<>();

        for (VaultAltarConfig.Interface iface : ModConfigs.VAULT_ALTAR.INTERFACES) {
            ItemPredicate predicate = ((VaultAltarConfig$InterfaceAccessor)iface).getInput();
            if(predicate instanceof PartialItem partialItem) {
                partialItem.asWhole().ifPresent(item -> {
                    altarRecipes.add(new VaultAltarRecipe(item.getDefaultInstance(), iface.getOutput(), item.equals(ModItems.SOUL_FLAME)));
                });
            }
            if(predicate instanceof PartialStack partialStack) {
                partialStack.generate(1).ifPresent(item -> {
                    altarRecipes.add(new VaultAltarRecipe(item, iface.getOutput(), item.getItem().equals(ModItems.SOUL_FLAME)));
                });
            }
        }

        registration.addRecipes(altarRecipes, VaultAltarRecipeCategory.UID);

        List<CrystalWorkbenchRecipe> crystalWorkbenchRecipes = new ArrayList<>();

        ((VaultCrystalConfigAccessor)ModConfigs.VAULT_CRYSTAL).getSeals().forEach((id, sealEntries) -> {
            Item sealItem = ForgeRegistries.ITEMS.getValue(id);
            if(sealItem != null) {
                ItemStack inputStack = sealItem.getDefaultInstance();
                ItemStack crystalStack = new ItemStack(ModItems.VAULT_CRYSTAL);
                CrystalData data = CrystalData.read(crystalStack);
                CapacityCrystalProperties properties = new CapacityCrystalProperties();
                properties.setLevel(0);
                data.setProperties(properties);
                data.write(inputStack);
                ItemStack outputStack = crystalStack.copy();

                if(ModConfigs.VAULT_CRYSTAL.applySeal(crystalStack, inputStack, outputStack, data)) {
                    crystalWorkbenchRecipes.add(new CrystalWorkbenchRecipe(inputStack, outputStack));
                }
            }
        });

        ((AugmentConfigAccessor)ModConfigs.AUGMENT).getDrops().forEach((id, mapEntries) -> {
            ItemStack augment = AugmentItem.create(id);
            ItemStack crystal = new ItemStack(ModItems.VAULT_CRYSTAL);
            CrystalData data = CrystalData.read(crystal);
            CapacityCrystalProperties properties = new CapacityCrystalProperties();
            properties.setLevel(0);
            data.setProperties(properties);
            data.setTheme(new ValueCrystalTheme(id));
            data.write(crystal);
            crystalWorkbenchRecipes.add(new CrystalWorkbenchRecipe(augment, crystal));
        });

        ModConfigs.SIGIL_DEFINITIONS.getSigils().forEach((sigilDefinition) -> {
            ItemStack sigilItem = new ItemStack(ModItems.SIGIL);
            SigilItem.setSigilId(sigilItem, sigilDefinition.getId());
            ItemStack crystal = new ItemStack(ModItems.VAULT_CRYSTAL);
            CrystalData data = CrystalData.read(crystal);
            CapacityCrystalProperties properties = new CapacityCrystalProperties();
            properties.setLevel(0);
            data.setProperties(properties);
            data.setSigil(sigilDefinition.getId());
            data.write(crystal);
            crystalWorkbenchRecipes.add(new CrystalWorkbenchRecipe(sigilItem, crystal));
        });

        ItemStack crystal = new ItemStack(ModItems.VAULT_CRYSTAL);
        CrystalData data = CrystalData.read(crystal);
        CapacityCrystalProperties properties = new CapacityCrystalProperties();
        properties.setLevel(0);
        data.setProperties(properties);
        data.write(crystal);

        CapstoneRecipeRegistry.register(registration, ModItems.COMPANION_CAPSTONE, VaultMod.id("companion_hunt"));
        CapstoneRecipeRegistry.register(registration, ModItems.DUNGEON_CAPSTONE, VaultMod.id("dungeon_doors"));
        CapstoneRecipeRegistry.register(registration, ModItems.PYLON_CAPSTONE, VaultMod.id("pylon_hunter"));
        CapstoneRecipeRegistry.register(registration, ModItems.PEACEFUL_CAPSTONE, VaultMod.id("peaceful"));
        CapstoneRecipeRegistry.register(registration, ModItems.TREASURE_CAPSTONE, VaultMod.id("treasure_doors"));
        CapstoneRecipeRegistry.register(registration, ModItems.AUTO_SCRAP_GEAR_CAPSTONE, VaultMod.id("auto_scrap_gear"));
        CapstoneRecipeRegistry.register(registration, ModItems.VENDOOR_CAPSTONE, VaultMod.id("vendoor_doors"));

        registration.addRecipes(crystalWorkbenchRecipes, CrystalWorkbenchRecipeCategory.UID);




        ModFileInfo justEnoughVHMod = LoadingModList.get().getModFileById("just_enough_vh");
        if (justEnoughVHMod == null || justEnoughVHMod.getFile().getJarVersion().getMinorVersion() < 9) {
            registration.addRecipes(ROYALE_LOOT, getRoyaleLoot());
        }
        if(!RemasteredHelper.isRemasteredVaultMod()) {
            VHAPIJEIPluginBase.registerModifierScrollsRecipes(registration);
        }
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();
        if(VHAPIConfig.CLIENT.enableDebugJEI.get()) {
            registration.addRecipeCategories(makeLabeledLootInfoCategory(guiHelper, VAULT_CHEST_META, ModItems.VAULT_CATALYST_FRAGMENT, new TextComponent("Catalyst Fragment Chance")));
        }

        registration.addRecipeCategories(makeLabeledLootInfoCategory(guiHelper, THEMES, ModItems.AUGMENT, new TextComponent("Themes")));
        registration.addRecipeCategories(makeLabeledLootInfoCategory(guiHelper, OBJECTIVES, ModItems.CRYSTAL_SEAL_EMPTY, new TextComponent("Objectives")));
        registration.addRecipeCategories(makeLabeledLootInfoCategory(guiHelper, MODIFIER_POOLS, ModItems.VAULT_CATALYST_INFUSED, new TextComponent("Modifier Pools")));
        registration.addRecipeCategories(makeLabeledLootInfoCategory(guiHelper, TEMPORAL_RELICS, ModItems.TEMPORAL_SHARD, new TextComponent("Temporal Relics")));
        registration.addRecipeCategories(makeLabeledLootInfoCategory(guiHelper, INSCRIPTION_POOLS, ModItems.INSCRIPTION, new TextComponent("Inscription Pools")));
        registration.addRecipeCategories(makeLabeledLootInfoCategory(guiHelper, VAULT_CATALYST_POOLS, ModItems.VAULT_CATALYST_INFUSED, new TextComponent("Infused Vault Catalyst Pools")));
        registration.addRecipeCategories(makeLabeledLootInfoCategory(guiHelper, ROOM_POOLS, ModItems.INSCRIPTION, new TextComponent("Room Pools")));
        registration.addRecipeCategories(makeLabeledLootInfoCategory(guiHelper, TRINKETS, ModItems.TRINKET, new TextComponent("Trinkets")));
        registration.addRecipeCategories(makeLabeledLootInfoCategory(guiHelper, PREBUILT_TOOLS, ModItems.TOOL, new TextComponent("Prebuilt Tools")));
        registration.addRecipeCategories(makeLabeledLootInfoCategory(guiHelper, COMPANION_RELICS, ModItems.COMPANION_RELIC, new TextComponent("Companion Relics")));
        registration.addRecipeCategories(makeLabeledLootInfoCategory(guiHelper, VAULT_PORTAL_BLOCKS, ModBlocks.POLISHED_VAULT_STONE, new TextComponent("Vault Portal Blocks")));
        registration.addRecipeCategories(makeLabeledLootInfoCategory(guiHelper, ABILITY_SCROLLS, ModItems.ABILITY_SCROLL, new TextComponent("Ability Scrolls")));
        registration.addRecipeCategories(makeLabeledLootInfoCategory(guiHelper, TALENT_SCROLLS, ModItems.TALENT_SCROLL, new TextComponent("Talent Scrolls")));
        registration.addRecipeCategories(makeLabeledLootInfoCategory(guiHelper, ROYALE_PRESETS, ModItems.ABILITY_SCROLL, new TextComponent("Royale Presets")));
        registration.addRecipeCategories(makeLabeledLootInfoCategory(guiHelper, VAULT_DIFFUSER, ModBlocks.VAULT_DIFFUSER, new TextComponent("Soul Diffusing")));
        registration.addRecipeCategories(makeLabeledLootInfoCategory(guiHelper, VAULT_ENCHANTER, ModBlocks.VAULT_ENCHANTER, new TextComponent("Vault Enchanter")));
        registration.addRecipeCategories(makeLabeledLootInfoCategory(guiHelper, FACETED_FOCUS, ModItems.FACETED_FOCUS, new TextComponent("Faceted Focus")));
        registration.addRecipeCategories(makeLabeledLootInfoCategory(guiHelper, BOOSTER_PACKS, ModItems.BOOSTER_PACK, new TextComponent("Booster Packs")));
        registration.addRecipeCategories(makeLabeledLootInfoCategory(guiHelper, CARD_DECKS, ModItems.CARD_DECK, new TextComponent("Card Decks")));
        registration.addRecipeCategories(makeLabeledLootInfoCategory(guiHelper, DECK_SOCKETS, ModItems.DECK_SOCKET, new TextComponent("Deck Cores")));
        registration.addRecipeCategories(makeLabeledLootInfoCategory(guiHelper, UNIQUE_GEAR, ModItems.UNIQUE_CODEX, new TextComponent("Unique Gear")));
        registration.addRecipeCategories(makeLabeledLootInfoCategory(guiHelper, CHALLENGE_CRYSTALS, ModItems.VAULT_CRYSTAL, new TextComponent("Challenge Crystals")));
        registration.addRecipeCategories(makeLabeledLootInfoCategory(guiHelper, COMPANION_RELIC_CHANCES, ModItems.COMPANION_RELIC_FRAGMENT, new TextComponent("Companion Relic Fragment Chances")));
        registration.addRecipeCategories(makeLabeledLootInfoCategory(guiHelper, COSMIC_DUST_CHANCES, ModItems.COSMIC_DUST, new TextComponent("Cosmic Dust Chances")));
        registration.addRecipeCategories(makeLabeledLootInfoCategory(guiHelper, ANCIENT_RELIC_CHANCES, ModItems.COMPANION_RELIC, new TextComponent("Ancient Companion Relic Chances")));
        registration.addRecipeCategories(makeLabeledLootInfoCategory(guiHelper, ANTIQUES, ModItems.ANTIQUE, new TextComponent("Antiques")));
        registration.addRecipeCategories(makeLabeledLootInfoCategory(guiHelper, COMPANION_MODELS, ModItems.COMPANION_EGG, new TextComponent("Companion Models")));
        registration.addRecipeCategories(new VaultAltarRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new CrystalWorkbenchRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        ModFileInfo justEnoughVHMod = LoadingModList.get().getModFileById("just_enough_vh");
        if (justEnoughVHMod == null || justEnoughVHMod.getFile().getJarVersion().getMinorVersion() < 9) {
            registration.addRecipeCategories(makeLabeledLootInfoCategory(guiHelper, GREED_CAULDRON, ModBlocks.GREED_CAULDRON, new TextComponent("Greed Cauldron")));
            registration.addRecipeCategories(makeLabeledLootInfoCategory(guiHelper, ROYALE_LOOT, ModBlocks.ROYALE_CRATE, new TextComponent("Royale Loot")));
        }
        if(!RemasteredHelper.isRemasteredVaultMod()) {
            VHAPIJEIPluginBase.registerModifierScrollsCategory(registration);
        }
    }

    public static List<LabeledLootInfo> getAntiques() {
        List<LabeledLootInfo> lootInfo = new ArrayList<>();
        AntiqueRegistry.sorted().forEach(antique -> {
            AntiquesConfig.Entry entry = ModConfigs.ANTIQUES.getAntiqueConfig(antique.getRegistryName());
            if (entry == null) {
                return;
            }

            List<ItemStack> stacks = new ArrayList<>();
            AntiqueReward reward = entry.getReward();
            if (reward instanceof AntiqueRewardItemList itemListReward) {
                AntiqueRewardItemListAccessor listAcc = (AntiqueRewardItemListAccessor) itemListReward;
                AntiqueRewardItemListRangeAccessor rangeAcc = (AntiqueRewardItemListRangeAccessor) listAcc.getCount();
                WeightedList<ItemStack> results = listAcc.getResults();
                double totalWeight = results.getTotalWeight();

                results.forEach((stack, weight) -> {
                    if (stack != null && !stack.isEmpty() && weight > 0) {
                        ItemStack copy = stack.copy();
                        if (reward instanceof AntiqueRewardSpecificGear specificGear) {
                            AntiqueRewardSpecificGearAccessor gearAcc = (AntiqueRewardSpecificGearAccessor) specificGear;
                            if (gearAcc.getGuaranteedModifier() != null && gearAcc.getReferenceType() != null) {
                                copy.getOrCreateTag().putString("vhapi_guaranteed_modifier", gearAcc.getGuaranteedModifier());
                                copy.getOrCreateTag().putString("vhapi_reference_type", gearAcc.getReferenceType().name());
                            }
                            if (gearAcc.getOperation() != null) {
                                copy.getOrCreateTag().putString("vhapi_modifier_operation", gearAcc.getOperation().name());
                            }
                        }
                        stacks.add(formatItemStack(copy, rangeAcc.getMin(), rangeAcc.getMax(), weight, totalWeight, null));
                    }
                });
            }

            ItemStack antiqueStack = new ItemStack(ModItems.ANTIQUE);
            if (!stacks.isEmpty()) {
                String label = (entry.getInfo() != null && entry.getInfo().getName() != null && !entry.getInfo().getName().isBlank())
                        ? entry.getInfo().getName()
                        : ResourceLocUtils.formatReadableName(antique.getRegistryName());

                lootInfo.add(LabeledLootInfo.of(stacks, new TextComponent(label), null));
            }
        });
        return lootInfo;
    }

    public static List<LabeledLootInfo> getChallengeCrystals() {
        List<LabeledLootInfo> lootInfo = new ArrayList<>();
        List<ItemStack> items = new ArrayList<>();
        ModConfigs.CHALLENGE_CRYSTALS.getChallenges().forEach((s, entry) -> {
            ItemStack crystal = new ItemStack((ItemLike)ModItems.VAULT_CRYSTAL);
            CrystalData data = CrystalData.read(crystal);
            if (entry.getModifiers() != null)
                data.setModifiers(entry.getModifiers());
            if (entry.getLayout() != null)
                data.setLayout(entry.getLayout());
            if (entry.getHazards() != null)
                data.setHazards(entry.getHazards());
            if (entry.getObjective() != null)
                data.setObjective(entry.getObjective());
            if (entry.getTheme() != null)
                data.setTheme(entry.getTheme());
            if (entry.getTime() != null)
                data.setTime(entry.getTime());
            if (entry.getSigil() != null)
                data.setSigil(entry.getSigil());
            data.write(crystal);
            crystal.setHoverName(new TextComponent(s));
            items.add(crystal);
        });
        lootInfo.add(LabeledLootInfo.of(items, (Component)new TextComponent("Challenge Crystals"), null));
        return lootInfo;
    }

    public static List<LabeledLootInfo> getFacetedFoci() {
        List<LabeledLootInfo> lootInfo = new ArrayList<>();
        List<ItemStack> items = new ArrayList<>();

        for(String tag : ModConfigs.VAULT_GEAR_TAG_CONFIG.getTags()) {
            ItemStack focus = new ItemStack(ModItems.FACETED_FOCUS);
            ReforgeTagModificationFocus.setModifierTag(focus, tag);
            items.add(focus);
        }

        lootInfo.add(LabeledLootInfo.of(items, new TextComponent("Faceted Foci"), null));

        return lootInfo;
    }

    public static List<LabeledLootInfo> getGearEnchantments() {
        List<LabeledLootInfo> lootInfo = new ArrayList<>();
        List<ItemStack> items = new ArrayList<>();


        for(Enchantment enchantment : ForgeRegistries.ENCHANTMENTS) {
            if(((VaultGearEnchantmentConfigAccessor)ModConfigs.VAULT_GEAR_ENCHANTMENT_CONFIG).getCosts().containsKey(enchantment)) {
                EnchantmentCost cost = ((VaultGearEnchantmentConfigAccessor)ModConfigs.VAULT_GEAR_ENCHANTMENT_CONFIG).getCosts().get(enchantment);
                if(cost.getItems().get(0).getItem().equals(Blocks.COMMAND_BLOCK.asItem())) {
                    continue;
                }

                if(enchantment.isCurse()) {
                    continue;
                }

                ItemStack bookStack = EnchantedBookItem.createForEnchantment(new EnchantmentInstance(enchantment, cost.getLevels()));
                items.add(formatEnchantmentCost(bookStack, cost.getItems()));
            }
        }

        lootInfo.add(LabeledLootInfo.of(items, new TextComponent("Vault Enchanter Enchantments"), null));

        return lootInfo;
    }
    private static void addNonZeroSortedByRarity(Map<VaultRarity, Double> vaultRarityDoubleMap, ItemStack displayStack, List<ItemStack> itemList){
        vaultRarityDoubleMap.entrySet().stream().sorted(Map.Entry.comparingByValue()).forEach(((entry) -> {
            if (entry.getValue() > 0) {
                itemList.add(formatChestMetaValue(displayStack, entry.getKey(), entry.getValue()));
            }
        }));
    }

    public static List<LabeledLootInfo> getChestMetaValues() {
        List<LabeledLootInfo> lootInfo = new ArrayList<>();
        List<ItemStack> items = new ArrayList<>();

        ((VaultMetaChestConfigAccessor)ModConfigs.VAULT_CHEST_META).getCatalystChances().forEach((block, vaultRarityDoubleMap) -> {
            ItemStack stack = new ItemStack(block);
            addNonZeroSortedByRarity(vaultRarityDoubleMap, stack, items);
        });

        lootInfo.add(LabeledLootInfo.of(items, new TextComponent("Catalyst Fragment Chance - Level " + ModConfigs.VAULT_CHEST_META.getCatalystMinLevel()), null));

        return lootInfo;
    }

    public static List<LabeledLootInfo> getSoulValues() {
        List<LabeledLootInfo> lootInfo = new ArrayList<>();
        List<ItemStack> items = new ArrayList<>();

        ModConfigs.VAULT_DIFFUSER.getDiffuserOutputMap().forEach((id, value) -> {

            if(ForgeRegistries.ITEMS.containsKey(id)) {
                Item item = ForgeRegistries.ITEMS.getValue(id);
                items.add(new ItemStack(item));
            }
            else if(ForgeRegistries.BLOCKS.containsKey(id)) {
                Block block = ForgeRegistries.BLOCKS.getValue(id);
                items.add(new ItemStack(block));
            }
        });
        lootInfo.addAll(LabeledLootInfo.pages(items, new TextComponent("Soul Values"), null));


        return lootInfo;
    }

    public static List<LabeledLootInfo> getBoosterPacks() {
        List<LabeledLootInfo> lootInfo = new ArrayList<>();
        List<ItemStack> boosterPacks = new ArrayList<>();
        ModConfigs.BOOSTER_PACK.getValues().forEach(((s, boosterPackEntry) -> {
            ItemStack boosterPack = new ItemStack(ModItems.BOOSTER_PACK);
            BoosterPackItem.setId(boosterPack, s);
            boosterPacks.add(formatBoosterPack(boosterPack, s));
        }));

        lootInfo.add(LabeledLootInfo.of(boosterPacks, new TextComponent("Booster Packs"), null));
        return lootInfo;
    }

    public static List<LabeledLootInfo> getCardDecks() {
        List<LabeledLootInfo> lootInfo = new ArrayList<>();
        List<ItemStack> cardDecks = new ArrayList<>();
        ((CardDeckConfigAccessor)ModConfigs.CARD_DECK).getValues().forEach(((s, entry) -> {
            ItemStack cardDeck = new ItemStack(ModItems.CARD_DECK);
            CardDeckItem.setId(cardDeck, s);
            cardDecks.add(cardDeck);
        }));

        lootInfo.add(LabeledLootInfo.of(cardDecks, new TextComponent("Card Decks"), null));
        return lootInfo;
    }

    public static List<LabeledLootInfo> getUniqueGear() {
        List<LabeledLootInfo> lootInfo = new ArrayList<>();
        List<ItemStack> uniqueGearPieces = new ArrayList<>();
        ModConfigs.UNIQUE_GEAR.getRegistry().forEach(((resourceLocation, entry) -> {
            ItemStack uniqueGearPiece = new ItemStack(entry.getItem());
            VaultGearData data = VaultGearData.read(uniqueGearPiece);
            data.setRarity(VaultGearRarity.UNIQUE);
            data.createOrReplaceAttributeValue(ModGearAttributes.UNIQUE_ITEM_KEY, entry.getId());
            data.write(uniqueGearPiece);
            GearRollHelper.initializeGear(uniqueGearPiece);
            uniqueGearPieces.add(uniqueGearPiece);
        }));

        lootInfo.addAll(LabeledLootInfo.pages(uniqueGearPieces, new TextComponent("Unique Gear"), null));
        return lootInfo;
    }

    public static List<LabeledLootInfo> getDeckSockets() {
        List<LabeledLootInfo> lootInfo = new ArrayList<>();
        // TODO: new sockets without modifiers?
//        ((DeckModifiersConfigAccessor)ModConfigs.DECK_MODIFIERS).getPools().forEach(((s, entries) -> {
//            List<ItemStack> deckSockets = new ArrayList<>();
//
//            int totalWeight = (int) entries.getTotalWeight();
//            entries.forEach((string, weight) -> {
//                ItemStack deckSocket = new ItemStack(ModItems.DECK_SOCKET);
//
//                DeckModifier<?> mod = ModConfigs.DECK_MODIFIERS.getById(string).orElse(null);
//                if(mod == null) {
//                    deckSockets.add(formatItemStack(new ItemStack(Blocks.BARRIER), 1, 1, weight, totalWeight, 1));
//                    return;
//                }
//
//                DeckSocketItem.setDeckModifier(deckSocket, mod);
//
//                if(deckSocket.getItem() instanceof DeckSocketItem deckSocketItem) {
//                    deckSocketItem.initialize(deckSocket, ChunkRandom.any());
//                }
//
//
//                deckSockets.add(formatDeckCore(deckSocket, 1, 1, weight, totalWeight, 1, mod.getId()));
//
//            });
//
//
//            lootInfo.add(LabeledLootInfo.of(deckSockets, new TextComponent(StringUtils.convertToTitleCase(s) + " Pool"), null));
//        }));
//
//        List<ItemStack> deckSockets = new ArrayList<>();
//
//        ModConfigs.DECK_MODIFIERS.getValues().forEach((s, deckModifier) -> {
//
//            ItemStack deckSocket = new ItemStack(ModItems.DECK_SOCKET);
//
//            DeckSocketItem.setDeckModifier(deckSocket, deckModifier);
//
//            if(deckSocket.getItem() instanceof DeckSocketItem deckSocketItem) {
//                deckSocketItem.initialize(deckSocket, ChunkRandom.any());
//            }
//
//            deckSockets.add(deckSocket);
//        });
//
//        lootInfo.add(LabeledLootInfo.of(deckSockets, new TextComponent("All Deck Cores"), null));


        return lootInfo;
    }



    public static List<LabeledLootInfo> getTemporalRelics() {
        List<LabeledLootInfo> lootInfo = new ArrayList<>();
        ((TemporalShardConfigAccessor)ModConfigs.TEMPORAL_SHARD).getModifiers().forEach((level) -> {
            List<ItemStack> augments = new ArrayList<>();
            AtomicInteger totalWeight = new AtomicInteger();
            level.entries.forEach(modifierEntry -> {
                modifierEntry.modifiers.forEach((weightedModifier, aDouble) -> {
                    totalWeight.getAndAdd(aDouble.intValue());
                });
                modifierEntry.modifiers.forEach((weightedModifier, aDouble) -> {
                    if(aDouble > 0) {
                        ItemStack temporalRelic = createTemporalRelicStack(weightedModifier.modifier, weightedModifier.duration);
                        augments.add(formatItemStack(temporalRelic, 1, 1, aDouble, totalWeight.get(), 1));
                    }
                });
            });
            lootInfo.add(LabeledLootInfo.of(augments, new TextComponent("Level " + level.level), null));
        });
        return lootInfo;
    }

    private static List<ItemStack> processLootTableEntry(LootTable.Entry entry, @Nullable String rollText) {
        LootPool pool = entry.getPool();
        List<ItemStack> loot = processLootPool(pool, rollText, (double)1.0F);
        return new ArrayList<>(loot);
    }

    private static List<ItemStack> processLootPool(LootPool pool, String rollText, Double weightMultiplier) {
        List<ItemStack> stacks = new ArrayList<>();
        iskallia.vault.core.util.WeightedList<Object> children = pool.getChildren();

        for(Map.Entry<Object, Double> entry : children.entrySet()) {
            Object k = entry.getKey();
            Double weight = (Double)entry.getValue();
            if (k instanceof LootPool lootpool) {
                List<ItemStack> nestedStacks = processLootPool(lootpool, rollText, weight / children.getTotalWeight());
                stacks.addAll(nestedStacks);
            }

            if (k instanceof ItemLootEntry lootEntry) {
                ItemStack is = new ItemStack(lootEntry.getItem());
                CompoundTag nbt = lootEntry.getNbt();
                if (nbt != null) {
                    is.setTag(nbt.copy());
                }

                is = formatItemStack(is, lootEntry.getCount().getMin(), lootEntry.getCount().getMax(), weightMultiplier * weight, children.getTotalWeight(), (Integer)null, rollText);
                stacks.add(is);
            }
        }

        return stacks;
    }

    public static List<LabeledLootInfo> getRoyaleLoot() {
        List<LabeledLootInfo> lootInfo = new ArrayList<>();
        ModConfigs.ROYALE_LOOT.presets.forEach((resourceLocation, aDouble) -> {
            List<ItemStack> tableStacks = new ArrayList<>();
            LootTable lootTable = VaultRegistry.LOOT_TABLE.getKey(resourceLocation).get(Version.latest());
            lootTable.getEntries().forEach(entry -> {
                    tableStacks.addAll(processLootTableEntry(entry, null));
            });
            lootInfo.add(LabeledLootInfo.of(tableStacks, new TextComponent(ResourceLocUtils.formatReadableName(resourceLocation)), null));
        });

        return lootInfo;
    }

    public static List<LabeledLootInfo> getCompanionRelics() {
        List<LabeledLootInfo> lootInfo = new ArrayList<>();
        ModConfigs.COMPANION_RELICS.pools.forEach((level, pool) -> {
            List<ItemStack> relics = new ArrayList<>();
            AtomicInteger totalWeight = new AtomicInteger();
            pool.forEach(relicEntry -> {
                ((CompanionRelicPoolAccessor)relicEntry).getPool().forEach((weightedModifier, aDouble) -> {
                    totalWeight.getAndAdd(aDouble.intValue());
                });
                ((CompanionRelicPoolAccessor) relicEntry).getPool().forEach((weightedModifier, aDouble) -> {
                    if(aDouble > 0) {
                        CompanionRelicsConfig.ResolvedEntry resolvedEntry = weightedModifier.resolve(relicEntry.getLevel(), ChunkRandom.ofNanoTime());
                        ItemStack companionRelic = CompanionRelicItem.create(resolvedEntry.getModifiers(), resolvedEntry.getModel().getMin());
                        relics.add(formatItemStack(companionRelic, 1, 1, aDouble, totalWeight.get(), 1));
                    }
                });
                lootInfo.add(LabeledLootInfo.of(relics, new TextComponent(ResourceLocUtils.formatReadableName(level) + " - Level " + relicEntry.getLevel()), null));
            });
        });
        return lootInfo;
    }

    public static List<LabeledLootInfo> getThemesPerLevel() {
        List<LabeledLootInfo> lootInfo = new ArrayList<>();
        ModConfigs.VAULT_CRYSTAL.THEMES.forEach((key1, value1) -> {
            value1.forEach(themeEntry -> {
                List<ItemStack> augments = new ArrayList<>();
                AtomicInteger totalWeight = new AtomicInteger();
                themeEntry.pool.forEach((key, value) -> {
                    totalWeight.getAndAdd(value.intValue());
                });
                if(themeEntry.seasonalWeights != null) {
                    themeEntry.seasonalWeights.forEach((resourceLocation, seasonalWeights) -> {
                        totalWeight.getAndAdd((int) seasonalWeights.getAdditionalWeight(LocalDate.now()));
                    });
                }
                themeEntry.pool.forEach((key, value) -> {
                    boolean isSeasonalTheme = themeEntry.seasonalWeights != null && themeEntry.seasonalWeights.containsKey(key);
                    if (value > 0 && !isSeasonalTheme) {
                        ItemStack currentAugment = AugmentItem.create(key);
                        augments.add(formatItemStack(currentAugment, 1, 1, value, totalWeight.get(), null));
                    }
                    else if(isSeasonalTheme) {
                        ItemStack currentAugment = AugmentItem.create(key);
                        VaultCrystalConfig.ThemeEntry.SeasonalWeights weights = themeEntry.seasonalWeights.get(key);
                        double additionalWeight = weights.getAdditionalWeight(LocalDate.now());
                        StringBuilder builder = new StringBuilder();
                        builder.append("Seasonal");
                        weights.ranges.forEach(dateRangeWeight -> {
                            builder.append("\n").append(dateRangeWeight.from).append(" - ").append(dateRangeWeight.to).append(" (").append(dateRangeWeight.getWeight(LocalDate.now())).append(")");
                        });
                        augments.add(formatItemStack(currentAugment, 1, 1, value + additionalWeight, totalWeight.get(), null, builder.toString()));
                    }
                });
                lootInfo.add(LabeledLootInfo.of(augments, new TextComponent(ResourceLocUtils.formatReadableName(key1) + " - Level " + themeEntry.level), null));
            });
        });
        return lootInfo;
    }

    public static List<LabeledLootInfo> getObjectivesPerLevel() {
        List<LabeledLootInfo> lootInfo = new ArrayList<>();
        ModConfigs.VAULT_CRYSTAL.OBJECTIVES.forEach((key1, value1) -> {
            value1.forEach(objectiveEntry -> {
                    List<ItemStack> augments = new ArrayList<>();
                    AtomicInteger totalWeight = new AtomicInteger();
                    if(objectiveEntry.pool.size() > 1) {
                        objectiveEntry.pool.forEach((key, value) -> totalWeight.getAndAdd(value.intValue()));
                        objectiveEntry.pool.forEach((key, value) -> {
                            if (value > 0 || key1.equals(VaultMod.id("default"))) {
                                ItemStack sealStack;
                                if(LoadingModList.get().getModFileById("woldsvaults") != null) {
                                    sealStack = WoldsSealHelper.getSealFromObjective(key);
                                }
                                else {
                                    sealStack = VaultSealHelper.getSealFromObjective(key);
                                }
                                augments.add(formatItemStack(sealStack, 1, 1, value, totalWeight.get(), 1));
                            }
                        });
                        lootInfo.add(LabeledLootInfo.of(augments, new TextComponent(ResourceLocUtils.formatReadableName(key1) + " - Level " + objectiveEntry.level), null));
                    }
            });
        });
        return lootInfo;
    }

    public static List<LabeledLootInfo> getModifierPoolsPerLevel() {
        List<LabeledLootInfo> lootInfo = new ArrayList<>();
        ModConfigs.VAULT_MODIFIER_POOLS.pools.forEach((key1, value1) -> {
            value1.forEach(poolEntry -> {
                List<ItemStack> augments = new ArrayList<>();
                AtomicInteger totalWeight = new AtomicInteger();
                poolEntry.entries.forEach(entry -> {
                    entry.pool.forEach((modifier, weight) -> {
                        totalWeight.getAndAdd(weight.intValue());
                    });
                });
                poolEntry.entries.forEach(entry -> {
                    entry.pool.forEach((modifier, weight) -> {
                        if(weight > 0) {
                            if(modifier.equals(VaultMod.id("dummy")) || modifier.equals(VaultMod.id("empty"))) {
                                augments.add(formatItemStack(ItemStack.EMPTY, entry.min, entry.max, weight, totalWeight.get(), null));
                            }
                            else {
                                ItemStack modifierStack = createModifierItemStack(modifier);
                                augments.add(formatItemStack(modifierStack, entry.min, entry.max, weight, totalWeight.get(), null));
                            }
                        }
                    });
                });
                lootInfo.add(LabeledLootInfo.of(augments, new TextComponent(ResourceLocUtils.formatReadableName(key1) + " - Level " + poolEntry.level), null));
            });
        });
        return lootInfo;
    }

    public static List<LabeledLootInfo> getInscriptionPoolsPerLevel() {
        List<LabeledLootInfo> lootInfo = new ArrayList<>();
        ModConfigs.INSCRIPTION.pools.forEach((key1, value1) -> {
            value1.forEach(poolEntry -> {
                if(((InscriptionConfigPoolAccessor)poolEntry).getPool() == null ||  ((InscriptionConfigPoolAccessor)poolEntry).getPool().isEmpty()) {
                    return;
                }

                if(((InscriptionConfigPoolAccessor)poolEntry).getPool().size() <= 1) {
                    return;
                }


                List<ItemStack> augments = new ArrayList<>();

                int totalWeight = (int) ((InscriptionConfigPoolAccessor)poolEntry).getPool().getTotalWeight();


                ((InscriptionConfigPoolAccessor)poolEntry).getPool().forEach((entry, weight) -> {
                    if(weight > 0) {
                        if(entry == null) {
                            return;
                        }
                        InscriptionData inscriptionData = InscriptionData.empty();
                        inscriptionData.setSize(((InscriptionConfigEntryAccessor)entry).getSize().getMin());
                        inscriptionData.setModel(((InscriptionConfigEntryAccessor)entry).getModel().getMin());
                        inscriptionData.setColor(((InscriptionConfigEntryAccessor)entry).getColor());
                        ((InscriptionConfigEntryAccessor) entry).getEntries().forEach(inscriptionData::add);
                        ItemStack inscriptionStack = new ItemStack(ModItems.INSCRIPTION);
                        inscriptionData.write(inscriptionStack);
                        augments.add(formatItemStack(inscriptionStack, 1, 1, weight, totalWeight, null));
                    }
                });
                lootInfo.add(LabeledLootInfo.of(augments, new TextComponent(ResourceLocUtils.formatReadableName(key1) + " - Level " + poolEntry.getLevel()), null));
            });
        });
        return lootInfo;
    }

    private static List<ItemStack> inscriptionsFromTemplatePool(ResourceLocation templatePoolId, int inscriptionColor) {
        TemplatePoolKey templatePoolKey = VaultRegistry.TEMPLATE_POOL.getKey(templatePoolId);
        if(templatePoolKey == null) {
            return List.of();
        }

        TemplatePool rooms = templatePoolKey.get(Version.latest());
        List<ItemStack> inscriptions = new ArrayList<>();

        int totalWeight = (int) rooms.getChildren().getTotalWeight();
        rooms.getChildren().forEach(((o, aDouble) -> {
            TemplateEntry entry = (TemplateEntry) o;
            ItemStack inscription = new ItemStack(ModItems.INSCRIPTION);
            InscriptionData inscriptionData = InscriptionData.empty();

            if(entry instanceof IndirectTemplateEntry indirectTemplateEntry) {
                inscriptionData.add(indirectTemplateEntry.getReferenceId(), 1, inscriptionColor);
                if(ModConfigs.INSCRIPTION.poolToModel.containsKey(indirectTemplateEntry.getReferenceId())) {
                    inscriptionData.setModel(ModConfigs.INSCRIPTION.getModel(indirectTemplateEntry.getReferenceId()));
                }
            }
            else if(entry instanceof DirectTemplateEntry directTemplateEntry) {
                inscriptionData.add(directTemplateEntry.getTemplate().getId(), 1, inscriptionColor);
                if(ModConfigs.INSCRIPTION.poolToModel.containsKey(directTemplateEntry.getTemplate().getId())) {
                    inscriptionData.setModel(ModConfigs.INSCRIPTION.getModel(directTemplateEntry.getTemplate().getId()));

                }
            }

            inscriptionData.setSize(10);
            inscriptionData.setColor(inscriptionColor);
            inscriptionData.write(inscription);
            inscriptions.add(formatItemStack(inscription, 1, 1, aDouble, totalWeight, null));
        }));

        return inscriptions;
    }

    private static final Map<ResourceLocation, Integer> TEMPLATE_POOLS = Map.of(VaultMod.id("vault/rooms/omega_rooms"), 7012096, VaultMod.id("vault/rooms/challenge_rooms"), 15769088);

    public static List<LabeledLootInfo> getRoomPools() {
        List<LabeledLootInfo> lootInfo = new ArrayList<>();

        TEMPLATE_POOLS.forEach(((resourceLocation, integer) -> {
            lootInfo.add(LabeledLootInfo.of(inscriptionsFromTemplatePool(resourceLocation, integer), new TextComponent(ResourceLocUtils.formatReadableName(resourceLocation)), null));
        }));

        return lootInfo;
    }

    public static List<LabeledLootInfo> getValidVaultPortalBlocks() {
        List<LabeledLootInfo> lootInfo = new ArrayList<>();

        List<ItemStack> blocks = new ArrayList<>();

        Arrays.stream(ModConfigs.VAULT_PORTAL.getValidFrameBlocks()).toList().forEach(s -> {
            blocks.add(new ItemStack(s));
        });

        lootInfo.add(LabeledLootInfo.of(blocks, new TextComponent("Vault Portal Blocks"), null));

        return lootInfo;
    }

    public static List<LabeledLootInfo> getAbilityScrolls() {
        List<LabeledLootInfo> lootInfo = new ArrayList<>();

        List<ItemStack> scrolls = new ArrayList<>();

        AtomicInteger abilityTotalWeight = new AtomicInteger();

        ((SkillScrollConfigAccessor)ModConfigs.SKILL_SCROLLS).getAbilities().forEach((s, number) -> {
            abilityTotalWeight.getAndAdd((Integer) number);
        });

        ((SkillScrollConfigAccessor)ModConfigs.SKILL_SCROLLS).getAbilities().forEach((s, number) -> {
            ItemStack scrollStack = new ItemStack(ModItems.ABILITY_SCROLL);
            scrollStack.getOrCreateTag().putString("Ability", s);
            scrolls.add(formatItemStack(scrollStack, 1, 1, (int)number, abilityTotalWeight.get(), null));
        });

        lootInfo.add(LabeledLootInfo.of(scrolls, new TextComponent("Ability Scrolls"), null));

        return lootInfo;
    }

    public static List<LabeledLootInfo> getTalentScrolls() {
        List<LabeledLootInfo> lootInfo = new ArrayList<>();

        List<ItemStack> scrolls = new ArrayList<>();

        AtomicInteger abilityTotalWeight = new AtomicInteger();

        ((SkillScrollConfigAccessor)ModConfigs.SKILL_SCROLLS).getTalents().forEach((s, number) -> {
            abilityTotalWeight.getAndAdd((Integer) number);
        });

        ((SkillScrollConfigAccessor)ModConfigs.SKILL_SCROLLS).getTalents().forEach((s, number) -> {
            ItemStack scrollStack = new ItemStack(ModItems.TALENT_SCROLL);
            scrollStack.getOrCreateTag().putString("Talent", s);
            scrolls.add(formatItemStack(scrollStack, 1, 1, (int)number, abilityTotalWeight.get(), null));
        });

        lootInfo.add(LabeledLootInfo.of(scrolls, new TextComponent("Talent Scrolls"), null));

        return lootInfo;
    }

    public static List<LabeledLootInfo> getRoyalePresets() {
        List<LabeledLootInfo> lootInfo = new ArrayList<>();

        ModConfigs.PRESET_CONFIG.LEVELS.forEach(level -> {
            level.skillPresets.forEach((preset, aDouble) -> {
                List<ItemStack> presetItems = new ArrayList<>();
                preset.abilities.forEach(skillEntry -> {
                    ItemStack abilityScroll = new ItemStack(ModItems.ABILITY_SCROLL);
                    abilityScroll.getOrCreateTag().putString("Ability", skillEntry.getId());
                    presetItems.add(formatItemStack(abilityScroll, skillEntry.level.getMin(), skillEntry.level.getMax(), 0, 0));
                });
                preset.talents.forEach(skillEntry -> {
                    ItemStack talentScroll = new ItemStack(ModItems.TALENT_SCROLL);
                    talentScroll.getOrCreateTag().putString("Talent", skillEntry.getId());
                    presetItems.add(formatItemStack(talentScroll, skillEntry.level.getMin(), skillEntry.level.getMax(), 0, 0));
                });
                lootInfo.add(LabeledLootInfo.of(presetItems, new TextComponent(preset.name + " - Level " + level.level), null));
            });
        });

        return lootInfo;
    }



    public static List<LabeledLootInfo> getTrinkets() {
        List<LabeledLootInfo> lootInfo = new ArrayList<>();

        AtomicInteger totalWeight = new AtomicInteger(0);

        List<ItemStack> trinkets = new ArrayList<>();

        ModConfigs.TRINKET.TRINKETS.forEach((resourceLocation, trinket) -> {
            totalWeight.getAndAdd(trinket.getWeight());
        });

        ModConfigs.TRINKET.TRINKETS.forEach((resourceLocation, trinket) -> {
            ItemStack trinketStack = TrinketItem.createBaseTrinket(TrinketEffectRegistry.getEffect(resourceLocation));
            trinkets.add(formatItemStack(trinketStack, 1, 1, trinket.getWeight(), totalWeight.get(), null));
        });

        lootInfo.add(LabeledLootInfo.of(trinkets, new TextComponent("Trinkets"), null));

        return lootInfo;
    }

    public static List<LabeledLootInfo> getPrebuiltTools() {
        List<LabeledLootInfo> lootInfo = new ArrayList<>();

        List<ItemStack> tools = new ArrayList<>();

        ModConfigs.PRE_BUILT_TOOLS.getKeys().forEach((key) -> {
            ItemStack toolStack = ModItems.TOOL.defaultItem();
            toolStack.getOrCreateTag().putString("vaultPrebuiltTool", key);
            if(toolStack.getItem() instanceof ToolItem toolItem) {
                toolItem.initialize(toolStack, ChunkRandom.ofNanoTime());
                VaultGearData data = ToolGearData.read(toolStack);
                data.setState(VaultGearState.IDENTIFIED);
                data.write(toolStack);
            }
            tools.add(toolStack);
        });

        lootInfo.add(LabeledLootInfo.of(tools, new TextComponent("Prebuilt Tools"), null));

        return lootInfo;
    }

    public static List<LabeledLootInfo> getCatalystModifierPoolsPerLevel() {
        List<LabeledLootInfo> lootInfo = new ArrayList<>();
        ModConfigs.CATALYST.pools.forEach((key1, value1) -> {
            value1.forEach(poolEntry -> {
                if(((CatalystConfigPoolAccessor)poolEntry).getPool() == null ||  ((CatalystConfigPoolAccessor)poolEntry).getPool().isEmpty()) {
                    return;
                }

                if(((CatalystConfigPoolAccessor)poolEntry).getPool().size() <= 1) {
                    return;
                }


                List<ItemStack> augments = new ArrayList<>();

                int totalWeight = (int) ((CatalystConfigPoolAccessor)poolEntry).getPool().getTotalWeight();


                ((CatalystConfigPoolAccessor)poolEntry).getPool().forEach((entry, weight) -> {
                    if(weight > 0) {
                        if(entry == null) {
                            return;
                        }
                        ItemStack catalystStack = InfusedCatalystItem.create(((CatalystConfigEntryAccessor)entry).getSize().getMin(), ((CatalystConfigEntryAccessor)entry).getModifiers());
                        catalystStack.getOrCreateTag().putInt("model", ((CatalystConfigEntryAccessor) entry).getModel());
                        augments.add(formatItemStack(catalystStack, 1, 1, weight, totalWeight, null));
                    }
                });
                lootInfo.add(LabeledLootInfo.of(augments, new TextComponent(ResourceLocUtils.formatReadableName(key1) + " - Level " + poolEntry.getLevel()), null));
            });
        });
        return lootInfo;
    }

    public static ItemStack createModifierItemStack(ResourceLocation modifierId) {
        ItemStack modifierItem = new ItemStack(ModItems.VAULT_MODIFIER);
        modifierItem.getOrCreateTag().putString("Modifier", modifierId.toString());
        return modifierItem;
    }


    public static ItemStack createTemporalRelicStack(ResourceLocation modifierId, int duration) {
        ItemStack modifierItem = new ItemStack(ModItems.TEMPORAL_SHARD);
        TemporalShardItem.setModifierData(modifierItem, modifierId, duration);
        AttributeGearData data = AttributeGearData.read(modifierItem);
        data.createOrReplaceAttributeValue(ModGearAttributes.STATE, VaultGearState.IDENTIFIED);
        data.write(modifierItem);
        return modifierItem;
    }

    protected static ItemStack formatDeckCore(ItemStack item, int amountMin, int amountMax, double weight, double totalWeight, @Nullable Integer amount, String deckModId) {
        ItemStack result = item.copy();
        if (item.isEmpty()) {
            result = new ItemStack(Items.BARRIER);
            result.setHoverName(new TextComponent("Nothing"));
        }
        else if(item.getItem() instanceof BlockItem blockItem && blockItem.getBlock().equals(Blocks.BARRIER)) {
            result.setHoverName(new TextComponent("Invalid Entry"));
        }

        result.setCount(amount == null ? amountMax : amount);
        double chance = weight / totalWeight * (double)100.0F;
        CompoundTag nbt = result.getOrCreateTagElement("display");
        ListTag list = nbt.getList("Lore", 8);
        MutableComponent chanceLabel = new TextComponent("Chance: ");
        chanceLabel.append(String.format("%.2f", chance));
        chanceLabel.append("%");
        list.add(StringTag.valueOf(Component.Serializer.toJson(chanceLabel.withStyle(ChatFormatting.YELLOW))));
        if (amountMin != amountMax) {
            MutableComponent countLabel = new TextComponent(amount == null ? "Count: " : "Cost: ");
            countLabel.append(amountMin + " - " + amountMax);
            list.add(StringTag.valueOf(Component.Serializer.toJson(countLabel)));
        }

        list.add(StringTag.valueOf(Component.Serializer.toJson(new TextComponent("Rolls: ").withStyle(ChatFormatting.AQUA))));
        DeckModifier<?> mod = ModConfigs.DECK_MODIFIERS.getById(deckModId).orElse(null);
        if(mod == null) {
            return result;
        }

        mod.getConfig().modifierRolls.forEach((s, rollVariant) -> {
            list.add(StringTag.valueOf(Component.Serializer.toJson(new TextComponent(s).withStyle(ChatFormatting.YELLOW))));
            list.add(StringTag.valueOf(Component.Serializer.toJson(new TextComponent("Min: ").withStyle(ChatFormatting.GREEN).append(new TextComponent(String.valueOf(rollVariant.roll.getMin()))))));
            list.add(StringTag.valueOf(Component.Serializer.toJson(new TextComponent("Max: ").withStyle(ChatFormatting.GREEN).append(new TextComponent(String.valueOf(rollVariant.roll.getMax()))))));
            list.add(StringTag.valueOf(Component.Serializer.toJson(new TextComponent(""))));
        });

        nbt.put("Lore", list);
        return result;
    }

    protected static ItemStack formatItemStack(ItemStack item, int amountMin, int amountMax, double weight, double totalWeight, @Nullable Integer amount) {
        return formatItemStack(item, amountMin, amountMax, weight, totalWeight, amount, (String)null);
    }

    private static ItemStack formatItemStack(ItemStack item, int amountMin, int amountMax, double weight, double totalWeight, @Nullable Integer amount, @Nullable String rollText) {
        ItemStack result = item.copy();
        if (item.isEmpty()) {
            result = new ItemStack(Items.BARRIER);
            result.setHoverName(new TextComponent("Nothing"));
        }
        else if(item.getItem() instanceof BlockItem blockItem && blockItem.getBlock().equals(Blocks.BARRIER)) {
            result.setHoverName(new TextComponent("Invalid Entry"));
        }

        result.setCount(amount == null ? amountMax : amount);
        double chance = weight / totalWeight * (double)100.0F;
        CompoundTag nbt = result.getOrCreateTagElement("display");
        ListTag list = nbt.getList("Lore", 8);
        MutableComponent chanceLabel = new TextComponent("Chance: ");
        chanceLabel.append(String.format("%.2f", chance));
        chanceLabel.append("%");
        list.add(StringTag.valueOf(Component.Serializer.toJson(chanceLabel.withStyle(ChatFormatting.YELLOW))));
        if (amountMin != amountMax) {
            MutableComponent countLabel = new TextComponent(amount == null ? "Count: " : "Cost: ");
            countLabel.append(amountMin + " - " + amountMax);
            list.add(StringTag.valueOf(Component.Serializer.toJson(countLabel)));
        }

        if (rollText != null) {
            MutableComponent rollLabel = new TextComponent(rollText);
            list.add(StringTag.valueOf(Component.Serializer.toJson(rollLabel.withStyle(ChatFormatting.DARK_AQUA))));
        }

        nbt.put("Lore", list);
        return result;
    }

    private static ItemStack formatChestMetaValue(ItemStack item, VaultRarity rarity, double chance) {
        ItemStack result = item.copy();
        if (item.isEmpty()) {
            result = new ItemStack(Items.BARRIER);
            result.setHoverName(new TextComponent("Nothing"));
        }
        CompoundTag nbt = result.getOrCreateTagElement("display");
        ListTag list = nbt.getList("Lore", 8);
        MutableComponent soulLabel = new TextComponent("Rarity: ");
        soulLabel.append(String.format("%s", rarity));
        list.add(StringTag.valueOf(Component.Serializer.toJson(soulLabel.withStyle(rarity.color))));
        MutableComponent chanceLabel = new TextComponent("Chance: ");
        chanceLabel.append(String.format("%.2f", chance * 100));
        chanceLabel.append("%");
        list.add(StringTag.valueOf(Component.Serializer.toJson(chanceLabel.withStyle(ChatFormatting.YELLOW))));
        nbt.put("Lore", list);
        return result;
    }

    private static ItemStack formatEnchantmentCost(ItemStack item, List<ItemStack> costItems) {
        ItemStack result = item.copy();
        if (item.isEmpty()) {
            result = new ItemStack(Items.BARRIER);
            result.setHoverName(new TextComponent("Nothing"));
        }
        CompoundTag nbt = result.getOrCreateTagElement("display");
        ListTag list = nbt.getList("Lore", 8);
        costItems.forEach(itemStack -> {
            MutableComponent costLabel = new TextComponent(itemStack.getCount() + "x ");
            costLabel.append(itemStack.getHoverName());
            list.add(StringTag.valueOf(Component.Serializer.toJson(costLabel.withStyle(itemStack.getHoverName().getStyle()))));

        });
        nbt.put("Lore", list);
        return result;
    }

    private static ItemStack formatBoosterPack(ItemStack item, String boosterPackId) {
        ItemStack result = item.copy();
        if (item.isEmpty()) {
            result = new ItemStack(Items.BARRIER);
            result.setHoverName(new TextComponent("Nothing"));
        }
        CompoundTag nbt = result.getOrCreateTagElement("display");
        ListTag list = nbt.getList("Lore", 8);
        BoosterPackConfig.BoosterPackEntry entry = ModConfigs.BOOSTER_PACK.getValues().get(boosterPackId);
        double totalColorWeight =  ((BoosterPackEntryAccessor)entry).getColor() != null ? ((BoosterPackEntryAccessor)entry).getColor().getTotalWeight() : 1;
        double totalRollWeight =  ((BoosterPackEntryAccessor)entry).getRolls() != null ? ((BoosterPackEntryAccessor)entry).getRolls().getTotalWeight() : 1;
        double totalTierWeight =  ((BoosterPackEntryAccessor)entry).getRolls() != null ? ((BoosterPackEntryAccessor)entry).getTiers().getTotalWeight() : 1;

        if(((BoosterPackEntryAccessor)entry).getRolls() != null) {
            MutableComponent rollHeader = new TextComponent("Rolls: ").withStyle(ChatFormatting.WHITE);
            list.add(StringTag.valueOf(Component.Serializer.toJson(rollHeader)));
            ((BoosterPackEntryAccessor)entry).getRolls().forEach((roll, aDouble) -> {
                MutableComponent rollLabel = new TextComponent(roll.toString());
                MutableComponent weightLabel = new TextComponent(String.format(" (%.2f%%)", aDouble/totalRollWeight * 100)).withStyle(ChatFormatting.YELLOW);
                rollLabel.append(weightLabel);
                list.add(StringTag.valueOf(Component.Serializer.toJson(rollLabel)));
            });
        }

        if(((BoosterPackEntryAccessor)entry).getTiers() != null) {
            list.add(StringTag.valueOf(Component.Serializer.toJson(new TextComponent(""))));
            MutableComponent rollHeader = new TextComponent("Tiers: ").withStyle(ChatFormatting.WHITE);
            list.add(StringTag.valueOf(Component.Serializer.toJson(rollHeader)));
            ((BoosterPackEntryAccessor)entry).getTiers().forEach((roll, aDouble) -> {
                MutableComponent rollLabel = new TextComponent(roll.toString());
                MutableComponent weightLabel = new TextComponent(String.format(" (%.2f%%)", aDouble/totalTierWeight * 100)).withStyle(ChatFormatting.YELLOW);
                rollLabel.append(weightLabel);
                list.add(StringTag.valueOf(Component.Serializer.toJson(rollLabel)));
            });
        }

        if(((BoosterPackEntryAccessor)entry).getColor() != null) {
            list.add(StringTag.valueOf(Component.Serializer.toJson(new TextComponent(""))));
            MutableComponent rollHeader = new TextComponent("Color: ").withStyle(ChatFormatting.WHITE);
            list.add(StringTag.valueOf(Component.Serializer.toJson(rollHeader)));
            ((BoosterPackEntryAccessor)entry).getColor().forEach((color, aDouble) -> {
                MutableComponent colorLabel = new TextComponent(color.name());
                switch(color) {
                    case RED -> colorLabel.withStyle(ChatFormatting.RED);
                    case BLUE -> colorLabel.withStyle(ChatFormatting.BLUE);
                    case YELLOW -> colorLabel.withStyle(ChatFormatting.YELLOW);
                    case GREEN -> colorLabel.withStyle(ChatFormatting.GREEN);
                }
                MutableComponent weightLabel = new TextComponent(String.format(" (%.2f%%)", aDouble/totalColorWeight * 100)).withStyle(ChatFormatting.YELLOW);
                colorLabel.append(weightLabel);
                list.add(StringTag.valueOf(Component.Serializer.toJson(colorLabel)));
            });
        }

        double totalWeight = entry.getCard() != null ? entry.getCard().getTotalWeight() : 1;
        if(entry.getCard() != null) {
            list.add(StringTag.valueOf(Component.Serializer.toJson(new TextComponent(""))));
            MutableComponent rollHeader = new TextComponent("Type: ").withStyle(ChatFormatting.WHITE);
            list.add(StringTag.valueOf(Component.Serializer.toJson(rollHeader)));
            entry.getCard().forEach((cards, aDouble) -> {
                cards.forEach(cardConfig -> {
                    MutableComponent cardLabel;
                    String modifier = cardConfig.getModifier();
                    cardLabel = switch (modifier) {
                        case "@default" -> new TextComponent("Stat").withStyle(ChatFormatting.RED);
                        case "@deluxe_stat" -> new TextComponent("Deluxe Stat").withStyle(ChatFormatting.DARK_RED);
                        case "@temporal" -> new TextComponent("Temporal").withStyle(ChatFormatting.LIGHT_PURPLE);
                        case "@deluxe_temporal" ->
                                new TextComponent("Deluxe Temporal").withStyle(ChatFormatting.DARK_PURPLE);
                        case "@resource" -> new TextComponent("Resource").withStyle(ChatFormatting.YELLOW);
                        case "@deluxe_resource" ->
                                new TextComponent("Deluxe Resource").withStyle(ChatFormatting.GOLD);
                        case "@scaling" -> new TextComponent("Scaling").withStyle(ChatFormatting.AQUA);
                        case "@arcane" -> new TextComponent("Arcane").withStyle(ChatFormatting.BLUE);
                        case "@knack" -> new TextComponent("Knack").withStyle(ChatFormatting.GREEN);
                        case "@deluxe_knack" ->
                                new TextComponent("Deluxe Knack").withStyle(ChatFormatting.DARK_GREEN);
                        default -> new TextComponent(modifier).withStyle(ChatFormatting.GRAY);
                    };

                    if(((CardConfigAccessor)cardConfig).getGroups() != null && ((CardConfigAccessor)cardConfig).getGroups().contains("Foil")) {
                        MutableComponent foilLabel = new TextComponent(" [Foil] ").withStyle(ChatFormatting.AQUA);
                        cardLabel.append(foilLabel);
                    }

                    MutableComponent weightLabel = new TextComponent(String.format(" (%.2f%%)", aDouble / totalWeight * 100)).withStyle(ChatFormatting.YELLOW);
                    cardLabel.append(weightLabel);
                    list.add(StringTag.valueOf(Component.Serializer.toJson(cardLabel)));
                });
            });
        }

        nbt.put("Lore", list);
        return result;
    }

    private static ItemStack formatItemStack(ItemStack item, int amountMin, int amountMax, double weight, double totalWeight) {
        return formatItemStack(item, amountMin, amountMax, weight, totalWeight, (Integer)null);
    }


    public static LabeledLootInfoRecipeCategory makeLabeledLootInfoCategory(IGuiHelper guiHelper, RecipeType<LabeledLootInfo> recipeType, ItemLike icon) {
        return new LabeledLootInfoRecipeCategory(guiHelper, recipeType, new ItemStack(icon), OUTPUT);
    }

    public static LabeledLootInfoRecipeCategory makeLabeledLootInfoCategory(IGuiHelper guiHelper, RecipeType<LabeledLootInfo> recipeType, ItemLike icon, Component title) {
        return new LabeledLootInfoRecipeCategory(guiHelper, recipeType, new ItemStack(icon), title, OUTPUT);
    }

    public static LabeledLootInfoRecipeCategory makeLabeledIngredientPoolCategory(IGuiHelper guiHelper, RecipeType<LabeledLootInfo> recipeType, ItemLike icon) {
        return new LabeledLootInfoRecipeCategory(guiHelper, recipeType, new ItemStack(icon), INPUT);
    }

    public static List<LabeledLootInfo> getCompanionRelicMetaValues() {
        List<LabeledLootInfo> lootInfo = new ArrayList<>();
        List<ItemStack> items = new ArrayList<>();
        ((CompanionRelicsConfigAccessor)ModConfigs.COMPANION_RELICS).getRelicChances().forEach((block, vaultRarityDoubleMap) -> {
            ItemStack stack = new ItemStack(block);
            addNonZeroSortedByRarity(vaultRarityDoubleMap, stack, items);
        });
        lootInfo.add(LabeledLootInfo.of(items, new TextComponent("Companion Relic Fragment Chances"), null));
        return lootInfo;
    }

    public static List<LabeledLootInfo> getCosmicDustChances() {
        List<LabeledLootInfo> lootInfo = new ArrayList<>();
        List<ItemStack> items = new ArrayList<>();
        ((CompanionRelicsConfigAccessor)ModConfigs.COMPANION_RELICS).getParticleChances().forEach((block, vaultRarityDoubleMap) -> {
            ItemStack stack = new ItemStack(block);
            addNonZeroSortedByRarity(vaultRarityDoubleMap, stack, items);
        });
        lootInfo.add(LabeledLootInfo.of(items, new TextComponent("Cosmic Dust Chances"), null));
        return lootInfo;
    }

    public static List<LabeledLootInfo> getAncientRelicChances() {
        List<LabeledLootInfo> lootInfo = new ArrayList<>();
        List<ItemStack> items = new ArrayList<>();
        ((CompanionRelicsConfigAccessor)ModConfigs.COMPANION_RELICS).getAncientRelicChances().forEach((block, vaultRarityDoubleMap) -> {
            ItemStack stack = new ItemStack(block);
            addNonZeroSortedByRarity(vaultRarityDoubleMap, stack, items);
        });
        lootInfo.add(LabeledLootInfo.of(items, new TextComponent("Ancient Relic Chances"), null));
        return lootInfo;
    }

    public static List<LabeledLootInfo> getCompanionModels() {
        List<LabeledLootInfo> lootInfo = new ArrayList<>();
        List<ItemStack> rollable = new ArrayList<>();
        List<ItemStack> unlockable = new ArrayList<>();
        List<ItemStack> reward = new ArrayList<>();
        PetModelRegistry.getAll().forEach((pet -> {
            var variants = pet.getVariants();
            for (PetHelper.PetVariant variant : variants) {
                ItemStack stack = new ItemStack(ModItems.COMPANION);
                CompanionItem.setPetSeries(stack, CompanionSeries.PET);
                CompanionItem.setPetType(stack, variant.type());
                CompanionItem.setPetName(stack, variant.displayName());
                CompanionItem.setOwnerName(stack, "");

                CompoundTag nbt = stack.getOrCreateTagElement("display");
                ListTag list = nbt.getList("Lore", 8);

                if (variant.getWeight() != 1) {
                    MutableComponent label = new TextComponent("weight: " + variant.getWeight()).withStyle(ChatFormatting.YELLOW);
                    list.add(StringTag.valueOf(Component.Serializer.toJson(label)));
                }

                nbt.put("Lore", list);
                if (!variant.requiresUnlock() && !variant.requiresRewards()) {
                    rollable.add(stack);
                }
                if (variant.requiresUnlock()) {
                    unlockable.add(stack);
                }
                if (variant.requiresRewards()) {
                    reward.add(stack);
                }
            }
        }));
        lootInfo.addAll(LabeledLootInfo.pages(rollable, new TextComponent("Random Roll"), null));
        lootInfo.addAll(LabeledLootInfo.pages(unlockable, new TextComponent("Unlockable"), null));
        lootInfo.addAll(LabeledLootInfo.pages(reward, new TextComponent("Stream Reward"), null));
        return lootInfo;
    }

    @Override
    public ResourceLocation getPluginUid() {
        return VHAPI.of("vhapi_jei_integration");
    }
}
