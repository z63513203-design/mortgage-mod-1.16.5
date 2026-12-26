package com.example.mortgagemod.crime;

import com.example.mortgagemod.economy.EconomyManager;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

public class CrimeManager {
    private static final Random RANDOM = new Random();
    private static final Map<UUID, Integer> JAIL_TICKS = new HashMap<>();
    private static final Map<UUID, Integer> FINES = new HashMap<>();

    public static int getJailSeconds(UUID playerId) {
        return JAIL_TICKS.getOrDefault(playerId, 0);
    }

    public static int getFine(UUID playerId) {
        return FINES.getOrDefault(playerId, 0);
    }

    public static String attemptRobbery(UUID thiefId, UUID targetId) {
        if (getJailSeconds(thiefId) > 0) {
            return "Вы в тюрьме и не можете совершать ограбления.";
        }
        if (thiefId.equals(targetId)) {
            return "Нельзя ограбить самого себя.";
        }

        boolean caught = RANDOM.nextInt(100) < 45;
        if (caught) {
            int fine = 800;
            int jailTime = 60;
            FINES.put(thiefId, getFine(thiefId) + fine);
            JAIL_TICKS.put(thiefId, getJailSeconds(thiefId) + jailTime);
            return "Вас поймали! Выписан штраф " + fine + ", срок в тюрьме: " + jailTime + " сек.";
        }

        int targetBalance = EconomyManager.getBalance(targetId);
        int loot = Math.min(targetBalance, 400 + RANDOM.nextInt(601));
        if (loot <= 0) {
            return "У цели нет средств для кражи.";
        }

        EconomyManager.withdraw(targetId, loot);
        EconomyManager.deposit(thiefId, loot);
        return "Ограбление прошло успешно! Вы украли " + loot + ".";
    }

    public static String payFine(UUID playerId) {
        int fine = getFine(playerId);
        if (fine <= 0) {
            return "Неоплаченных штрафов нет.";
        }
        if (!EconomyManager.withdraw(playerId, fine)) {
            return "Недостаточно средств для оплаты штрафа " + fine + ".";
        }
        FINES.remove(playerId);
        JAIL_TICKS.remove(playerId);
        return "Штраф " + fine + " оплачен, вы освобождены из тюрьмы.";
    }
}
