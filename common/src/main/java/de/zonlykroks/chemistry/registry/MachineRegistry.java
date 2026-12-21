package de.zonlykroks.chemistry.registry;

import de.zonlykroks.chemistry.Chemistry;
import de.zonlykroks.chemistry.block.MachineBlock;
import de.zonlykroks.chemistry.block.MachineBlockEntity;
import de.zonlykroks.chemistry.block.TickingEntityBlock;
import de.zonlykroks.chemistry.block.conduit.CableBlockEntity;
import de.zonlykroks.chemistry.block.conduit.ConduitBlock;
import de.zonlykroks.chemistry.block.conduit.ConduitBlockEntity;
import de.zonlykroks.chemistry.block.conduit.HeatPipeBlockEntity;
import de.zonlykroks.chemistry.block.conduit.ItemPipeBlockEntity;
import de.zonlykroks.chemistry.block.conduit.PressureTubeBlockEntity;
import de.zonlykroks.chemistry.block.conduit.TubeBlockEntity;
import de.zonlykroks.chemistry.block.machine.AirSeparatorBlockEntity;
import de.zonlykroks.chemistry.block.machine.processing.CrusherBlockEntity;
import de.zonlykroks.chemistry.block.machine.processing.PressBlockEntity;
import de.zonlykroks.chemistry.block.machine.reactor.DecayChamberBlockEntity;
import de.zonlykroks.chemistry.block.machine.reactor.DistillationColumnBlockEntity;
import de.zonlykroks.chemistry.block.machine.reactor.ElectrolyzerBlockEntity;
import de.zonlykroks.chemistry.block.machine.reactor.IsotopeSeparatorBlockEntity;
import de.zonlykroks.chemistry.block.machine.reactor.OreSeparatorBlockEntity;
import de.zonlykroks.chemistry.block.machine.reactor.PressureReactorBlockEntity;
import de.zonlykroks.chemistry.block.machine.reactor.ReactorBlockEntity;
import de.zonlykroks.chemistry.block.machine.tank.CondenserBlockEntity;
import de.zonlykroks.chemistry.block.machine.tank.FluidTankBlockEntity;
import de.zonlykroks.chemistry.block.machine.tank.SingleTankBlockEntity;
import de.zonlykroks.chemistry.block.machine.tank.WaterPumpBlockEntity;
import de.zonlykroks.chemistry.block.power.BatteryBlockEntity;
import de.zonlykroks.chemistry.block.power.CreativeBatteryBlockEntity;
import de.zonlykroks.chemistry.block.power.GasTurbineBlockEntity;
import de.zonlykroks.chemistry.block.power.SolarPanelBlockEntity;
import de.zonlykroks.chemistry.block.pressure.PressureGeneratorBlockEntity;
import de.zonlykroks.chemistry.block.pressure.PressureSource;
import de.zonlykroks.chemistry.block.thermal.CryocoolerBlockEntity;
import de.zonlykroks.chemistry.block.thermal.HeatShuntBlockEntity;
import de.zonlykroks.chemistry.block.thermal.HeaterBlockEntity;
import de.zonlykroks.chemistry.block.thermal.ThermalStorage;
import de.zonlykroks.chemistry.block.vent.GasVentBlockEntity;
import de.zonlykroks.chemistry.block.vent.ItemVoidBlockEntity;
import de.zonlykroks.chemistry.menu.MachineMenu;
import de.zonlykroks.chemistry.menu.machine.AirSeparatorMenu;
import de.zonlykroks.chemistry.menu.machine.BatteryMenu;
import de.zonlykroks.chemistry.menu.machine.CondenserMenu;
import de.zonlykroks.chemistry.menu.machine.CrusherMenu;
import de.zonlykroks.chemistry.menu.machine.CryocoolerMenu;
import de.zonlykroks.chemistry.menu.machine.GasTurbineMenu;
import de.zonlykroks.chemistry.menu.machine.HeatShuntMenu;
import de.zonlykroks.chemistry.menu.machine.HeaterMenu;
import de.zonlykroks.chemistry.menu.machine.PressMenu;
import de.zonlykroks.chemistry.menu.machine.PressureGeneratorMenu;
import de.zonlykroks.chemistry.menu.machine.ReactorMenu;
import de.zonlykroks.chemistry.menu.machine.SingleTankMenu;
import de.zonlykroks.chemistry.menu.machine.VoidMenu;
import de.zonlykroks.chemistry.multiblock.NuclearReactorBlockEntity;
import de.zonlykroks.chemistry.multiblock.ParticleAcceleratorBlockEntity;
import de.zonlykroks.chemistry.multiblock.ReactorPortBlockEntity;
import de.zonlykroks.chemistry.transfer.BlockLookup;
import de.zonlykroks.chemistry.transfer.SidedStorageBlockEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class MachineRegistry {
	private final List<Machine<?, ?>> machines = new ArrayList<>();
	private final List<Conduit<?>> conduits = new ArrayList<>();
	private final List<Block> cubeBlocks = new ArrayList<>();
	private final List<Block> customModelBlocks = new ArrayList<>();

	private Machine<ReactorBlockEntity, ReactorMenu> reactor;
	private Machine<PressureReactorBlockEntity, ReactorMenu> pressureReactor;
	private Machine<ElectrolyzerBlockEntity, ReactorMenu> electrolyzer;
	private Machine<OreSeparatorBlockEntity, ReactorMenu> oreSeparator;
	private Machine<DistillationColumnBlockEntity, ReactorMenu> distillationColumn;
	private Machine<HeaterBlockEntity, HeaterMenu> heater;
	private Machine<CryocoolerBlockEntity, CryocoolerMenu> cryocooler;
	private Machine<PressureGeneratorBlockEntity, PressureGeneratorMenu> pressureGenerator;
	private Machine<AirSeparatorBlockEntity, AirSeparatorMenu> airSeparator;
	private Machine<CrusherBlockEntity, CrusherMenu> crusher;
	private Machine<PressBlockEntity, PressMenu> press;
	private Machine<ParticleAcceleratorBlockEntity, ReactorMenu> particleAccelerator;
	private Machine<IsotopeSeparatorBlockEntity, ReactorMenu> isotopeSeparator;
	private Machine<DecayChamberBlockEntity, ReactorMenu> decayChamber;
	private Machine<WaterPumpBlockEntity, SingleTankMenu> waterPump;
	private Machine<CondenserBlockEntity, CondenserMenu> condenser;
	private Machine<FluidTankBlockEntity, SingleTankMenu> fluidTank;
	private Machine<NuclearReactorBlockEntity, ReactorMenu> nuclearReactor;
	private Block reactorCasing;
	private Block reactorPort;
	private BlockEntityType<ReactorPortBlockEntity> reactorPortType;
	private Block fuelRod;
	private Block controlRod;
	private Block acceleratorTube;
	private Block acceleratorMagnet;
	private Machine<GasTurbineBlockEntity, GasTurbineMenu> gasTurbine;
	private Machine<BatteryBlockEntity, BatteryMenu> battery;
	private Machine<HeatShuntBlockEntity, HeatShuntMenu> heatShunt;
	private Machine<GasVentBlockEntity, VoidMenu> gasVent;
	private Machine<ItemVoidBlockEntity, VoidMenu> itemVoid;

	private Conduit<TubeBlockEntity> tube;
	private Conduit<CableBlockEntity> cable;
	private Conduit<ItemPipeBlockEntity> itemPipe;
	private Conduit<HeatPipeBlockEntity> heatPipe;
	private Conduit<PressureTubeBlockEntity> pressureTube;

	private Block solarPanel;
	private BlockEntityType<SolarPanelBlockEntity> solarPanelType;
	private Block creativeBattery;
	private BlockEntityType<CreativeBatteryBlockEntity> creativeBatteryType;

	MachineRegistry() {
	}

	public List<Machine<?, ?>> all() {
		return machines;
	}

	public List<Conduit<?>> conduits() {
		return conduits;
	}

	List<Block> cubeBlocks() {
		return cubeBlocks;
	}

	List<Block> customModelBlocks() {
		return customModelBlocks;
	}

	public Machine<ReactorBlockEntity, ReactorMenu> reactor() {
		return reactor;
	}

	public Machine<PressureReactorBlockEntity, ReactorMenu> pressureReactor() {
		return pressureReactor;
	}

	public Machine<ElectrolyzerBlockEntity, ReactorMenu> electrolyzer() {
		return electrolyzer;
	}

	public Machine<OreSeparatorBlockEntity, ReactorMenu> oreSeparator() {
		return oreSeparator;
	}

	public Machine<DistillationColumnBlockEntity, ReactorMenu> distillationColumn() {
		return distillationColumn;
	}

	public Machine<HeaterBlockEntity, HeaterMenu> heater() {
		return heater;
	}

	public Machine<CryocoolerBlockEntity, CryocoolerMenu> cryocooler() {
		return cryocooler;
	}

	public Machine<PressureGeneratorBlockEntity, PressureGeneratorMenu> pressureGenerator() {
		return pressureGenerator;
	}

	public Machine<AirSeparatorBlockEntity, AirSeparatorMenu> airSeparator() {
		return airSeparator;
	}

	public Machine<CrusherBlockEntity, CrusherMenu> crusher() {
		return crusher;
	}

	public Machine<ParticleAcceleratorBlockEntity, ReactorMenu> particleAccelerator() {
		return particleAccelerator;
	}

	public Machine<IsotopeSeparatorBlockEntity, ReactorMenu> isotopeSeparator() {
		return isotopeSeparator;
	}

	public Machine<DecayChamberBlockEntity, ReactorMenu> decayChamber() {
		return decayChamber;
	}

	public Machine<NuclearReactorBlockEntity, ReactorMenu> nuclearReactor() {
		return nuclearReactor;
	}

	public Block reactorPort() {
		return reactorPort;
	}

	public BlockEntityType<ReactorPortBlockEntity> reactorPortType() {
		return reactorPortType;
	}

	public Block reactorCasing() {
		return reactorCasing;
	}

	public Block fuelRod() {
		return fuelRod;
	}

	public Block controlRod() {
		return controlRod;
	}

	public Machine<WaterPumpBlockEntity, SingleTankMenu> waterPump() {
		return waterPump;
	}

	public Machine<CondenserBlockEntity, CondenserMenu> condenser() {
		return condenser;
	}

	public Machine<FluidTankBlockEntity, SingleTankMenu> fluidTank() {
		return fluidTank;
	}

	public Block acceleratorTube() {
		return acceleratorTube;
	}

	public Block acceleratorMagnet() {
		return acceleratorMagnet;
	}

	public Machine<PressBlockEntity, PressMenu> press() {
		return press;
	}

	public Machine<GasTurbineBlockEntity, GasTurbineMenu> gasTurbine() {
		return gasTurbine;
	}

	public Machine<BatteryBlockEntity, BatteryMenu> battery() {
		return battery;
	}

	public Machine<HeatShuntBlockEntity, HeatShuntMenu> heatShunt() {
		return heatShunt;
	}

	public Machine<GasVentBlockEntity, VoidMenu> gasVent() {
		return gasVent;
	}

	public Machine<ItemVoidBlockEntity, VoidMenu> itemVoid() {
		return itemVoid;
	}

	public Conduit<TubeBlockEntity> tube() {
		return tube;
	}

	public Conduit<CableBlockEntity> cable() {
		return cable;
	}

	public Conduit<ItemPipeBlockEntity> itemPipe() {
		return itemPipe;
	}

	public Conduit<HeatPipeBlockEntity> heatPipe() {
		return heatPipe;
	}

	public Conduit<PressureTubeBlockEntity> pressureTube() {
		return pressureTube;
	}

	public Block solarPanel() {
		return solarPanel;
	}

	public BlockEntityType<SolarPanelBlockEntity> solarPanelType() {
		return solarPanelType;
	}

	public Block creativeBattery() {
		return creativeBattery;
	}

	public BlockEntityType<CreativeBatteryBlockEntity> creativeBatteryType() {
		return creativeBatteryType;
	}

	@SuppressWarnings("unchecked")
	public MenuType<ReactorMenu> reactorMenuFor(BlockEntityType<?> type) {
		for (Machine<?, ?> machine : machines) {
			if (machine.type() == type) {
				return (MenuType<ReactorMenu>) machine.menu();
			}
		}
		throw new IllegalStateException("No machine registered for " + type);
	}

	void register() {
		registerMachines();
		registerConduits();
		registerPowerBlocks();
		registerCapabilities();
	}

	private void registerMachines() {
		reactor = reactorMachine("chemical_reactor", "Chemical Reactor", 3.5F, ReactorBlockEntity::new);
		pressureReactor = reactorMachine("pressure_reactor", "Pressure Reactor", 4.5F, PressureReactorBlockEntity::new);
		pressureGenerator = machine("pressure_generator", "Pressure Generator", 4.5F, PressureGeneratorBlockEntity::new, PressureGeneratorMenu::new);
		electrolyzer = reactorMachine("electrolyzer", "Electrolyzer", 4.0F, ElectrolyzerBlockEntity::new);
		oreSeparator = reactorMachine("ore_separator", "Ore Separator", 4.0F, OreSeparatorBlockEntity::new);
		distillationColumn = reactorMachine("distillation_column", "Distillation Column", 4.0F, DistillationColumnBlockEntity::new);
		heater = machine("precision_heater", "Precision Heater", 4.0F, HeaterBlockEntity::new, HeaterMenu::new);
		cryocooler = machine("cryocooler", "Cryocooler", 4.0F, CryocoolerBlockEntity::new, CryocoolerMenu::new);
		airSeparator = machine("air_separator", "Cryogenic Air Separator", 4.0F, AirSeparatorBlockEntity::new, AirSeparatorMenu::new);
		crusher = machine("crusher", "Ore Crusher", 4.0F, CrusherBlockEntity::new, CrusherMenu::new);
		press = machine("press", "Plate Press", 4.0F, PressBlockEntity::new, PressMenu::new);
		gasTurbine = machine("gas_turbine", "Gas Turbine Generator", 4.0F, GasTurbineBlockEntity::new, GasTurbineMenu::new);
		particleAccelerator = reactorMachine("particle_accelerator", "Particle Accelerator", 5.0F, ParticleAcceleratorBlockEntity::new);
		isotopeSeparator = reactorMachine("isotope_separator", "Isotope Separator", 4.5F, IsotopeSeparatorBlockEntity::new);
		decayChamber = reactorMachine("decay_chamber", "Decay Chamber", 4.5F, DecayChamberBlockEntity::new);
		nuclearReactor = reactorMachine("nuclear_reactor", "Nuclear Reactor Controller", 6.0F, NuclearReactorBlockEntity::new);
		reactorCasing = metalBlock("reactor_casing", Block::new);
		reactorPort = metalBlock("reactor_port", properties -> new TickingEntityBlock(properties, () -> reactorPortType, ReactorPortBlockEntity::new));
		reactorPortType = blockEntityType("reactor_port", ReactorPortBlockEntity::new, reactorPort);
		fuelRod = metalBlock("fuel_rod", Block::new);
		controlRod = metalBlock("control_rod", Block::new);
		waterPump = singleTankMachine("water_pump", "Water Pump", 3.5F, WaterPumpBlockEntity::new);
		condenser = machine("condenser", "Condenser", 3.5F, CondenserBlockEntity::new, CondenserMenu::new);
		fluidTank = singleTankMachine("fluid_tank", "Fluid Tank", 3.0F, FluidTankBlockEntity::new);
		acceleratorTube = metalBlock("accelerator_tube", Block::new);
		acceleratorMagnet = metalBlock("accelerator_magnet", Block::new);
		battery = machine("battery", "Lead-Acid Battery", 3.0F, BatteryBlockEntity::new, BatteryMenu::new);
	}

	private void registerConduits() {
		tube = conduit("tube", "Fluid Tube", TubeBlockEntity::new);
		cable = conduit("cable", "Cable", CableBlockEntity::new);
		itemPipe = conduit("item_pipe", "Item Pipe", ItemPipeBlockEntity::new);
		heatPipe = conduit("heat_pipe", "Heat Pipe", HeatPipeBlockEntity::new);
		pressureTube = conduit("pressure_tube", "Pressure Tube", PressureTubeBlockEntity::new);
	}

	private void registerPowerBlocks() {
		solarPanel = metalBlock("solar_panel", properties -> new TickingEntityBlock(properties, () -> solarPanelType, SolarPanelBlockEntity::new));
		solarPanelType = blockEntityType("solar_panel", SolarPanelBlockEntity::new, solarPanel);

		heatShunt = machine("heat_shunt", "Heat Shunt", 2.5F, HeatShuntBlockEntity::new, HeatShuntMenu::new);
		gasVent = machine("gas_vent", "Gas Vent", 2.5F, GasVentBlockEntity::new,
			(id, inventory) -> new VoidMenu(gasVent.menu(), id, inventory, GasVentBlockEntity.FILTER_ACCEPTS));
		itemVoid = machine("item_void", "Item Void", 2.5F, ItemVoidBlockEntity::new,
			(id, inventory) -> new VoidMenu(itemVoid.menu(), id, inventory, ItemVoidBlockEntity.FILTER_ACCEPTS));

		creativeBattery = metalBlock("creative_battery", properties -> new TickingEntityBlock(properties, () -> creativeBatteryType, CreativeBatteryBlockEntity::new));
		creativeBatteryType = blockEntityType("creative_battery", CreativeBatteryBlockEntity::new, creativeBattery);
	}

	private void registerCapabilities() {
		machines.forEach(this::registerStorages);
		BlockLookup.ENERGY.register(solarPanelType, (entity, side) -> entity.storage());
		BlockLookup.ENERGY.register(creativeBatteryType, (entity, side) -> CreativeBatteryBlockEntity.SOURCE);
		BlockLookup.ENERGY.register(cable.type(), CableBlockEntity::storageFor);
		BlockLookup.FLUID.register(tube.type(), TubeBlockEntity::storageFor);
		BlockLookup.ITEM.register(itemPipe.type(), ItemPipeBlockEntity::storageFor);

		registerThermal(reactor, ReactorBlockEntity::thermal);
		registerThermal(pressureReactor, ReactorBlockEntity::thermal);
		registerThermal(electrolyzer, ReactorBlockEntity::thermal);
		registerThermal(oreSeparator, ReactorBlockEntity::thermal);
		registerThermal(distillationColumn, ReactorBlockEntity::thermal);
		registerThermal(heater, HeaterBlockEntity::thermal);
		registerThermal(cryocooler, CryocoolerBlockEntity::thermal);
		registerThermal(heatShunt, HeatShuntBlockEntity::thermal);
		registerThermal(nuclearReactor, ReactorBlockEntity::thermal);
		BlockLookup.FLUID.register(reactorPortType, (port, side) -> port.fluidStorage());
		BlockLookup.ITEM.register(reactorPortType, (port, side) -> port.itemStorage());
		BlockLookup.ENERGY.register(reactorPortType, (port, side) -> port.energyStorage());
		BlockLookup.THERMAL.register(reactorPortType, (port, side) -> port.thermal());

		BlockLookup.PRESSURE.register(pressureGenerator.type(), (entity, side) -> entity);
		BlockLookup.PRESSURE.register(pressureTube.type(), PressureTubeBlockEntity::sourceFor);
	}

	private <E extends MachineBlockEntity> void registerStorages(Machine<E, ?> machine) {
		BlockLookup.ENERGY.register(machine.type(), (entity, side) -> entity.energyStorage());
		BlockLookup.FLUID.register(machine.type(), (entity, side) -> entity instanceof SidedStorageBlockEntity sided ? sided.getFluidStorage(side) : null);
		BlockLookup.ITEM.register(machine.type(), (entity, side) -> entity instanceof SidedStorageBlockEntity sided ? sided.getItemStorage(side) : null);
	}

	private <E extends MachineBlockEntity> void registerThermal(Machine<E, ?> machine, Function<E, ThermalStorage> thermal) {
		BlockLookup.THERMAL.register(machine.type(), (entity, side) -> thermal.apply(entity));
	}

	private <E extends ReactorBlockEntity> Machine<E, ReactorMenu> reactorMachine(
		String id, String displayName, float strength, BlockEntityType.BlockEntitySupplier<E> blockEntityFactory
	) {
		Holder<Machine<E, ReactorMenu>> holder = new Holder<>();
		holder.value = machine(id, displayName, strength, blockEntityFactory,
			(containerId, inventory) -> new ReactorMenu(holder.value.menu(), containerId, inventory));
		return holder.value;
	}

	private <E extends SingleTankBlockEntity> Machine<E, SingleTankMenu> singleTankMachine(
		String id, String displayName, float strength, BlockEntityType.BlockEntitySupplier<E> blockEntityFactory
	) {
		Holder<Machine<E, SingleTankMenu>> holder = new Holder<>();
		holder.value = machine(id, displayName, strength, blockEntityFactory,
			(containerId, inventory) -> new SingleTankMenu(holder.value.menu(), containerId, inventory));
		return holder.value;
	}

	private static final class Holder<T> {
		private T value;
	}

	private <E extends MachineBlockEntity, M extends MachineMenu> Machine<E, M> machine(
		String id, String displayName, float strength, BlockEntityType.BlockEntitySupplier<E> blockEntityFactory, MenuType.MenuSupplier<M> menuFactory
	) {
		Machine<E, M> machine = new Machine<>(displayName);
		Block block = Registrar.block(id, properties -> new MachineBlock(properties, machine::type, blockEntityFactory), BlockBehaviour.Properties.of()
			.strength(strength)
			.requiresCorrectToolForDrops()
			.sound(BlockSoundSets.METAL));
		machine.bind(
			block,
			blockEntityType(id, blockEntityFactory, block),
			Registry.register(BuiltInRegistries.MENU, Chemistry.id(id), new MenuType<>(menuFactory, FeatureFlags.VANILLA_SET))
		);
		machines.add(machine);
		cubeBlocks.add(block);
		return machine;
	}

	private <E extends ConduitBlockEntity> Conduit<E> conduit(String id, String displayName, BlockEntityType.BlockEntitySupplier<E> factory) {
		Conduit<E> conduit = new Conduit<>(id, displayName);
		Block block = Registrar.block(id, properties -> new ConduitBlock(properties, conduit::type, factory), BlockBehaviour.Properties.of()
			.strength(2.0F)
			.requiresCorrectToolForDrops()
			.sound(BlockSoundSets.METAL)
			.noOcclusion());
		conduit.bind(block, blockEntityType(id, factory, block));
		conduits.add(conduit);
		customModelBlocks.add(block);
		return conduit;
	}

	private Block metalBlock(String id, Function<BlockBehaviour.Properties, Block> factory) {
		Block block = Registrar.block(id, factory, BlockBehaviour.Properties.of()
			.strength(2.5F)
			.requiresCorrectToolForDrops()
			.sound(BlockSoundSets.METAL));
		cubeBlocks.add(block);
		return block;
	}

	private static <E extends BlockEntity> BlockEntityType<E> blockEntityType(
		String id, BlockEntityType.BlockEntitySupplier<E> factory, Block block
	) {
		return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Chemistry.id(id), new BlockEntityType<>(factory, Set.of(block)));
	}
}
