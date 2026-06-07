package com.notificationsystem.store;

import com.notificationsystem.model.ClientInfo;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ClientStore {

    private final Map<String, ClientInfo> clients = new ConcurrentHashMap<>();

    public void save(ClientInfo clientInfo) {
        clients.put(clientInfo.getClientId(), clientInfo);
    }

    public ClientInfo getByClientId(String clientId) {
        return clients.get(clientId);
    }

    public Collection<ClientInfo> getAll() {
        return clients.values();
    }

    public ClientInfo remove(String clientId) {
        return clients.remove(clientId);
    }
}
