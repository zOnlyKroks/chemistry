package de.zonlykroks.chemistry.command;

import de.zonlykroks.chemistry.chem.ChemistryData;
import de.zonlykroks.chemistry.chem.Compositions;
import de.zonlykroks.chemistry.chem.Isotope;
import de.zonlykroks.chemistry.chem.Substance;
import de.zonlykroks.chemistry.chem.reaction.Reaction;
import de.zonlykroks.chemistry.chem.reaction.Reactions;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Stream;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.ServerOnlyCustomSuggestion;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

// /chemistry, a read-only look at the loaded data: what a substance is, what a reaction needs, what makes or uses a
// substance, and the composition of whatever is in your hand. Everyone may run it, it changes nothing.
public final class ChemistryCommands {
	private static final String SUBSTANCE = "substance";
	private static final String REACTION = "reaction";
	private static final int MAX_LISTED = 24;
	private static final int MAX_SUGGESTIONS = 64;

	private static final DynamicCommandExceptionType UNKNOWN_SUBSTANCE =
		new DynamicCommandExceptionType(id -> Component.literal("No substance called " + id));
	private static final DynamicCommandExceptionType UNKNOWN_REACTION =
		new DynamicCommandExceptionType(id -> Component.literal("No reaction called " + id));
	private static final SimpleCommandExceptionType NOT_A_PLAYER =
		new SimpleCommandExceptionType(Component.literal("Only a player can hold an item"));

	private ChemistryCommands() {
	}

	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) -> dispatcher.register(
			Commands.literal("chemistry")
				.then(substanceNode())
				.then(reactionNode())
				.then(usesNode())
				.then(Commands.literal("held").executes(ChemistryCommands::held))));
	}

	private static LiteralArgumentBuilder<CommandSourceStack> substanceNode() {
		return Commands.literal("substance").then(Commands.argument(SUBSTANCE, StringArgument.word())
			.suggests(suggesting(ChemistryCommands::substanceIds))
			.executes(context -> {
				Substance substance = requireSubstance(context);
				send(context, heading(substance.displayName() + "  " + Compositions.display(substance.formula())));
				send(context, detail("State", substance.state().name().toLowerCase(Locale.ROOT)));
				ChemistryData.get().molarMass(substance).ifPresent(mass -> send(context, detail("Molar mass", number(mass) + " g/mol")));
				substance.formationEnthalpy().ifPresent(enthalpy -> send(context, detail("Formation enthalpy", number(enthalpy) + " kJ/mol")));
				substance.boilingPoint().ifPresent(kelvin -> send(context, detail("Boils at", number(kelvin) + " K")));
				if (substance instanceof Isotope isotope) {
					isotope.abundance().ifPresent(percent -> send(context, detail("Natural abundance", number(percent) + " %")));
					isotope.halfLifeSeconds().ifPresent(seconds -> send(context, detail("Half-life", halfLife(seconds))));
				}
				substance.ore().ifPresent(ore -> send(context, detail("Ore", substance.oreName() + ", y " + ore.minY() + " to " + ore.maxY())));
				return 1;
			}));
	}

	private static LiteralArgumentBuilder<CommandSourceStack> reactionNode() {
		return Commands.literal("reaction").then(Commands.argument(REACTION, StringArgument.word())
			.suggests(suggesting(() -> Reactions.all().stream().map(Reaction::id)))
			.executes(context -> {
				String id = StringArgument.getString(context, REACTION);
				Reaction reaction = Reactions.byId(id).orElseThrow(() -> UNKNOWN_REACTION.create(id));
				send(context, heading(reaction.id()));
				send(context, detail("Equation", equation(reaction)));
				send(context, detail("Machine", reaction.type().name().toLowerCase(Locale.ROOT)));
				send(context, detail("Temperature", temperatureRange(reaction)));
				if (reaction.minPressureBar() > 1) {
					send(context, detail("Pressure", "at least " + reaction.minPressureBar() + " bar"));
				}
				if (!reaction.catalysts().isEmpty()) {
					send(context, detail("Catalysts", String.join(", ", reaction.catalysts())));
				}
				ChemistryData.get().reactionEnthalpy(reaction, reaction.temperatureKelvin())
					.ifPresent(enthalpy -> send(context, detail("Heat of reaction", number(enthalpy) + " kJ, "
						+ (enthalpy < 0 ? "released" : "absorbed"))));
				return 1;
			}));
	}

	private static LiteralArgumentBuilder<CommandSourceStack> usesNode() {
		return Commands.literal("uses").then(Commands.argument(SUBSTANCE, StringArgument.word())
			.suggests(suggesting(ChemistryCommands::substanceIds))
			.executes(context -> {
				Substance substance = requireSubstance(context);
				List<Reaction> made = reactionsWith(substance.id(), true);
				List<Reaction> consumed = reactionsWith(substance.id(), false);
				send(context, heading(substance.displayName()));
				listReactions(context, "Made by", made);
				listReactions(context, "Used in", consumed);
				if (made.isEmpty() && consumed.isEmpty()) {
					send(context, detail("Reactions", "none, this one only comes from ore or a crusher"));
				}
				return made.size() + consumed.size();
			}));
	}

	private static int held(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		ServerPlayer player = context.getSource().getPlayer();
		if (player == null) {
			throw NOT_A_PLAYER.create();
		}
		ItemStack stack = player.getMainHandItem();
		if (stack.isEmpty()) {
			send(context, detail("Hand", "empty"));
			return 0;
		}
		send(context, heading(stack.getHoverName().getString()));
		Optional<String> formula = Compositions.of(stack.getItem());
		send(context, detail("Composition", formula.map(Compositions::display).orElse("none")));
		formula.flatMap(ChemistryCommands::substanceOf)
			.ifPresent(substance -> ChemistryData.get().molarMass(substance)
				.ifPresent(mass -> send(context, detail("Molar mass", number(mass) + " g/mol"))));
		return formula.isPresent() ? 1 : 0;
	}

	// A composition is only a formula, so this finds the substance behind it when there is exactly one.
	private static Optional<Substance> substanceOf(String formula) {
		List<Substance> matches = allSubstances().filter(substance -> substance.formula().equals(formula)).limit(2).toList();
		return matches.size() == 1 ? Optional.of(matches.getFirst()) : Optional.empty();
	}

	private static void listReactions(CommandContext<CommandSourceStack> context, String label, List<Reaction> reactions) {
		if (reactions.isEmpty()) {
			return;
		}
		send(context, detail(label, reactions.size() + (reactions.size() == 1 ? " reaction" : " reactions")));
		reactions.stream().limit(MAX_LISTED).forEach(reaction -> send(context, Component.literal("  " + reaction.id() + ": ")
			.withStyle(ChatFormatting.DARK_GRAY)
			.append(Component.literal(equation(reaction)).withStyle(ChatFormatting.GRAY))));
		if (reactions.size() > MAX_LISTED) {
			send(context, Component.literal("  and " + (reactions.size() - MAX_LISTED) + " more").withStyle(ChatFormatting.DARK_GRAY));
		}
	}

	private static List<Reaction> reactionsWith(String id, boolean asOutput) {
		List<Reaction> found = new ArrayList<>();
		for (Reaction reaction : Reactions.all()) {
			if ((asOutput ? reaction.outputs() : reaction.inputs()).containsKey(id)) {
				found.add(reaction);
			}
		}
		return found;
	}

	// "2 H2O -> 2 H2 + O2", with the formulas rather than the ids, since that is what a chemist reads
	private static String equation(Reaction reaction) {
		return side(reaction.inputs()) + " → " + side(reaction.outputs());
	}

	private static String side(Map<String, Integer> side) {
		List<String> parts = new ArrayList<>();
		side.forEach((id, amount) -> {
			String formula = ChemistryData.get().substance(id).map(Substance::formula).orElse(id);
			parts.add(amount == 1 ? formula : amount + " " + formula);
		});
		return String.join(" + ", parts);
	}

	private static String temperatureRange(Reaction reaction) {
		if (reaction.maxTemperatureKelvin() == Integer.MAX_VALUE) {
			return "at least " + reaction.temperatureKelvin() + " K";
		}
		return reaction.temperatureKelvin() + " to " + reaction.maxTemperatureKelvin() + " K";
	}

	private static String halfLife(double seconds) {
		if (seconds < 60) {
			return number(seconds) + " s";
		}
		if (seconds < 3600) {
			return number(seconds / 60) + " min";
		}
		if (seconds < 86_400) {
			return number(seconds / 3600) + " h";
		}
		double years = seconds / 31_556_952.0;
		return years < 1 ? number(seconds / 86_400) + " days" : number(years) + " years";
	}

	private static Substance requireSubstance(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		String id = StringArgument.getString(context, SUBSTANCE);
		return ChemistryData.get().substance(id).orElseThrow(() -> UNKNOWN_SUBSTANCE.create(id));
	}

	private static Stream<String> substanceIds() {
		return allSubstances().map(Substance::id);
	}

	private static Stream<Substance> allSubstances() {
		ChemistryData data = ChemistryData.get();
		return Stream.<Substance>concat(Stream.concat(data.elements().stream(), data.compounds().stream()), data.isotopes().stream());
	}

	// Resolved on the server when the client asks, so the suggestions always match the data that is actually loaded.
	private static SuggestionProvider<CommandSourceStack> suggesting(Supplier<Stream<String>> options) {
		ServerOnlyCustomSuggestion suggestion = (server, context, builder) -> {
			String typed = builder.getRemaining().toLowerCase(Locale.ROOT);
			options.get().filter(option -> option.startsWith(typed)).sorted().limit(MAX_SUGGESTIONS).forEach(builder::suggest);
			return builder.buildFuture();
		};
		return suggestion.toBrigadier();
	}

	private static String number(double value) {
		double rounded = Math.abs(value);
		String format = rounded >= 100 ? "%.1f" : rounded >= 1 ? "%.3f" : "%.5f";
		return String.format(Locale.ROOT, format, value);
	}

	private static MutableComponent heading(String text) {
		return Component.literal(text).withStyle(ChatFormatting.AQUA);
	}

	private static MutableComponent detail(String label, String value) {
		return Component.literal(label + ": ").withStyle(ChatFormatting.DARK_AQUA)
			.append(Component.literal(value).withStyle(ChatFormatting.GRAY));
	}

	private static void send(CommandContext<CommandSourceStack> context, Component line) {
		Supplier<Component> message = () -> line;
		context.getSource().sendSuccess(message, false);
	}
}
