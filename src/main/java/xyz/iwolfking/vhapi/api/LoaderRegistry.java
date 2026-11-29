package xyz.iwolfking.vhapi.api;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.fml.common.Mod;
import xyz.iwolfking.vhapi.api.events.ConfigDataLoaderEvent;
import xyz.iwolfking.vhapi.api.events.VHAPIProcessorsEvent;
import xyz.iwolfking.vhapi.api.loaders.Processors;
import xyz.iwolfking.vhapi.api.loaders.lib.core.VaultConfigProcessor;
import xyz.iwolfking.vhapi.api.lib.core.processors.IConfigProcessor;
import xyz.iwolfking.vhapi.api.loaders.lib.core.GenFileProcessor;
import xyz.iwolfking.vhapi.api.loaders.lib.VHAPIDataLoader;
import xyz.iwolfking.vhapi.api.patches.ConfigPatchProcessor;
import xyz.iwolfking.vhapi.api.util.vhapi.VHAPILoggerUtils;

import java.util.*;

@Mod.EventBusSubscriber(modid = "vhapi", bus = Mod.EventBusSubscriber.Bus.FORGE)
public class LoaderRegistry {
    private static int ordinal = -1;
    private static int genOrdinal = -1;

    public static final Map<Integer, IConfigProcessor> CONFIG_PROCESSORS = new HashMap<>();
    public static final Map<Integer, IConfigProcessor> GEN_CONFIG_PROCESSORS = new HashMap<>();

    /**
     * All Gen file data loaders (found under gen/ file path)
     */
    public static final Map<ResourceLocation, GenFileProcessor<?>> GEN_FILE_LOADERS = new HashMap<>();

    /**
     * The main data loader that handles processing all custom vault configs.
     */
    public static final VHAPIDataLoader VHAPI_DATA_LOADER = new VHAPIDataLoader();

    public static void onAddListener(AddReloadListenerEvent event) {
        VHAPILoggerUtils.info("Registering VHAPI datapack listener!");
        event.addListener(VHAPI_DATA_LOADER);

        MinecraftForge.EVENT_BUS.post(new ConfigDataLoaderEvent.Finish(VHAPI_DATA_LOADER));
    }

    public static void addConfigProcessor(IConfigProcessor processor) {
        ordinal += 1;
        MinecraftForge.EVENT_BUS.addListener(processor::afterConfigsLoad);
        CONFIG_PROCESSORS.put(ordinal, processor);
    }

    public static void addGenConfigProcessor(IConfigProcessor processor) {
        genOrdinal += 1;
        MinecraftForge.EVENT_BUS.addListener(processor::afterGenConfigsRegistriesBuilt);
        GEN_CONFIG_PROCESSORS.put(genOrdinal, processor);
    }

    public static void initProcessors() {
        MinecraftForge.EVENT_BUS.post(new VHAPIProcessorsEvent.Init());

        addConfigProcessor(new ConfigPatchProcessor());

        for(VaultConfigProcessor<?> transmogProcessor : Processors.TransmogConfigProcessors.getStandardTransmogProcessors()) {
            addConfigProcessor(transmogProcessor);
        }

        addGenConfigProcessor(Processors.GenerationFileProcessors.GEN_PALETTE_LOADER);
        addGenConfigProcessor(Processors.GenerationConfigProcessors.PALETTES_CONFIG_LOADER);

        addGenConfigProcessor(Processors.GenerationFileProcessors.GEN_TEMPLATE_POOL_LOADER);
        addGenConfigProcessor(Processors.GenerationConfigProcessors.TEMPLATE_POOLS_CONFIG_LOADER);

        addGenConfigProcessor(Processors.GenerationFileProcessors.GEN_LOOT_TABLE_LOADER);
        addGenConfigProcessor(Processors.GenerationConfigProcessors.LOOT_TABLE_CONFIG_LOADER);

        addGenConfigProcessor(Processors.GenerationConfigProcessors.TEMPLATES_CONFIG_LOADER);

        addGenConfigProcessor(Processors.GenerationFileProcessors.GEN_THEME_LOADER);
        addGenConfigProcessor(Processors.GenerationConfigProcessors.THEME_CONFIG_LOADER);

        addConfigProcessor(Processors.RecipesConfigProcessors.CATALYST_RECIPES_LOADER);
        addConfigProcessor(Processors.RecipesConfigProcessors.CRYSTAL_SEAL_RECIPES_LOADER);
        addConfigProcessor(Processors.RecipesConfigProcessors.FORGED_FOCI_RECIPES_LOADER);
        addConfigProcessor(Processors.RecipesConfigProcessors.AUGMENT_RECIPES_LOADER);
        addConfigProcessor(Processors.RecipesConfigProcessors.INSCRIPTION_RECIPES_LOADER);
        addConfigProcessor(Processors.RecipesConfigProcessors.TRINKET_RECIPES_LOADER);
        addConfigProcessor(Processors.RecipesConfigProcessors.TOOL_RECIPES_LOADER);
        addConfigProcessor(Processors.RecipesConfigProcessors.GEAR_RECIPES_LOADER);
        addConfigProcessor(Processors.RecipesConfigProcessors.JEWEL_CRAFTING_RECIPES_LOADER);
        addConfigProcessor(Processors.RecipesConfigProcessors.DECK_RECIPES_LOADER);
        addConfigProcessor(Processors.RecipesConfigProcessors.OVERWORLD_INSCRIPTION_RECIPES_LOADER);

        addConfigProcessor(Processors.BuiltInLootBoxConfigProcessors.MOD_BOX_CONFIG_LOADER);
        addConfigProcessor(Processors.BuiltInLootBoxConfigProcessors.MYSTERY_BOX_CONFIG_LOADER);
        addConfigProcessor(Processors.BuiltInLootBoxConfigProcessors.MYSTERY_EGG_CONFIG_LOADER);
        addConfigProcessor(Processors.BuiltInLootBoxConfigProcessors.MYSTERY_HOSTILE_EGG_CONFIG_LOADER);
        addConfigProcessor(Processors.BuiltInLootBoxConfigProcessors.UNIDENTIFIED_TREASURE_KEY_CONFIG_LOADER);

        addConfigProcessor(Processors.VaultGearConfigProcessors.CUSTOM_VAULT_GEAR_LOADER);
        addConfigProcessor(Processors.VaultGearConfigProcessors.CUSTOM_VAULT_GEAR_WORKBENCH_LOADER);
        addConfigProcessor(Processors.VaultGearConfigProcessors.GEAR_MODEL_ROLL_RARITIES_CONFIG_LOADER);
        addConfigProcessor(Processors.VaultGearConfigProcessors.CUSTOM_GEAR_MODEL_ROLL_RARITIES_CONFIG_LOADER);
        addConfigProcessor(Processors.VaultGearConfigProcessors.GEAR_ENCHANTMENT_CONFIG_LOADER);
        addConfigProcessor(Processors.VaultGearConfigProcessors.ETCHING_CONFIG_LOADER);
        addConfigProcessor(Processors.VaultGearConfigProcessors.TRINKET_CONFIG_LOADER);
        addConfigProcessor(Processors.VaultGearConfigProcessors.UNIQUE_GEAR_CONFIG_LOADER);
        addConfigProcessor(Processors.VaultGearConfigProcessors.UNIQUE_CODEX_CONFIG_LOADER);
        addConfigProcessor(Processors.VaultGearConfigProcessors.UNIQUE_DISCOVERY_CONFIG_LOADER);
        addConfigProcessor(Processors.VaultGearConfigProcessors.GEAR_ROLL_TYPE_CONFIG_LOADER);

        addConfigProcessor(Processors.VaultModifierConfigProcessors.VAULT_MODIFIER_CONFIG_LOADER);
        addConfigProcessor(Processors.VaultModifierConfigProcessors.VAULT_MODIFIER_POOLS_CONFIG_LOADER);

        addConfigProcessor(Processors.ResearchConfigProcessors.RESEARCH_CONFIG_LOADER);
        addConfigProcessor(Processors.ResearchConfigProcessors.RESEARCH_GROUP_CONFIG_LOADER);
        addConfigProcessor(Processors.ResearchConfigProcessors.RESEARCH_GUI_CONFIG_LOADER);
        addConfigProcessor(Processors.ResearchConfigProcessors.RESEARCH_GROUP_GUI_CONFIG_LOADER);
        addConfigProcessor(Processors.ResearchConfigProcessors.RESEARCH_EXCLUSIONS_CONFIG_LOADER);

        addConfigProcessor(Processors.ObjectiveConfigProcessors.BINGO_CONFIG_LOADER);
        addConfigProcessor(Processors.ObjectiveConfigProcessors.ELIXIR_CONFIG_LOADER);
        addConfigProcessor(Processors.ObjectiveConfigProcessors.MONOLITH_CONFIG_LOADER);
        addConfigProcessor(Processors.ObjectiveConfigProcessors.SCAVENGER_CONFIG_LOADER);

        addConfigProcessor(Processors.SkillConfigProcessors.ABILITIES_CONFIG_LOADER);
        addConfigProcessor(Processors.SkillConfigProcessors.ABILITIES_GROUP_LOADER);
        addConfigProcessor(Processors.SkillConfigProcessors.ABILITIES_GUI_CONFIG_LOADER);
        addConfigProcessor(Processors.SkillConfigProcessors.ABILITIES_DESCRIPTIONS_CONFIG_LOADER);
        addConfigProcessor(Processors.SkillConfigProcessors.SKILL_GATES_CONFIG_LOADER);
        addConfigProcessor(Processors.SkillConfigProcessors.SKILL_DESCRIPTIONS_CONFIG_LOADER);
        addConfigProcessor(Processors.SkillConfigProcessors.TALENT_CONFIG_LOADER);
        addConfigProcessor(Processors.SkillConfigProcessors.TALENTS_GUI_CONFIG_LOADER);
        addConfigProcessor(Processors.SkillConfigProcessors.EXPERTISE_CONFIG_LOADER);
        addConfigProcessor(Processors.SkillConfigProcessors.EXPERTISES_GUI_CONFIG_LOADER);
        addConfigProcessor(Processors.SkillConfigProcessors.PRESTIGE_POWERS_CONFIG_LOADER);
        addConfigProcessor(Processors.SkillConfigProcessors.PRESTIGE_POWERS_GUI_CONFIG_LOADER);
        addConfigProcessor(Processors.SkillConfigProcessors.SKILL_SCROLLS_CONFIG_LOADER);
        addConfigProcessor(Processors.SkillConfigProcessors.ROYALE_PRESETS_CONFIG_LOADER);

        addConfigProcessor(Processors.CardConfigProcessors.BOOSTER_PACKS_CONFIG_LOADER);
        addConfigProcessor(Processors.CardConfigProcessors.CARD_ESSENCE_EXTRACTOR_CONFIG_LOADER);
        addConfigProcessor(Processors.CardConfigProcessors.CARD_MODIFIERS_CONFIG_LOADER);
        addConfigProcessor(Processors.CardConfigProcessors.CARD_TASKS_CONFIG_LOADER);
        addConfigProcessor(Processors.CardConfigProcessors.DECK_MODIFIERS_CONFIG_LOADER);
        addConfigProcessor(Processors.CardConfigProcessors.DECKS_CONFIG_LOADER);

        addConfigProcessor(Processors.ToolConfigProcessors.PULVERIZING_CONFIG_LOADER);


        addConfigProcessor(Processors.VaultAltarIngredientConfigProcessors.VAULT_ALTAR_INGREDIENTS_CONFIG_LOADER);

        addConfigProcessor(Processors.WorkstationConfigProcessors.VAULT_RECYCLER_CONFIG_LOADER);
        addConfigProcessor(Processors.WorkstationConfigProcessors.VAULT_DIFFUSER_CONFIG_LOADER);

        addConfigProcessor(Processors.ShopConfigProcessors.SHOPPING_PEDESTAL_CONFIG_LOADER);
        addConfigProcessor(Processors.ShopConfigProcessors.NORMAL_BLACK_MARKET_CONFIG_LOADER);
        addConfigProcessor(Processors.ShopConfigProcessors.OMEGA_BLACK_MARKET_CONFIG_LOADER);

        addConfigProcessor(Processors.GeneralVaultConfigProcessors.AUGMENT_CONFIG_LOADER);
        addConfigProcessor(Processors.GeneralVaultConfigProcessors.INSCRIPTION_CONFIG_LOADER);
        addConfigProcessor(Processors.GeneralVaultConfigProcessors.CATALYST_CONFIG_LOADER);

        addConfigProcessor(Processors.GeneralVaultConfigProcessors.VAULT_CRYSTAL_CATALYST_MODIFIERS_CONFIG_LOADER);
        addConfigProcessor(Processors.GeneralVaultConfigProcessors.VAULT_CHEST_META_CONFIG_LOADER);
        addConfigProcessor(Processors.GeneralVaultConfigProcessors.VAULT_CHEST_CONFIG_LOADER);
        addConfigProcessor(Processors.GeneralVaultConfigProcessors.VAULT_GENERAL_CONFIG_LOADER);
        addConfigProcessor(Processors.GeneralVaultConfigProcessors.VAULT_LEVELS_CONFIG_LOADER);
        addConfigProcessor(Processors.GeneralVaultConfigProcessors.VAULT_MOBS_CONFIG_LOADER);
        addConfigProcessor(Processors.GeneralVaultConfigProcessors.VAULT_PORTAL_BLOCK_CONFIG_LOADER);
        addConfigProcessor(Processors.GeneralVaultConfigProcessors.TOOLTIP_CONFIG_LOADER);
        addConfigProcessor(Processors.GeneralVaultConfigProcessors.VAULT_STATS_CONFIG_LOADER);
        addConfigProcessor(Processors.GeneralVaultConfigProcessors.LEGACY_LOOT_TABLE_CONFIG_LOADER);
        addConfigProcessor(Processors.GeneralVaultConfigProcessors.LOOT_INFO_CONFIG_LOADER);
        addConfigProcessor(Processors.GeneralVaultConfigProcessors.ROYALE_LOOT_CONFIG_LOADER);
        addConfigProcessor(Processors.GeneralVaultConfigProcessors.PREBUILT_TOOLS_CONFIG_LOADER);
        addConfigProcessor(Processors.GeneralVaultConfigProcessors.QUEST_CONFIG_LOADER);
        addConfigProcessor(Processors.GeneralVaultConfigProcessors.TEMPORAL_SHARD_CONFIG_LOADER);
        addConfigProcessor(Processors.GeneralVaultConfigProcessors.VAULT_ENTITIES_CONFIG_LOADER);
        addConfigProcessor(Processors.GeneralVaultConfigProcessors.CHAMPIONS_CONFIG_LOADER);
        addConfigProcessor(Processors.GeneralVaultConfigProcessors.ENTITY_GROUPS_CONFIG_LOADER);
        addConfigProcessor(Processors.GeneralVaultConfigProcessors.TILE_GROUPS_CONFIG_LOADER);
        addConfigProcessor(Processors.GeneralVaultConfigProcessors.CUSTOM_TITLE_CONFIG_LOADER);
        addConfigProcessor(Processors.GeneralVaultConfigProcessors.CUSTOM_ENTITY_SPAWNERS_LOADER);
        addConfigProcessor(Processors.GeneralVaultConfigProcessors.RAID_ACTIONS_CONFIG_LOADER);
        addConfigProcessor(Processors.GeneralVaultConfigProcessors.TRANSLATIONS_CONFIG_LOADER);
        addConfigProcessor(Processors.GeneralVaultConfigProcessors.VOID_CRUCIBLE_CONFIG_LOADER);
        addConfigProcessor(Processors.GeneralVaultConfigProcessors.THEME_AUGMENT_LORE_CONFIG);
        addConfigProcessor(Processors.GeneralVaultConfigProcessors.BESTIARY_CONFIG_LOADER);
        addConfigProcessor(Processors.GeneralVaultConfigProcessors.ANTIQUES_CONFIG_LOADER);
        addConfigProcessor(Processors.GeneralVaultConfigProcessors.VAULT_ROOM_MAPS_ICON_CONFIG_LOADER);
        addConfigProcessor(Processors.GeneralVaultConfigProcessors.VAULT_ITEMS_CONFIG_LOADER);
        addConfigProcessor(Processors.GeneralVaultConfigProcessors.CHALLENGE_CURSE_CONFIG_LOADER);
        addConfigProcessor(Processors.GeneralVaultConfigProcessors.CHALLENGE_CRYSTAL_CONFIG_LOADER);
        addConfigProcessor(Processors.GeneralVaultConfigProcessors.CHALLENGE_ACTIONS_CONFIG_LOADER);
        addConfigProcessor(Processors.GeneralVaultConfigProcessors.COMPANION_CONFIG_LOADER);
        addConfigProcessor(Processors.GeneralVaultConfigProcessors.COMPANION_RELICS_CONFIG_LOADER);
        addConfigProcessor(Processors.GeneralVaultConfigProcessors.VAULT_STASH_CONFIG_LOADER);

        addConfigProcessor(Processors.BountyConfigProcessors.BOUNTY_BOARD_CONFIG_LOADER);
        addConfigProcessor(Processors.BountyConfigProcessors.BOUNTY_BOARD_TASKS_CONFIG_LOADER);
        addConfigProcessor(Processors.BountyConfigProcessors.BOUNTY_BOARD_REWARDS_CONFIG_LOADER);

        addConfigProcessor(Processors.GeneralVaultConfigProcessors.CUSTOMISATION_DISCOVERY_CONFIG_LOADER);

        addConfigProcessor(Processors.GeneralVaultConfigProcessors.VAULT_ALTAR_CONFIG_LOADER);
        addConfigProcessor(Processors.GeneralVaultConfigProcessors.VAULT_CRYSTAL_CONFIG_LOADER);

        MinecraftForge.EVENT_BUS.post(new VHAPIProcessorsEvent.End());
    }
}
