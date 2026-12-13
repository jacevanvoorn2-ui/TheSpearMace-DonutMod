package nl.donuthud.client;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;

import net.minecraft.network.chat.Component;

import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

import nl.donuthud.client.game.GameManager;

/** /dhud ... (client side only, never sent to the server). */
public final class Commands {
	private Commands() {
	}

	private static int say(com.mojang.brigadier.context.CommandContext<FabricClientCommandSource> c, String msg) {
		c.getSource().sendFeedback(Component.literal("[DonutHUD] " + msg));
		return Command.SINGLE_SUCCESS;
	}

	public static void register(CommandDispatcher<FabricClientCommandSource> d) {
		d.register(ClientCommands.literal("dhud")
				.executes(c -> {
					DonutHudClient.openMenuLater();
					return Command.SINGLE_SUCCESS;
				})
				.then(ClientCommands.literal("menu").executes(c -> {
					DonutHudClient.openMenuLater();
					return Command.SINGLE_SUCCESS;
				}))
				.then(ClientCommands.literal("test").executes(c -> {
					ProfitTracker.record(Kind.RECEIVED, 12_500, "TestUser");
					return say(c, "Simulated a $12.5K payment.");
				}))
				.then(ClientCommands.literal("bigtest").executes(c -> {
					ProfitTracker.record(Kind.RECEIVED, Math.max(Config.I.bigPayment, 2_000_000), "BigSpender");
					return say(c, "Simulated a big payment (sword rain).");
				}))
				.then(ClientCommands.literal("reset").executes(c -> {
					ProfitTracker.reset();
					return say(c, "Session reset.");
				}))
				.then(ClientCommands.literal("add").then(ClientCommands.argument("amount", DoubleArgumentType.doubleArg(0))
						.executes(c -> {
							ProfitTracker.record(Kind.SOLD, DoubleArgumentType.getDouble(c, "amount"), "manual");
							return say(c, "Added to profit.");
						})))
				.then(ClientCommands.literal("sub").then(ClientCommands.argument("amount", DoubleArgumentType.doubleArg(0))
						.executes(c -> {
							ProfitTracker.record(Kind.BOUGHT, DoubleArgumentType.getDouble(c, "amount"), "manual");
							return say(c, "Subtracted from profit.");
						})))
				.then(ClientCommands.literal("game")
						.then(ClientCommands.literal("wheel").executes(c -> {
							GameManager.openLobby(GameManager.Type.WHEEL);
							return say(c, "Wheel lobby open.");
						}))
						.then(ClientCommands.literal("race").executes(c -> {
							GameManager.openLobby(GameManager.Type.RACE);
							return say(c, "Horse race lobby open.");
						}))
						.then(ClientCommands.literal("raffle").executes(c -> {
							GameManager.openLobby(GameManager.Type.RAFFLE);
							return say(c, "Raffle lobby open.");
						}))
						.then(ClientCommands.literal("start").executes(c -> say(c,
								GameManager.start() ? "Started!" : "Cannot start (no lobby or not enough entries).")))
						.then(ClientCommands.literal("stop").executes(c -> {
							GameManager.stop();
							return say(c, "Game stopped.");
						}))
						.then(ClientCommands.literal("fill").executes(c -> {
							GameManager.fillTest();
							return say(c, "Added test viewers.");
						}))
						.then(ClientCommands.literal("add").then(ClientCommands.argument("name", StringArgumentType.word())
								.executes(c -> say(c, GameManager.addEntry(StringArgumentType.getString(c, "name"))
										? "Added." : "Could not add (no lobby, duplicate or full)."))))));
	}
}
