package com.example.mortgagemod.housing;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class MortgageManager {
    public static class MortgageRecord {
        public final ApartmentClass apartmentClass;
        public int remainingDebt;
        public int missedPayments;

        public MortgageRecord(ApartmentClass apartmentClass) {
            this.apartmentClass = apartmentClass;
            this.remainingDebt = apartmentClass.getPrice();
            this.missedPayments = 0;
        }
    }

    private static final Map<UUID, MortgageRecord> MORTGAGES = new HashMap<>();

    public static MortgageRecord get(UUID playerId) {
        return MORTGAGES.get(playerId);
    }

    public static boolean takeMortgage(UUID playerId, ApartmentClass apartmentClass) {
        if (MORTGAGES.containsKey(playerId)) {
            return false;
        }
        MORTGAGES.put(playerId, new MortgageRecord(apartmentClass));
        return true;
    }

    public static String payInstallment(UUID playerId, int amount) {
        MortgageRecord record = MORTGAGES.get(playerId);
        if (record == null) {
            return "У вас нет активной ипотеки.";
        }
        if (amount <= 0) {
            return "Сумма платежа должна быть больше нуля.";
        }
        int actual = Math.min(amount, record.remainingDebt);
        record.remainingDebt -= actual;
        record.missedPayments = 0;

        if (record.remainingDebt <= 0) {
            MORTGAGES.remove(playerId);
            return "Ипотека полностью погашена! Квартира класса " + record.apartmentClass.name() + " теперь ваша.";
        }
        return "Внесён платёж " + actual + ". Остаток долга: " + record.remainingDebt + ".";
    }

    public static String applyPenalty(UUID playerId) {
        MortgageRecord record = MORTGAGES.get(playerId);
        if (record == null) {
            return "У вас нет активной ипотеки.";
        }
        record.missedPayments++;
        int penalty = Math.max(100, record.apartmentClass.getMonthlyPayment() / 5);
        record.remainingDebt += penalty;
        return "Начислена пеня " + penalty + " (просрочек: " + record.missedPayments + "). Новый долг: " + record.remainingDebt + ".";
    }
}
