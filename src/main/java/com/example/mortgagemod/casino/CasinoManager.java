package com.example.mortgagemod.casino;

import com.example.mortgagemod.economy.EconomyManager;
import java.util.Random;
import java.util.UUID;

public class CasinoManager {
    private static final Random RANDOM = new Random();

    public static String spin(UUID playerId, int bet) {
        if (bet <= 0) {
            return "Ставка должна быть больше нуля.";
        }
        if (!EconomyManager.withdraw(playerId, bet)) {
            return "Недостаточно средств для ставки " + bet + ".";
        }

        int roll = RANDOM.nextInt(100);
        if (roll < 5) {
            int payout = bet * 5;
            EconomyManager.deposit(playerId, payout);
            return "ДЖЕКПОТ! Выигрыш: " + payout + ".";
        }
        if (roll < 35) {
            int payout = bet * 2;
            EconomyManager.deposit(playerId, payout);
            return "Победа! Выигрыш: " + payout + ".";
        }
        return "Проигрыш. Ставка " + bet + " сгорела.";
    }
}
