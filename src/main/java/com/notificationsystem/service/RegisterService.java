package com.notificationsystem.service;

import com.notificationsystem.model.ClientInfo;
import com.notificationsystem.store.ClientStore;

import java.util.Objects;

public class RegisterService {

    private final ClientStore clientStore;

    public RegisterService(ClientStore clientStore) {
        this.clientStore = Objects.requireNonNull(clientStore, "Client store cannot be null");
    }

    public void registerClient(ClientInfo clientInfo) {
        clientStore.save(Objects.requireNonNull(clientInfo, "Client info cannot be null"));
    }
}
