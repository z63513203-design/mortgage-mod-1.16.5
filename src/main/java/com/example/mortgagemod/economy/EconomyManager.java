package com.example.mortgagemod.economy;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class EconomyManager {
    private static final int STARTING_BALANCE = 2000;
    private static final Map<UUID, Integer> BALANCES = new HashMap<>();

    public static int getBalance(UUID playerId) {
        return BALANCES.computeIfAbsent(playerId, id -> STARTING_BALANCE);
    }

    public static void setBalance(UUID playerId, int amount) {
        BALANCES.put(playerId, Math.max(0, amount));
    }

    public static boolean withdraw(UUID playerId, int amount) {
        if (amount <= 0) {
            return false;
        }
        int current = getBalance(playerId);
        if (current < amount) {
            return false;
        }
        BALANCES.put(playerId, current - amount);
        return true;
    }

    public static void deposit(UUID playerId, int amount) {
        if (amount <= 0) {
            return;
        }
        BALANCES.put(playerId, getBalance(playerId) + amount);
    }
}
