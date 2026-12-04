package xyz.iwolfking.vhapi.mixin.events;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import iskallia.vault.block.entity.CrystalWorkbenchWorkspace;
import iskallia.vault.container.crystal.CrystalWorkbenchPreview;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import xyz.iwolfking.vhapi.api.events.vault.ClientVaultEvents;
import xyz.iwolfking.vhapi.api.events.vault.impl.client.SocketRefusalEvent;

@Mixin(value = CrystalWorkbenchPreview.class, remap = false)
public abstract class MixinCrystalWorkbenchPreview {

    @WrapOperation(
            method = "applySocket",
            at = @At(
                    value = "INVOKE",
                    target = "Liskallia/vault/container/crystal/CrystalWorkbenchPreview;socketRefusalReason(Liskallia/vault/block/entity/CrystalWorkbenchWorkspace$Socket;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Ljava/lang/String;"
            )
    )
    private static String vhapi$onSocketRefusalReason(
            CrystalWorkbenchWorkspace.Socket socket,
            ItemStack item,
            ItemStack crystal,
            Operation<String> original
    ) {
        String defaultReason = original.call(socket, item, crystal);
        SocketRefusalEvent.Data data = new SocketRefusalEvent.Data(socket, item, crystal, defaultReason);
        ClientVaultEvents.SOCKET_REFUSAL_EVENT.invoke(data);
        return data.getReason() != null ? data.getReason() : defaultReason;
    }
}