package xyz.iwolfking.vhapi.mixin.events;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import iskallia.vault.client.gui.screen.options.WorldRules;
import iskallia.vault.client.gui.screen.options.entry.OptionEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import xyz.iwolfking.vhapi.api.events.vault.ClientVaultEvents;
import xyz.iwolfking.vhapi.api.events.vault.impl.client.WorldRulesEntriesEvent;

import java.util.List;

@Mixin(value = WorldRules.class, remap = false)
public abstract class MixinWorldRules {

    @ModifyReturnValue(method = "entries", at = @At("RETURN"))
    private List<OptionEntry> vhapi$onCollectEntries(List<OptionEntry> entries) {
        WorldRulesEntriesEvent.Data data = new WorldRulesEntriesEvent.Data((WorldRules) (Object) this, entries);
        ClientVaultEvents.WORLD_RULES_ENTRIES_EVENT.invoke(data);
        return data.getEntries();
    }
}