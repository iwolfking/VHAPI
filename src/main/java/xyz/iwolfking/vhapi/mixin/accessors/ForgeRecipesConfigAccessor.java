package xyz.iwolfking.vhapi.mixin.accessors;

import iskallia.vault.config.Config;
import iskallia.vault.config.recipe.ForgeRecipesConfig;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = ForgeRecipesConfig.class, remap = false)
public interface ForgeRecipesConfigAccessor {
   @Accessor("inputItemCache")
   Set<Item> vhapi$getInputItemCache();

   @Invoker("onLoad")
   void vhapi$invokeOnLoad(@Nullable Config oldConfigInstance);
}