package xyz.iwolfking.vhapi.api.events.vault;

import iskallia.vault.core.event.Event;
import xyz.iwolfking.vhapi.api.events.vault.impl.client.SocketRefusalEvent;
import xyz.iwolfking.vhapi.api.events.vault.impl.client.VaultForgeTabSelectEvent;
import xyz.iwolfking.vhapi.api.events.vault.impl.client.WorldRulesEntriesEvent;

import java.util.ArrayList;
import java.util.List;

public class ClientVaultEvents {
    public static final List<Event<?, ?>> REGISTRY = new ArrayList<>();
    public static final SocketRefusalEvent SOCKET_REFUSAL_EVENT = register(new SocketRefusalEvent());
    public static final VaultForgeTabSelectEvent VAULT_FORGE_TAB_SELECT_EVENT = register(new VaultForgeTabSelectEvent());
    public static final WorldRulesEntriesEvent WORLD_RULES_ENTRIES_EVENT = register(new WorldRulesEntriesEvent());

    public ClientVaultEvents() {
    }

    public static void release(Object reference) {
        REGISTRY.forEach((event) -> {
            event.release(reference);
        });
    }

    private static <T extends Event<?, ?>> T register(T event) {
        REGISTRY.add(event);
        return event;
    }

    public static void init() {
    }
}