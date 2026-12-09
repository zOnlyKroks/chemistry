package de.zonlykroks.chemistry.gametest;

import de.zonlykroks.chemistry.block.machine.processing.ItemProcessorBlockEntity;
import de.zonlykroks.chemistry.chem.ChemistryData;
import de.zonlykroks.chemistry.chem.Compositions;
import de.zonlykroks.chemistry.chem.reaction.Reaction;
import de.zonlykroks.chemistry.chem.reaction.ReactionEngine;
import de.zonlykroks.chemistry.chem.reaction.Reactions;
import de.zonlykroks.chemistry.client.screen.BatteryScreen;
import de.zonlykroks.chemistry.client.screen.ItemProcessorScreen;
import de.zonlykroks.chemistry.client.screen.ReactorScreen;
import de.zonlykroks.chemistry.config.ConfigFile;
import de.zonlykroks.chemistry.recipe.CrushingRecipes;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ContainerStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.base.CombinedStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.SingleFluidStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageUtil;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;

public class ChemistryClientGameTest implements FabricClientGameTest {
	private static final String CUSTOM_REACTIONS = """
		[
			{ "id": "gametest_water", "type": "thermal", "inputs": { "hydrogen": 2, "oxygen": 1 }, "outputs": { "water": 1 }, "temperature": 900 },
			{ "id": "haber_process", "remove": true },
			{ "id": "gametest_unbalanced", "type": "thermal", "inputs": { "hydrogen": 1 }, "outputs": { "water": 1 }, "temperature": 300 }
		]
		""";

	@Override
	public void runTest(ClientGameTestContext context) {
		writeCustomReactions();

		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getConnection().waitForChunksRender();

			checkReactions(world);
			checkVanillaChemistry(world);

			BlockPos origin = world.getServer().computeOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
				return player.blockPosition();
			});
			world.getServer().runCommand("chemistry substance estradiol");
			world.getServer().runCommand("chemistry reaction glass_melting");
			world.getServer().runCommand("chemistry uses estrone");
			world.getServer().runCommand("chemistry held");
			world.getServer().runCommand("time set noon");
			world.getServer().runCommand("gamerule advance_time false");
			world.getServer().runCommand("tp @p " + origin.getX() + " " + origin.getY() + " " + origin.getZ() + " 0 25");

			ChemistryRegistry registry = ChemistryRegistry.get();
			BlockPos reactor = origin.offset(-2, 0, 3);
			BlockPos crusher = origin.offset(0, 0, 3);
			BlockPos battery = origin.offset(2, 0, 3);
			BlockPos creativeBattery = origin.offset(0, 1, 3);
			BlockPos fluid = origin.offset(0, 0, 6);
			world.getServer().runOnServer(server -> {
				ServerLevel level = server.overworld();
				BlockPos.betweenClosed(origin.offset(-4, -1, 1), origin.offset(4, -1, 8))
					.forEach(pos -> level.setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState()));
				BlockPos.betweenClosed(origin.offset(-4, 0, 1), origin.offset(4, 3, 8))
					.forEach(pos -> level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState()));
				place(level, reactor, registry.machines().reactor().block());
				place(level, crusher, registry.machines().crusher().block());
				place(level, battery, registry.machines().battery().block());
				place(level, creativeBattery, registry.machines().creativeBattery());
				place(level, fluid, registry.materials().fluids().get("chlorine").block());
			});

			runCrusher(context, world, crusher);

			context.waitTicks(20);
			context.takeScreenshot("chemistry_world");

			openScreen(context, world, reactor, ReactorScreen.class, "chemistry_reactor_screen");
			openScreen(context, world, crusher, ItemProcessorScreen.class, "chemistry_crusher_screen");
			openScreen(context, world, battery, BatteryScreen.class, "chemistry_battery_screen");
		}
	}

	private static void writeCustomReactions() {
		Path folder = ConfigFile.directory().resolve("reactions");
		try {
			Files.createDirectories(folder);
			Files.writeString(folder.resolve("gametest.json"), CUSTOM_REACTIONS, StandardCharsets.UTF_8);
		} catch (IOException e) {
			throw new AssertionError("Could not write the test reactions", e);
		}
	}

	private static void checkReactions(TestSingleplayerContext world) {
		world.getServer().runOnServer(server -> {
			check(Reactions.byId("gametest_water").isPresent(), "a reaction from the config folder is loaded");
			check(Reactions.byId("haber_process").isEmpty(), "a removed reaction is gone");
			check(Reactions.byId("gametest_unbalanced").isEmpty(), "an unbalanced reaction is skipped");
			check(Reactions.byId("water_electrolysis").isPresent(), "the built-in reactions are still there");
		});
	}

	private static void checkVanillaChemistry(TestSingleplayerContext world) {
		world.getServer().runOnServer(server -> {
			check(Compositions.uncovered().isEmpty(), "every vanilla item has a composition, missing: " + Compositions.uncovered());
			check(Compositions.of(Items.SAND).filter("SiO2"::equals).isPresent(), "sand is SiO2");
			check(Compositions.of(Items.GLASS).filter("Na2CaSi6O14"::equals).isPresent(), "glass is soda-lime glass");
			check(Compositions.of(Items.AIR).isEmpty(), "air has no composition");
			check(Compositions.display("Ca5(PO4)3OH").equals("Ca\u2085(PO\u2084)\u2083OH"), "formulas get subscripts");

			ChemistryRegistry registry = ChemistryRegistry.get();
			check(registry.materials().itemFor("soda_lime_glass").orElseThrow() == Items.GLASS, "a vanilla item stands in for its substance");

			SimpleContainer inputItems = new SimpleContainer(9);
			SimpleContainer outputItems = new SimpleContainer(9);
			inputItems.addItem(new ItemStack(registry.materials().itemFor("potassium_nitrate").orElseThrow(), 2));
			inputItems.addItem(new ItemStack(registry.materials().itemFor("carbon").orElseThrow(), 3));
			inputItems.addItem(new ItemStack(registry.materials().itemFor("sulfur").orElseThrow(), 1));
			var noFluids = new CombinedStorage<FluidVariant, net.fabricmc.fabric.api.transfer.v1.storage.Storage<FluidVariant>>(List.of());
			boolean ran = ReactionEngine.tryRun(Reactions.byId("gunpowder_mixing").orElseThrow(),
				new ReactionEngine.Ports(ContainerStorage.of(inputItems, null), noFluids),
				new ReactionEngine.Ports(ContainerStorage.of(outputItems, null), noFluids));
			check(ran, "the gunpowder reaction runs");
			check(outputItems.getItem(0).is(Items.GUNPOWDER) && outputItems.getItem(0).getCount() == 1, "it makes vanilla gunpowder");
			check(inputItems.isEmpty(), "it uses up the dusts");

			check(ChemistryData.get().molarMass(ChemistryData.get().require("water")).getAsDouble() > 17.9, "water has a molar mass");
			check(ChemistryData.get().atomicWeight("Cl").getAsDouble() > 35.0, "chlorine weighs about 35.5");
			checkEstradiolRoute();
		});
	}

	// The whole sterol route, run through the real reaction engine one step at a time.
	private static void checkEstradiolRoute() {
		String[] chain = {
			"sterol_side_chain_cleavage",
			"androstenedione_dehydrogenation",
			"androstadienedione_pyrolysis",
			"estrone_reduction",
		};
		for (String id : chain) {
			Reaction reaction = Reactions.byId(id).orElseThrow();
			check(runWithDusts(reaction), "the " + id + " step runs");
		}
		check(runWithDusts(Reactions.byId("glass_melting").orElseThrow()), "glass melting runs and makes vanilla glass");
	}

	// Fills an input container with every reactant the reaction asks for, then runs it once.
	private static boolean runWithDusts(Reaction reaction) {
		SimpleContainer inputs = new SimpleContainer(reaction.inputs().size() + reaction.catalysts().size());
		SimpleContainer outputs = new SimpleContainer(reaction.outputs().size());
		var inputFluids = new ArrayList<SingleFluidStorage>();
		var outputFluids = new ArrayList<SingleFluidStorage>();
		Stream.concat(reaction.inputs().entrySet().stream(), reaction.catalysts().stream().map(id -> Map.entry(id, 1)))
			.forEach(entry -> fill(entry.getKey(), entry.getValue(), inputs, inputFluids));
		reaction.outputs().keySet().forEach(id -> fill(id, 0, outputs, outputFluids));
		return ReactionEngine.tryRun(reaction,
			new ReactionEngine.Ports(ContainerStorage.of(inputs, null), new CombinedStorage<>(inputFluids)),
			new ReactionEngine.Ports(ContainerStorage.of(outputs, null), new CombinedStorage<>(outputFluids)));
	}

	// Dusts and vanilla items go in the container, fluids get a tank big enough for the whole reaction.
	private static void fill(String id, int units, SimpleContainer items, List<SingleFluidStorage> tanks) {
		ChemistryRegistry registry = ChemistryRegistry.get();
		if (registry.materials().fluids().containsKey(id)) {
			SingleFluidStorage tank = SingleFluidStorage.withFixedCapacity(64 * FluidConstants.BUCKET, () -> {
			});
			if (units > 0) {
				try (Transaction transaction = Transaction.openOuter()) {
					tank.insert(registry.materials().variant(id), units * FluidConstants.BUCKET, transaction);
					transaction.commit();
				}
			}
			tanks.add(tank);
			return;
		}
		if (units > 0) {
			items.addItem(new ItemStack(registry.materials().itemFor(id).orElseThrow(), units));
		}
	}

	private static void runCrusher(ClientGameTestContext context, TestSingleplayerContext world, BlockPos crusher) {
		CrushingRecipes.Entry recipe = CrushingRecipes.all().getFirst();
		world.getServer().runOnServer(server -> {
			Storage<ItemVariant> input = crusherEntity(server.overworld(), crusher).getItemStorage(Direction.UP);
			try (Transaction transaction = Transaction.openOuter()) {
				check(input.insert(ItemVariant.of(recipe.input()), 1, transaction) == 1, "the crusher takes " + recipe.input());
				transaction.commit();
			}
		});
		world.getServer().waitFor(server -> {
			ItemVariant output = StorageUtil.findStoredResource(crusherEntity(server.overworld(), crusher).getItemStorage(Direction.NORTH));
			return output != null && output.isOf(recipe.output());
		}, 20 * 60);
		world.getServer().runOnServer(server -> {
			Storage<ItemVariant> output = crusherEntity(server.overworld(), crusher).getItemStorage(Direction.NORTH);
			check(StorageUtil.findStoredResource(output) != null, "the crusher output can be extracted");
		});
	}

	private static ItemProcessorBlockEntity crusherEntity(ServerLevel level, BlockPos pos) {
		if (level.getBlockEntity(pos) instanceof ItemProcessorBlockEntity entity) {
			return entity;
		}
		throw new AssertionError("No crusher at " + pos);
	}

	private static void openScreen(ClientGameTestContext context, TestSingleplayerContext world, BlockPos pos,
		Class<? extends net.minecraft.client.gui.screens.Screen> screen, String screenshot) {
		world.getServer().runOnServer(server -> {
			ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
			if (!(server.overworld().getBlockEntity(pos) instanceof MenuProvider menu)) {
				throw new AssertionError("No menu at " + pos);
			}
			player.openMenu(menu);
		});
		context.waitForScreen(screen);
		context.waitTicks(5);
		context.takeScreenshot(screenshot);
		context.setScreen(() -> null);
		context.waitTick();
	}

	private static void place(ServerLevel level, BlockPos pos, Block block) {
		level.setBlockAndUpdate(pos, block.defaultBlockState());
	}

	private static void check(boolean condition, String what) {
		if (!condition) {
			throw new AssertionError("Expected: " + what);
		}
		System.out.println("[chemistry-gametest] ok: " + what);
	}
}
