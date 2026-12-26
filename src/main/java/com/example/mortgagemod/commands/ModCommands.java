package com.example.mortgagemod.commands;

import com.example.mortgagemod.casino.CasinoManager;
import com.example.mortgagemod.crime.CrimeManager;
import com.example.mortgagemod.economy.EconomyManager;
import com.example.mortgagemod.housing.ApartmentClass;
import com.example.mortgagemod.housing.MortgageManager;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.command.arguments.EntityArgument;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.text.StringTextComponent;

public class ModCommands {
    public static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(Commands.literal("city")
            .then(Commands.literal("balance")
                .executes(ctx -> {
                    ServerPlayerEntity player = ctx.getSource().getPlayerOrException();
                    int bal = EconomyManager.getBalance(player.getUUID());
                    player.sendMessage(new StringTextComponent("Баланс: " + bal), player.getUUID());
                    return 1;
                }))
            .then(Commands.literal("mortgage")
                .then(Commands.literal("take")
                    .then(Commands.argument("class", StringArgumentType.word())
                        .executes(ctx -> {
                            ServerPlayerEntity player = ctx.getSource().getPlayerOrException();
                            String clsName = StringArgumentType.getString(ctx, "class").toUpperCase();
                            ApartmentClass aptClass;
                            try {
                                aptClass = ApartmentClass.valueOf(clsName);
                            } catch (IllegalArgumentException e) {
                                player.sendMessage(new StringTextComponent("Классы: ECONOMY, COMFORT, LUXURY"), player.getUUID());
                                return 0;
                            }
                            boolean ok = MortgageManager.takeMortgage(player.getUUID(), aptClass);
                            String msg = ok
                                ? "Ипотека оформлена: " + aptClass.name() + ", сумма: " + aptClass.getPrice()
                                : "У вас уже есть активная ипотека.";
                            player.sendMessage(new StringTextComponent(msg), player.getUUID());
                            return ok ? 1 : 0;
                        })))
                .then(Commands.literal("pay")
                    .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                        .executes(ctx -> {
                            ServerPlayerEntity player = ctx.getSource().getPlayerOrException();
                            int amount = IntegerArgumentType.getInteger(ctx, "amount");
                            if (!EconomyManager.withdraw(player.getUUID(), amount)) {
                                player.sendMessage(new StringTextComponent("Недостаточно средств."), player.getUUID());
                                return 0;
                            }
                            String msg = MortgageManager.payInstallment(player.getUUID(), amount);
                            player.sendMessage(new StringTextComponent(msg), player.getUUID());
                            return 1;
                        })))
                .then(Commands.literal("penalty")
                    .executes(ctx -> {
                        ServerPlayerEntity player = ctx.getSource().getPlayerOrException();
                        String msg = MortgageManager.applyPenalty(player.getUUID());
                        player.sendMessage(new StringTextComponent(msg), player.getUUID());
                        return 1;
                    })))
            .then(Commands.literal("rob")
                .then(Commands.argument("target", EntityArgument.player())
                    .executes(ctx -> {
                        ServerPlayerEntity thief = ctx.getSource().getPlayerOrException();
                        ServerPlayerEntity target = EntityArgument.getPlayer(ctx, "target");
                        String msg = CrimeManager.attemptRobbery(thief.getUUID(), target.getUUID());
                        thief.sendMessage(new StringTextComponent(msg), thief.getUUID());
                        return 1;
                    })))
            .then(Commands.literal("bail")
                .executes(ctx -> {
                    ServerPlayerEntity player = ctx.getSource().getPlayerOrException();
                    String msg = CrimeManager.payFine(player.getUUID());
                    player.sendMessage(new StringTextComponent(msg), player.getUUID());
                    return 1;
                }))
            .then(Commands.literal("casino")
                .then(Commands.argument("bet", IntegerArgumentType.integer(1))
                    .executes(ctx -> {
                        ServerPlayerEntity player = ctx.getSource().getPlayerOrException();
                        int bet = IntegerArgumentType.getInteger(ctx, "bet");
                        String msg = CasinoManager.spin(player.getUUID(), bet);
                        player.sendMessage(new StringTextComponent(msg), player.getUUID());
                        return 1;
                    })))
        );
    }
}
