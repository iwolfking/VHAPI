package xyz.iwolfking.vhapi.api.events.vault.impl.client;

import iskallia.vault.container.VaultForgeContainer;
import iskallia.vault.core.event.Event;

import javax.annotation.Nullable;

public class VaultForgeTabSelectEvent extends Event<VaultForgeTabSelectEvent, VaultForgeTabSelectEvent.Data> {
    public VaultForgeTabSelectEvent() {
    }

    private VaultForgeTabSelectEvent(VaultForgeTabSelectEvent parent) {
        super(parent);
    }

    @Override
    public VaultForgeTabSelectEvent createChild() {
        return new VaultForgeTabSelectEvent(this);
    }

    public Data invoke(
            VaultForgeContainer.Tab currentTab,
            VaultForgeContainer.Tab selectedTab,
            String hitId
    ) {
        return this.invoke(new Data(currentTab, selectedTab, hitId));
    }

    public static final class Data {
        private final VaultForgeContainer.Tab currentTab;
        private VaultForgeContainer.Tab selectedTab;
        private final String hitId;
        private boolean canceled;
        @Nullable
        private String cancelReason;

        public Data(
                VaultForgeContainer.Tab currentTab,
                VaultForgeContainer.Tab selectedTab,
                String hitId
        ) {
            this.currentTab = currentTab;
            this.selectedTab = selectedTab;
            this.hitId = hitId;
        }

        public VaultForgeContainer.Tab getCurrentTab() {
            return this.currentTab;
        }

        public VaultForgeContainer.Tab getSelectedTab() {
            return this.selectedTab;
        }

        public void setSelectedTab(VaultForgeContainer.Tab selectedTab) {
            this.selectedTab = selectedTab;
        }

        public String getHitId() {
            return this.hitId;
        }

        public boolean isCanceled() {
            return this.canceled;
        }

        public void setCanceled(boolean canceled) {
            this.canceled = canceled;
        }

        @Nullable
        public String getCancelReason() {
            return this.cancelReason;
        }

        public void setCancelReason(@Nullable String cancelReason) {
            this.cancelReason = cancelReason;
        }
    }
}