package com.notificationsystem.service;

import com.notificationsystem.model.ClientInfo;
import com.notificationsystem.store.ClientStore;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RegisterServiceTest {

    @Test
    void savesClientInfoInClientStore() {
        ClientStore clientStore = new ClientStore();
        RegisterService registerService = new RegisterService(clientStore);
        ClientInfo clientInfo = new ClientInfo();
        clientInfo.setClientId("client-1");

        registerService.registerClient(clientInfo);

        assertSame(clientInfo, clientStore.getByClientId("client-1"));
    }

    @Test
    void rejectsNullClientInfo() {
        RegisterService registerService = new RegisterService(new ClientStore());

        assertThrows(NullPointerException.class, () -> registerService.registerClient(null));
    }
}
