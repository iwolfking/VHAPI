package xyz.iwolfking.vhapi.api.events.vault.impl.client;

import iskallia.vault.block.entity.CrystalWorkbenchWorkspace;
import iskallia.vault.core.event.Event;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

public class SocketRefusalEvent extends Event<SocketRefusalEvent, SocketRefusalEvent.Data> {
    public SocketRefusalEvent() {
    }

    private SocketRefusalEvent(SocketRefusalEvent parent) {
        super(parent);
    }

    @Override
    public SocketRefusalEvent createChild() {
        return new SocketRefusalEvent(this);
    }

    public Data invoke(
            CrystalWorkbenchWorkspace.Socket socket,
            ItemStack item,
            ItemStack crystal,
            String reason
    ) {
        return this.invoke(new Data(socket, item, crystal, reason));
    }

    public static final class Data {
        private final CrystalWorkbenchWorkspace.Socket socket;
        private final ItemStack item;
        private final ItemStack crystal;
        private String reason;

        public Data(
                CrystalWorkbenchWorkspace.Socket socket,
                ItemStack item,
                ItemStack crystal,
                String reason
        ) {
            this.socket = socket;
            this.item = item;
            this.crystal = crystal;
            this.reason = reason;
        }

        public CrystalWorkbenchWorkspace.Socket getSocket() {
            return this.socket;
        }

        public ItemStack getItem() {
            return this.item;
        }

        public ItemStack getCrystal() {
            return this.crystal;
        }

        @Nullable
        public String getReason() {
            return this.reason;
        }

        public void setReason(@Nullable String reason) {
            this.reason = reason;
        }
    }
}