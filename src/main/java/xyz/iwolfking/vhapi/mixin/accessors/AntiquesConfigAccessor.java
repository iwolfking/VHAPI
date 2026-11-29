package xyz.iwolfking.vhapi.mixin.accessors;

import iskallia.vault.config.AntiquesConfig;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

@Mixin(value = AntiquesConfig.class, remap = false)
public interface AntiquesConfigAccessor {

    @Accessor("antiques")
    Map<ResourceLocation, AntiquesConfig.Entry> vhapi$getAntiques();

    @Accessor("antiques")
    void vhapi$setAntiques(Map<ResourceLocation, AntiquesConfig.Entry> antiques);
}