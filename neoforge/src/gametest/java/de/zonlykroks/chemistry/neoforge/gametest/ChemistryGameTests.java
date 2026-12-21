package de.zonlykroks.chemistry.neoforge.gametest;

import de.zonlykroks.chemistry.Chemistry;
import de.zonlykroks.chemistry.block.machine.reactor.ReactorBlockEntity;
import de.zonlykroks.chemistry.chem.reaction.Reactions;
import de.zonlykroks.chemistry.recipe.CrushingRecipes;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;
import de.zonlykroks.chemistry.transfer.FluidConstants;
import de.zonlykroks.chemistry.transfer.SingleSlotStorage;
import de.zonlykroks.chemistry.world.ChemistryWorldgen;

import java.util.function.Consumer;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.material.Fluids;

@Mod(Chemistry.MOD_ID)
public class ChemistryGameTests {
	private static final Identifier STRUCTURE = Identifier.withDefaultNamespace("empty");

	public ChemistryGameTests(IEventBus modBus) {
		modBus.addListener(ChemistryGameTests::registerFunctions);
		modBus.addListener(ChemistryGameTests::registerTests);
	}

	private static void registerFunctions(RegisterEvent event) {
		event.register(Registries.TEST_FUNCTION, Chemistry.id("fluid_capability"), () -> ChemistryGameTests::fluidCapability);
		event.register(Registries.TEST_FUNCTION, Chemistry.id("crusher_items"), () -> ChemistryGameTests::crusherItems);
		event.register(Registries.TEST_FUNCTION, Chemistry.id("pipe_into_chest"), () -> ChemistryGameTests::pipeIntoChest);
		event.register(Registries.TEST_FUNCTION, Chemistry.id("energy"), () -> ChemistryGameTests::energy);
		event.register(Registries.TEST_FUNCTION, Chemistry.id("content"), () -> ChemistryGameTests::content);
	}

	private static void registerTests(RegisterGameTestsEvent event) {
		Holder<TestEnvironmentDefinition<?>> environment = event.registerEnvironment(Chemistry.id("default"));
		for (String name : new String[] {"fluid_capability", "crusher_items", "pipe_into_chest", "energy", "content"}) {
			ResourceKey<Consumer<GameTestHelper>> function = ResourceKey.create(Registries.TEST_FUNCTION, Chemistry.id(name));
			event.registerTest(Chemistry.id(name), new FunctionGameTestInstance(function, new TestData<>(environment, STRUCTURE, 200, 1, true)));
		}
	}

	private static void fluidCapability(GameTestHelper helper) {
		BlockPos pos = new BlockPos(0, 1, 0);
		helper.setBlock(pos, ChemistryRegistry.get().machines().reactor().block());
		BlockPos absolute = helper.absolutePos(pos);
		ResourceHandler<FluidResource> handler = helper.getLevel().getCapability(Capabilities.Fluid.BLOCK, absolute, Direction.UP);
		helper.assertTrue(handler != null, "the reactor has a fluid handler");
		FluidResource water = FluidResource.of(Fluids.WATER);

		try (Transaction transaction = Transaction.openRoot()) {
			helper.assertTrue(handler.insert(water, 500, transaction) == 500, "500 mB of water go in");
		}
		helper.assertTrue(storedDroplets(helper, absolute) == 0, "an aborted transaction leaves the tank empty");

		try (Transaction transaction = Transaction.openRoot()) {
			helper.assertTrue(handler.insert(water, 1000, transaction) == 1000, "1000 mB of water go in");
			transaction.commit();
		}
		helper.assertTrue(storedDroplets(helper, absolute) == FluidConstants.BUCKET, "1000 mB are a bucket on our side");

		try (Transaction transaction = Transaction.openRoot()) {
			helper.assertTrue(handler.extract(water, 1000, transaction) == 0, "input tanks can't be drained by pipes");
		}
		int amount = 0;
		for (int i = 0; i < handler.size(); i++) {
			amount += handler.getAmountAsInt(i);
		}
		helper.assertTrue(amount == 1000, "the handler reports 1000 mB, got " + amount);
		helper.succeed();
	}

	private static long storedDroplets(GameTestHelper helper, BlockPos absolute) {
		ReactorBlockEntity reactor = (ReactorBlockEntity) helper.getLevel().getBlockEntity(absolute);
		return reactor.getFluidStorage(null).slots().stream().mapToLong(SingleSlotStorage::getAmount).sum();
	}

	private static void crusherItems(GameTestHelper helper) {
		BlockPos pos = new BlockPos(0, 1, 0);
		helper.setBlock(pos, ChemistryRegistry.get().machines().crusher().block());
		helper.setBlock(pos.west(), ChemistryRegistry.get().machines().creativeBattery());
		BlockPos absolute = helper.absolutePos(pos);
		CrushingRecipes.Entry recipe = CrushingRecipes.all().getFirst();
		ResourceHandler<ItemResource> input = helper.getLevel().getCapability(Capabilities.Item.BLOCK, absolute, Direction.UP);
		try (Transaction transaction = Transaction.openRoot()) {
			helper.assertTrue(input.insert(ItemResource.of(recipe.input()), 1, transaction) == 1, "the crusher takes " + recipe.input());
			transaction.commit();
		}
		helper.succeedWhen(() -> {
			ResourceHandler<ItemResource> output = helper.getLevel().getCapability(Capabilities.Item.BLOCK, absolute, Direction.NORTH);
			try (Transaction transaction = Transaction.openRoot()) {
				helper.assertTrue(output.extract(ItemResource.of(recipe.output()), 64, transaction) > 0, "the crusher made " + recipe.output());
			}
		});
	}

	private static void pipeIntoChest(GameTestHelper helper) {
		BlockPos pipe = new BlockPos(0, 1, 0);
		helper.setBlock(pipe, ChemistryRegistry.get().machines().itemPipe().block());
		helper.setBlock(pipe.east(), Blocks.CHEST);
		ResourceHandler<ItemResource> handler = helper.getLevel().getCapability(Capabilities.Item.BLOCK, helper.absolutePos(pipe), Direction.UP);
		try (Transaction transaction = Transaction.openRoot()) {
			helper.assertTrue(handler.insert(ItemResource.of(Blocks.COBBLESTONE), 4, transaction) == 4, "the pipe buffer takes 4 cobblestone");
			transaction.commit();
		}
		helper.succeedWhen(() -> {
			ChestBlockEntity chest = (ChestBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(pipe.east()));
			helper.assertTrue(chest.countItem(Blocks.COBBLESTONE.asItem()) == 4, "the pipe pushed everything into the chest");
		});
	}

	private static void energy(GameTestHelper helper) {
		BlockPos pos = new BlockPos(0, 1, 0);
		helper.setBlock(pos, ChemistryRegistry.get().machines().creativeBattery());
		EnergyHandler battery = helper.getLevel().getCapability(Capabilities.Energy.BLOCK, helper.absolutePos(pos), Direction.UP);
		try (Transaction transaction = Transaction.openRoot()) {
			helper.assertTrue(battery.extract(1000, transaction) == 1000, "the creative battery gives energy");
			helper.assertTrue(battery.insert(1000, transaction) == 0, "and takes none");
		}
		helper.succeed();
	}

	private static void content(GameTestHelper helper) {
		helper.assertTrue(Reactions.all().size() > 700, "the reactions are loaded");
		var plains = helper.getLevel().registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(Biomes.PLAINS).value();
		var ore = ChemistryWorldgen.enabledOres().getFirst();
		helper.assertTrue(plains.getGenerationSettings().features().stream().anyMatch(step -> step.stream().anyMatch(feature -> feature.is(ore))),
			"plains generate " + ore.identifier());
		ItemStack mortar = new ItemStack(ChemistryRegistry.get().tools().mortar());
		ItemStackTemplate remainder = mortar.getCraftingRemainder();
		helper.assertTrue(remainder != null && remainder.create().getDamageValue() == 1, "a used mortar comes back worn");
		helper.succeed();
	}
}
