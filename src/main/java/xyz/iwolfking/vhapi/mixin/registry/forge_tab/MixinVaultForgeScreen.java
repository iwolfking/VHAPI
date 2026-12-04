package xyz.iwolfking.vhapi.mixin.registry.forge_tab;

import iskallia.vault.client.data.ClientForgeRecipesData;
import iskallia.vault.client.gui.screen.block.forge.VaultForgeScreen;
import iskallia.vault.client.gui.screen.canvas.CanvasBigSlot;
import iskallia.vault.client.gui.screen.canvas.CanvasContainerScreen;
import iskallia.vault.client.gui.screen.canvas.CanvasTopTabs;
import iskallia.vault.client.gui.screen.options.ui.OptionsInput;
import iskallia.vault.client.gui.screen.options.ui.OptionsWidgets;
import iskallia.vault.client.gui.tooltip.TooltipSeparator;
import iskallia.vault.container.VaultForgeContainer;
import iskallia.vault.gear.crafting.recipe.VaultForgeRecipe;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xyz.iwolfking.vhapi.VHAPI;
import xyz.iwolfking.vhapi.api.client.ui.ForgeInfoBox;
import xyz.iwolfking.vhapi.api.client.ui.ForgeRecipeGrid;
import xyz.iwolfking.vhapi.api.events.vault.ClientVaultEvents;
import xyz.iwolfking.vhapi.api.events.vault.impl.client.VaultForgeTabSelectEvent;
import xyz.iwolfking.vhapi.api.extensions.client.VaultForgeTabFactory;
import xyz.iwolfking.woldsvaults.events.VaultEvents;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mixin(value = VaultForgeScreen.class, remap = false)
public abstract class MixinVaultForgeScreen extends CanvasContainerScreen<VaultForgeContainer> {
    @Shadow
    private VaultForgeContainer.Tab tab;
    @Unique
    private Map<VaultForgeContainer.Tab, ForgeRecipeGrid> TAB_TO_GRID = new HashMap<>();

    @Shadow
    @Final
    private OptionsWidgets widgets;

    @Shadow
    protected abstract MutableComponent costLine(ItemStack input);

    @Shadow
    protected abstract ItemStack display(VaultForgeRecipe recipe);

    @Shadow
    @Final
    private Map<String, VaultForgeRecipe> buttonRecipes;

    @Unique
    private final Map<VaultForgeContainer.Tab, VaultForgeRecipe> vhapi$hoveredRecipes = new HashMap<>();

    private static final int CANCEL_TEXT_RGB = 16733525;

    @Unique
    private void vhapi$updateHoveredRecipe(VaultForgeContainer.Tab targetTab, List<VaultForgeRecipe> recipes) {
        String hoverId = this.input.hoverId();
        if (hoverId != null && this.menu.getCarried().isEmpty()) {
            VaultForgeRecipe hovered = this.buttonRecipes.get(hoverId);
            if (hovered != null && recipes.contains(hovered)) {
                this.vhapi$hoveredRecipes.put(targetTab, hovered);
            }
        }
    }

    protected MixinVaultForgeScreen(VaultForgeContainer container, Inventory inventory, Component title, int windowWidth, int windowHeight) {
        super(container, inventory, title, windowWidth, windowHeight);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void instantiateNewTabData(VaultForgeContainer container, Inventory inventory, Component title, CallbackInfo ci) {
        VaultForgeTabFactory.INSTANCE.getAssociatedRecipes().forEach((tab, type) -> {
            ForgeRecipeGrid grid = new ForgeRecipeGrid(canvas, input, widgets, tab.name() + ":recipes", tab.name() + "recipes:scrollbar", tab.name() + ":recipe:", 7, 21);
            grid.setHost(new ForgeRecipeGrid.Host() {
                @Override
                public boolean canCraft(VaultForgeRecipe recipe) {
                    return recipe.canCraft(inventory.player, level());
                }

                @Override
                public void select(VaultForgeRecipe recipe, boolean canCraft, String widgetId, float x, float y) {
                    if (canCraft) {
                        craft(recipe, widgetId, x, y);
                    } else {
                        refuse(recipe, widgetId, x, y);
                    }
                }

                @Override
                public OptionsInput.Hit tooltip(OptionsInput.Hit hit, VaultForgeRecipe recipe, boolean canCraft) {
                    buttonRecipes.put(hit.id(), recipe);
                    return hit.tooltipLeftOfCursor(hit.tooltipMinScreenY()).tooltip(() -> vhapi$recipeTooltip(recipe, canCraft));
                }

                @Override
                public void hovered(@Nullable VaultForgeRecipe recipe) {
                    if (recipe != null) {
                        vhapi$hoveredRecipes.put(tab, recipe);
                    }
                }
            });
            TAB_TO_GRID.put(tab, grid);
        });
    }

    @Unique
    private List<Component> vhapi$recipeTooltip(VaultForgeRecipe recipe, boolean unlocked) {
        if (!unlocked) {
            return recipe.getDisabledText();
        } else {
            List<Component> lines = new ArrayList<>();
            lines.add(this.display(recipe).getHoverName());
            lines.add(new TooltipSeparator());

            for(ItemStack input : recipe.getInputs(this.level())) {
                lines.add(this.costLine(input));
            }

            lines.add((new TextComponent("Shift-click: straight into your inventory")).withStyle(ChatFormatting.DARK_GRAY));


            return lines;
        }
    }

    @Inject(method = "drawPanel", at = @At("TAIL"))
    private void vhapi$drawPanel(long now, CallbackInfo ci) {
        VaultForgeTabFactory.INSTANCE.getGridData().forEach((tab1, gridData) -> {
            if (this.tab.equals(tab1)) {
                List<ForgeInfoBox.Entry> lines = new ArrayList<>();
                VaultForgeRecipe hovered = this.vhapi$hoveredRecipes.get(tab1);

                if (hovered == null) {
                    lines.add(ForgeInfoBox.text(gridData.header(), 16777215));
                    lines.add(ForgeInfoBox.gap());
                    lines.add(ForgeInfoBox.text("Hover or click a recipe to inspect or craft it.", 11184810));
                } else {
                    ItemStack made = this.display(hovered);
                    lines.add(ForgeInfoBox.rich(made.getHoverName()));
                    lines.add(ForgeInfoBox.gap());

                    List<Component> allTooltip = made.getTooltipLines(
                            Minecraft.getInstance().player,
                            TooltipFlag.Default.NORMAL
                    );
                    for (int i = 1; i < allTooltip.size(); i++) {
                        Component tipLine = allTooltip.get(i);
                        if (!tipLine.getString().isBlank()) {
                            lines.add(ForgeInfoBox.text(tipLine.getString(), 16777215));
                        }
                    }

                    lines.add(ForgeInfoBox.gap());
                    for (ItemStack input : hovered.getInputs(this.level())) {
                        lines.add(ForgeInfoBox.rich(this.costLine(input)));
                    }
                }

                ForgeInfoBox.draw(this.canvas, 188.0F, 8.0F, lines);
            }
        });
    }

    @Inject(method = "tabTitle", at = @At("HEAD"), cancellable = true)
    private static void vhapi$tabTitle(VaultForgeContainer.Tab tab, CallbackInfoReturnable<String> cir) {
        VaultForgeTabFactory.INSTANCE.getGridData().forEach((tab1, gridData) -> {
            if(tab.equals(tab1)) {
                cir.setReturnValue(gridData.tabTitle());
            }
        });
    }

    @Inject(method = "emptyIcon", at = @At("HEAD"), cancellable = true)
    private void vhapi$emptyIcon(CallbackInfoReturnable<CanvasBigSlot.EmptyIcon> cir) {
        VaultForgeTabFactory.INSTANCE.getGridData().forEach((tab1, gridData) -> {
            if(this.tab.equals(tab1)) {
                cir.setReturnValue(gridData.emptyIcon());
            }
        });
    }

    @Inject(
            method = "drawWindow",
            at = @At(
                    value = "INVOKE",
                    target = "Liskallia/vault/client/gui/screen/block/forge/VaultForgeScreen;drawPanel(J)V",
                    shift = At.Shift.BEFORE
            )
    )
    private void drawTabs(long now, CallbackInfo ci) {
        this.vhapi$hoveredRecipes.remove(this.tab);
        TAB_TO_GRID.forEach((tab1, recipeGrid) -> {
            if (this.tab.equals(tab1)) {
                List<VaultForgeRecipe> recipes = vhapi$getRecipesForTab(tab1);
                recipeGrid.draw(
                        recipeGrid.getHost(),
                        8.0F,
                        66.0F,
                        160.0F,
                        78.0F,
                        recipes,
                        null
                );
            }
        });
    }

    @Unique
    private List<VaultForgeRecipe> vhapi$getRecipesForTab(VaultForgeContainer.Tab tab) {
        if (this.menu.getTile() == null) {
            return List.of();
        }
        return ClientForgeRecipesData.getRecipes(this.menu.getTile().getSupportedRecipeTypes())
                .stream()
                .filter(recipe -> recipe.getType() == VaultForgeTabFactory.INSTANCE.getAssociatedRecipeType(tab))
                .toList();
    }

    @Inject(method = "selectTab", at = @At("HEAD"), cancellable = true)
    private void vhapi$onSelectTab(VaultForgeContainer.Tab selected, String hitId, CallbackInfo ci) {
        if (selected == this.tab) {
            return;
        }

        VaultForgeTabSelectEvent.Data data = new VaultForgeTabSelectEvent.Data(this.tab, selected, hitId);
        ClientVaultEvents.VAULT_FORGE_TAB_SELECT_EVENT.invoke(data);

        if (data.isCanceled()) {
            long now = this.input.now();
            this.effects.shake(hitId, now);

            String reason = data.getCancelReason();
            if (reason != null && !reason.isBlank()) {
                float tabX = CanvasTopTabs.columnX(selected.ordinal()) + 10.0F;
                float tabY = CanvasTopTabs.edgeY(CanvasTopTabs.Edge.TOP, 240.0F) - 6.0F;
                this.effects.pop(reason, tabX, tabY, CANCEL_TEXT_RGB, 1.0F, 1.0F, 12.0F, 1100L, now);
            }

            ci.cancel();
        }
    }

    @Shadow
    protected abstract int level();

    @Shadow
    protected abstract void craft(VaultForgeRecipe recipe, String hitId, float fromX, float fromY);

    @Shadow
    protected abstract void refuse(VaultForgeRecipe recipe, String hitId, float x, float y);
}
