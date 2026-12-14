package nl.donuthud.client;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;

import net.minecraft.network.chat.Component;

import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

import nl.donuthud.client.game.GameManager;

/** /dhud ... (client side only, never sent to the server). */
public final class Commands {
	private Commands() {
	}

	private static int say(CommandContext<FabricClientCommandSource> c, String msg) {
		c.getSource().sendFeedback(Component.literal("[Donutmod] " + msg));
		return Command.SINGLE_SUCCESS;
	}

	private static com.mojang.brigadier.builder.LiteralArgumentBuilder<FabricClientCommandSource> game(String name, GameManager.Type type) {
		return ClientCommands.literal(name).executes(c -> {
			GameManager.openLobby(type);
			return say(c, type.label + " lobby open.");
		});
	}

	private static String setKeyword(String which, String word) {
		Config c = Config.I;
		switch (which) {
			case "join":
				c.joinKeyword = word;
				return "Join word is now " + word;
			case "wheel":
				c.wheelKeyword = word;
				return "Wheel word is now " + word;
			case "race":
				c.raceKeyword = word;
				return "Race word is now " + word;
			case "raffle":
				c.raffleKeyword = word;
				return "Raffle word is now " + word;
			case "heads":
				c.headsKeyword = word;
				return "Heads word is now " + word;
			case "tails":
				c.tailsKeyword = word;
				return "Tails word is now " + word;
			default:
				return "Unknown game. Use join, wheel, race, raffle, heads or tails.";
		}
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
				.then(ClientCommands.literal("chatlog").executes(c -> {
					java.util.List<ChatParser.Seen> seen = ChatParser.seen(8);
					if (seen.isEmpty()) {
						return say(c, "No money messages seen yet.");
					}
					for (ChatParser.Seen s : seen) {
						say(c, (s.matched() ? "[OK] " : "[??] ") + s.text());
					}
					return Command.SINGLE_SUCCESS;
				}))
				.then(ClientCommands.literal("confirm").executes(c -> {
					PayConfirm.confirm();
					return Command.SINGLE_SUCCESS;
				}))
				.then(ClientCommands.literal("cancel").executes(c -> {
					PayConfirm.cancel();
					return Command.SINGLE_SUCCESS;
				}))
				.then(ClientCommands.literal("tiktok")
						.then(ClientCommands.literal("connect").then(ClientCommands.argument("user", StringArgumentType.word())
								.executes(c -> {
									TikTokManager.connect(StringArgumentType.getString(c, "user"));
									return say(c, "Connecting... watch the status in the menu (TikTok LIVE).");
								})))
						.then(ClientCommands.literal("disconnect").executes(c -> {
							TikTokManager.disconnect();
							return say(c, "Disconnected.");
						}))
						.then(ClientCommands.literal("status").executes(c -> say(c, TikTokManager.message()))))
				.then(ClientCommands.literal("keyword")
						.then(ClientCommands.argument("game", StringArgumentType.word())
								.then(ClientCommands.argument("word", StringArgumentType.word()).executes(c ->
										say(c, setKeyword(StringArgumentType.getString(c, "game"), StringArgumentType.getString(c, "word")))))))
				.then(ClientCommands.literal("poll").then(ClientCommands.argument("text", StringArgumentType.greedyString())
						.executes(c -> {
							String[] parts = StringArgumentType.getString(c, "text").split("\\|");
							if (parts.length < 3) {
								return say(c, "Use: /dhud poll Question | Option A | Option B | ...");
							}
							Config.I.pollQuestion = parts[0].trim();
							java.util.List<String> opts = new java.util.ArrayList<>();
							for (int i = 1; i < parts.length && opts.size() < 5; i++) {
								if (!parts[i].isBlank()) {
									opts.add(parts[i].trim());
								}
							}
							Config.I.pollOptions = opts;
							GameManager.openLobby(GameManager.Type.POLL);
							return say(c, "Poll open: viewers vote with !1 !2 ...");
						})))
				.then(ClientCommands.literal("giveaway")
						.then(ClientCommands.literal("remove").then(ClientCommands.argument("name", StringArgumentType.word())
								.executes(c -> say(c, GameManager.removeEntry(StringArgumentType.getString(c, "name"))
										? "Removed from the giveaway." : "Not found (or the giveaway already started)."))))
						.then(ClientCommands.literal("open").executes(c -> {
							GameManager.openLobby(GameManager.Type.GIVEAWAY);
							return say(c, "Giveaway open. Viewers type " + Config.I.joinKeyword);
						})))
				.then(ClientCommands.literal("game")
						.then(game("wheel", GameManager.Type.WHEEL))
						.then(game("race", GameManager.Type.RACE))
						.then(game("raffle", GameManager.Type.RAFFLE))
						.then(game("giveaway", GameManager.Type.GIVEAWAY))
						.then(game("coinflip", GameManager.Type.COINFLIP))
						.then(game("reaction", GameManager.Type.REACTION))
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
