package com.auth;

import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

@Component
public class UserStore {

    private final ConcurrentHashMap<String, String> store = new ConcurrentHashMap<>();

    public boolean exists(String email) {
        return store.containsKey(email);
    }

    public void save(String email, String hashedPassword) {
        store.put(email, hashedPassword);
    }

    public String getHash(String email) {
        return store.get(email);
    }
}
