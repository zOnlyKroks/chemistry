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
import de.zonlykroks.chemistry.block.machine.CrusherBlockEntity;
import de.zonlykroks.chemistry.block.machine.DistillationColumnBlockEntity;
import de.zonlykroks.chemistry.block.machine.ElectrolyzerBlockEntity;
import de.zonlykroks.chemistry.block.machine.HeaterBlockEntity;
import de.zonlykroks.chemistry.block.machine.OreSeparatorBlockEntity;
import de.zonlykroks.chemistry.block.machine.PressureGeneratorBlockEntity;
import de.zonlykroks.chemistry.block.machine.PressureReactorBlockEntity;
import de.zonlykroks.chemistry.block.machine.ReactorBlockEntity;
import de.zonlykroks.chemistry.block.power.BatteryBlockEntity;
import de.zonlykroks.chemistry.block.power.CreativeBatteryBlockEntity;
import de.zonlykroks.chemistry.block.power.GasTurbineBlockEntity;
import de.zonlykroks.chemistry.block.power.SolarPanelBlockEntity;
import de.zonlykroks.chemistry.block.thermal.HeatShuntBlockEntity;
import de.zonlykroks.chemistry.block.vent.GasVentBlockEntity;
import de.zonlykroks.chemistry.block.vent.ItemVoidBlockEntity;
import de.zonlykroks.chemistry.chem.ChemistryData;
import de.zonlykroks.chemistry.chem.Compound;
import de.zonlykroks.chemistry.chem.Element;
import de.zonlykroks.chemistry.chem.Substance;
import de.zonlykroks.chemistry.fluid.ChemFluid;
import de.zonlykroks.chemistry.fluid.FluidSet;
import de.zonlykroks.chemistry.heat.ThermalStorage;
import de.zonlykroks.chemistry.item.MortarItem;
import de.zonlykroks.chemistry.item.ToolKind;
import de.zonlykroks.chemistry.item.WrenchItem;
import de.zonlykroks.chemistry.menu.MachineMenu;
import de.zonlykroks.chemistry.menu.machine.AirSeparatorMenu;
import de.zonlykroks.chemistry.menu.machine.BatteryMenu;
import de.zonlykroks.chemistry.menu.machine.CrusherMenu;
import de.zonlykroks.chemistry.menu.machine.GasTurbineMenu;
import de.zonlykroks.chemistry.menu.machine.HeatShuntMenu;
import de.zonlykroks.chemistry.menu.machine.VoidMenu;
import de.zonlykroks.chemistry.menu.machine.HeaterMenu;
import de.zonlykroks.chemistry.menu.machine.PressureGeneratorMenu;
import de.zonlykroks.chemistry.menu.machine.ReactorMenu;
import de.zonlykroks.chemistry.pressure.PressureSource;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Stream;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.PushReaction;

import team.reborn.energy.api.EnergyStorage;
import team.reborn.energy.api.base.InfiniteEnergyStorage;

public final class ChemistryRegistry {
	private static final ChemistryRegistry INSTANCE = new ChemistryRegistry();

	private final Map<MaterialForm, Map<String, Item>> items = new EnumMap<>(MaterialForm.class);
	private final Map<String, Block> ores = new LinkedHashMap<>();
	private final Map<String, FluidSet> fluids = new LinkedHashMap<>();
	private final Map<Fluid, String> substanceByFluid = new HashMap<>();
	private final Map<Item, String> substanceByDust = new HashMap<>();
	private final Map<Item, String> substanceByCell = new HashMap<>();
	private final List<Block> simpleBlocks = new ArrayList<>();
	private final List<Machine<?, ?>> machines = new ArrayList<>();
	private final List<Block> customModelBlocks = new ArrayList<>();
	private final List<Conduit<?>> conduits = new ArrayList<>();
	private Machine<ReactorBlockEntity, ReactorMenu> reactor;
	private Machine<PressureReactorBlockEntity, ReactorMenu> pressureReactor;
	private Machine<HeaterBlockEntity, HeaterMenu> heater;
	private Machine<ElectrolyzerBlockEntity, ReactorMenu> electrolyzer;
	private Machine<OreSeparatorBlockEntity, ReactorMenu> oreSeparator;
	private Machine<DistillationColumnBlockEntity, ReactorMenu> distillationColumn;
	private Machine<PressureGeneratorBlockEntity, PressureGeneratorMenu> pressureGenerator;
	private Machine<AirSeparatorBlockEntity, AirSeparatorMenu> airSeparator;
	private Machine<CrusherBlockEntity, CrusherMenu> crusher;
	private Machine<GasTurbineBlockEntity, GasTurbineMenu> gasTurbine;
	private Machine<BatteryBlockEntity, BatteryMenu> battery;
	private Conduit<TubeBlockEntity> tube;
	private Conduit<CableBlockEntity> cable;
	private Conduit<ItemPipeBlockEntity> itemPipe;
	private Conduit<HeatPipeBlockEntity> heatPipe;
	private Conduit<PressureTubeBlockEntity> pressureTube;
	private Block solarPanel;
	private BlockEntityType<SolarPanelBlockEntity> solarPanelType;
	private Machine<HeatShuntBlockEntity, HeatShuntMenu> heatShunt;
	private Machine<GasVentBlockEntity, VoidMenu> gasVent;
	private Machine<ItemVoidBlockEntity, VoidMenu> itemVoid;
	private Block creativeBattery;
	private BlockEntityType<CreativeBatteryBlockEntity> creativeBatteryType;
	private final Map<String, Map<ToolKind, Item>> tools = new LinkedHashMap<>();
	private Item mortar;
	private Item wrench;

	private ChemistryRegistry() {
		for (MaterialForm form : MaterialForm.values()) {
			items.put(form, new LinkedHashMap<>());
		}
	}

	public static ChemistryRegistry get() {
		return INSTANCE;
	}

	public Map<String, Item> items(MaterialForm form) {
		return items.get(form);
	}

	public Map<String, Block> ores() {
		return ores;
	}

	public Map<String, FluidSet> fluids() {
		return fluids;
	}

	public List<Block> simpleBlocks() {
		return simpleBlocks;
	}

	public List<Machine<?, ?>> machines() {
		return machines;
	}

	public Machine<ReactorBlockEntity, ReactorMenu> reactor() {
		return reactor;
	}

	public Machine<PressureReactorBlockEntity, ReactorMenu> pressureReactor() {
		return pressureReactor;
	}

	public Machine<PressureGeneratorBlockEntity, PressureGeneratorMenu> pressureGenerator() {
		return pressureGenerator;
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

	public Machine<AirSeparatorBlockEntity, AirSeparatorMenu> airSeparator() {
		return airSeparator;
	}

	public Machine<CrusherBlockEntity, CrusherMenu> crusher() {
		return crusher;
	}

	public Machine<GasTurbineBlockEntity, GasTurbineMenu> gasTurbine() {
		return gasTurbine;
	}

	public Machine<BatteryBlockEntity, BatteryMenu> battery() {
		return battery;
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

	public List<Conduit<?>> conduits() {
		return conduits;
	}

	public Block solarPanel() {
		return solarPanel;
	}

	public BlockEntityType<SolarPanelBlockEntity> solarPanelType() {
		return solarPanelType;
	}

	public Machine<GasVentBlockEntity, VoidMenu> gasVent() {
		return gasVent;
	}

	public Machine<ItemVoidBlockEntity, VoidMenu> itemVoid() {
		return itemVoid;
	}

	public Machine<HeatShuntBlockEntity, HeatShuntMenu> heatShunt() {
		return heatShunt;
	}

	public Block creativeBattery() {
		return creativeBattery;
	}

	public BlockEntityType<CreativeBatteryBlockEntity> creativeBatteryType() {
		return creativeBatteryType;
	}

	public Map<String, Map<ToolKind, Item>> tools() {
		return tools;
	}

	public static TagKey<Item> repairTag(String alloyId) {
		return TagKey.create(Registries.ITEM, Chemistry.id("repairs_" + alloyId + "_tools"));
	}

	public Item mortar() {
		return mortar;
	}

	public Item wrench() {
		return wrench;
	}

	public List<Block> droppingBlocks() {
		return Stream.concat(simpleBlocks.stream(), customModelBlocks.stream()).toList();
	}

	public Optional<String> substanceOfCell(Item item) {
		return Optional.ofNullable(substanceByCell.get(item));
	}

	public Optional<String> substanceOf(Item item) {
		return Optional.ofNullable(substanceByDust.get(item));
	}

	public Optional<String> substanceOf(Fluid fluid) {
		return Optional.ofNullable(substanceByFluid.get(fluid));
	}

	public Optional<Item> itemFor(String id) {
		MaterialForm form = fluids.containsKey(id) ? MaterialForm.CELL : MaterialForm.DUST;
		return Optional.ofNullable(items.get(form).get(id));
	}

	public void registerAll() {
		ChemistryData data = ChemistryData.get();
		Stream.<Substance>concat(data.elements().stream().filter(Element::metal), data.compounds().stream().filter(Compound::alloy)).forEach(metal -> {
			registerItem(MaterialForm.INGOT, metal);
			registerItem(MaterialForm.PLATE, metal);
		});
		Stream.concat(data.elements().stream(), data.compounds().stream()).forEach(substance -> {
			substance.ore().ifPresent(_ -> registerOre(substance));
			registerSubstance(substance);
		});

		reactor = registerMachine("chemical_reactor", "Chemical Reactor", 3.5F, ReactorBlockEntity::new,
			(id, inventory) -> new ReactorMenu(reactor.menu(), id, inventory));
		pressureReactor = registerMachine("pressure_reactor", "Pressure Reactor", 4.5F, PressureReactorBlockEntity::new,
			(id, inventory) -> new ReactorMenu(pressureReactor.menu(), id, inventory));
		pressureGenerator = registerMachine("pressure_generator", "Pressure Generator", 4.5F, PressureGeneratorBlockEntity::new, PressureGeneratorMenu::new);
		electrolyzer = registerMachine("electrolyzer", "Electrolyzer", 4.0F, ElectrolyzerBlockEntity::new,
			(id, inventory) -> new ReactorMenu(electrolyzer.menu(), id, inventory));
		oreSeparator = registerMachine("ore_separator", "Ore Separator", 4.0F, OreSeparatorBlockEntity::new,
			(id, inventory) -> new ReactorMenu(oreSeparator.menu(), id, inventory));
		distillationColumn = registerMachine("distillation_column", "Distillation Column", 4.0F, DistillationColumnBlockEntity::new,
			(id, inventory) -> new ReactorMenu(distillationColumn.menu(), id, inventory));
		heater = registerMachine("precision_heater", "Precision Heater", 4.0F, HeaterBlockEntity::new, HeaterMenu::new);
		airSeparator = registerMachine("air_separator", "Cryogenic Air Separator", 4.0F, AirSeparatorBlockEntity::new, AirSeparatorMenu::new);
		crusher = registerMachine("crusher", "Ore Crusher", 4.0F, CrusherBlockEntity::new, CrusherMenu::new);
		gasTurbine = registerMachine("gas_turbine", "Gas Turbine Generator", 4.0F, GasTurbineBlockEntity::new, GasTurbineMenu::new);

		battery = registerMachine("battery", "Lead-Acid Battery", 3.0F, BatteryBlockEntity::new, BatteryMenu::new);

		tube = registerConduit("tube", "Fluid Tube", TubeBlockEntity::new);
		cable = registerConduit("cable", "Cable", CableBlockEntity::new);
		itemPipe = registerConduit("item_pipe", "Item Pipe", ItemPipeBlockEntity::new);
		heatPipe = registerConduit("heat_pipe", "Heat Pipe", HeatPipeBlockEntity::new);
		pressureTube = registerConduit("pressure_tube", "Pressure Tube", PressureTubeBlockEntity::new);

		solarPanel = registerBlock("solar_panel", properties -> new TickingEntityBlock(properties, () -> solarPanelType, SolarPanelBlockEntity::new),
			BlockBehaviour.Properties.of().strength(2.5F).requiresCorrectToolForDrops().sound(SoundType.METAL));
		solarPanelType = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Chemistry.id("solar_panel"), new BlockEntityType<>(SolarPanelBlockEntity::new, Set.of(solarPanel)));
		simpleBlocks.add(solarPanel);

		heatShunt = registerMachine("heat_shunt", "Heat Shunt", 2.5F, HeatShuntBlockEntity::new, HeatShuntMenu::new);
		gasVent = registerMachine("gas_vent", "Gas Vent", 2.5F, GasVentBlockEntity::new,
			(id, inventory) -> new VoidMenu(gasVent.menu(), id, inventory, GasVentBlockEntity.FILTER_ACCEPTS));
		itemVoid = registerMachine("item_void", "Item Void", 2.5F, ItemVoidBlockEntity::new,
			(id, inventory) -> new VoidMenu(itemVoid.menu(), id, inventory, ItemVoidBlockEntity.FILTER_ACCEPTS));

		creativeBattery = registerBlock("creative_battery", properties -> new TickingEntityBlock(properties, () -> creativeBatteryType, CreativeBatteryBlockEntity::new),
			BlockBehaviour.Properties.of().strength(2.5F).requiresCorrectToolForDrops().sound(SoundType.METAL));
		creativeBatteryType = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Chemistry.id("creative_battery"), new BlockEntityType<>(CreativeBatteryBlockEntity::new, Set.of(creativeBattery)));
		simpleBlocks.add(creativeBattery);

		mortar = registerItem("mortar", MortarItem::new, new Item.Properties().durability(64));
		wrench = registerItem("wrench", WrenchItem::new, new Item.Properties().stacksTo(1));

		registerTools();
		registerLookups();
		registerCreativeTab();
	}

	private void registerTools() {
		Map<String, ToolMaterial> materials = new LinkedHashMap<>();
		materials.put("bronze", alloyMaterial("bronze", 320, 6.5F, 2.0F, 12));
		materials.put("steel", alloyMaterial("steel", 750, 7.0F, 2.5F, 10));
		materials.put("stainless_steel", alloyMaterial("stainless_steel", 1100, 7.5F, 3.0F, 12));
		materials.forEach((alloy, material) -> {
			Map<ToolKind, Item> kinds = new EnumMap<>(ToolKind.class);
			for (ToolKind kind : ToolKind.values()) {
				kinds.put(kind, registerItem(alloy + "_" + kind.path(), Item::new, kind.apply(new Item.Properties(), material)));
			}
			tools.put(alloy, kinds);
		});
	}

	private static ToolMaterial alloyMaterial(String alloy, int durability, float speed, float attackBonus, int enchantability) {
		return new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, durability, speed, attackBonus, enchantability, repairTag(alloy));
	}

	private void registerLookups() {
		machines.forEach(this::registerEnergy);
		EnergyStorage.SIDED.registerForBlockEntity((entity, side) -> entity.storage(), solarPanelType);
		EnergyStorage.SIDED.registerForBlockEntity((entity, side) -> InfiniteEnergyStorage.INSTANCE, creativeBatteryType);
		ThermalStorage.SIDED.registerForBlockEntity((entity, side) -> entity.thermal(), reactor.type());
		ThermalStorage.SIDED.registerForBlockEntity((entity, side) -> entity.thermal(), pressureReactor.type());
		ThermalStorage.SIDED.registerForBlockEntity((entity, side) -> entity.thermal(), electrolyzer.type());
		ThermalStorage.SIDED.registerForBlockEntity((entity, side) -> entity.thermal(), oreSeparator.type());
		ThermalStorage.SIDED.registerForBlockEntity((entity, side) -> entity.thermal(), distillationColumn.type());
		ThermalStorage.SIDED.registerForBlockEntity((entity, side) -> entity.thermal(), heater.type());
		ThermalStorage.SIDED.registerForBlockEntity((entity, side) -> entity.thermal(), heatShunt.type());
		PressureSource.SIDED.registerForBlockEntity((entity, side) -> entity, pressureGenerator.type());
		PressureSource.SIDED.registerForBlockEntity(PressureTubeBlockEntity::sourceFor, pressureTube.type());
	}

	private <E extends MachineBlockEntity> void registerEnergy(Machine<E, ?> machine) {
		EnergyStorage.SIDED.registerForBlockEntity((entity, side) -> entity.energyStorage(), machine.type());
	}

	private <E extends ConduitBlockEntity> Conduit<E> registerConduit(String id, String displayName, BlockEntityType.BlockEntitySupplier<E> factory) {
		Conduit<E> conduit = new Conduit<>(id, displayName);
		Block block = registerBlock(id, properties -> new ConduitBlock(properties, conduit::type, factory), BlockBehaviour.Properties.of()
			.strength(2.0F)
			.requiresCorrectToolForDrops()
			.sound(SoundType.METAL)
			.noOcclusion());
		conduit.bind(block, Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Chemistry.id(id), new BlockEntityType<>(factory, Set.of(block))));
		conduits.add(conduit);
		customModelBlocks.add(block);
		return conduit;
	}

	private static <T> ResourceKey<T> key(ResourceKey<? extends Registry<T>> registry, String path) {
		return ResourceKey.create(registry, Chemistry.id(path));
	}

	private static <I extends Item> I registerItem(String path, Function<Item.Properties, I> factory, Item.Properties properties) {
		ResourceKey<Item> key = key(Registries.ITEM, path);
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
	}

	private static <B extends Block> B registerBlock(String path, Function<BlockBehaviour.Properties, B> factory, BlockBehaviour.Properties properties) {
		ResourceKey<Block> key = key(Registries.BLOCK, path);
		B block = Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
		BlockItem item = registerItem(path, itemProperties -> new BlockItem(block, itemProperties.useBlockDescriptionPrefix()), new Item.Properties());
		item.registerBlocks(Item.BY_BLOCK, item);
		return block;
	}

	private void registerSubstance(Substance substance) {
		boolean fluid = substance.state().isFluid();
		if (fluid) {
			registerFluid(substance);
		}
		boolean metal = substance instanceof Element element && element.metal();
		if (!fluid || metal) {
			registerItem(MaterialForm.DUST, substance);
		}
	}

	private void registerItem(MaterialForm form, Substance substance) {
		Item item = registerItem(form.prefix() + "_" + substance.id(), Item::new, new Item.Properties());
		items.get(form).put(substance.id(), item);
		if (form == MaterialForm.DUST) {
			substanceByDust.put(item, substance.id());
		}
	}

	private void registerOre(Substance substance) {
		Block block = registerBlock("ore_" + substance.id(), Block::new, BlockBehaviour.Properties.of()
			.strength(3.0F, 3.0F)
			.requiresCorrectToolForDrops()
			.sound(SoundType.STONE));
		ores.put(substance.id(), block);
		simpleBlocks.add(block);
		items.get(MaterialForm.ORE).put(substance.id(), block.asItem());
	}

	private <E extends MachineBlockEntity, M extends MachineMenu> Machine<E, M> registerMachine(
		String id, String displayName, float strength, BlockEntityType.BlockEntitySupplier<E> blockEntityFactory, MenuType.MenuSupplier<M> menuFactory
	) {
		Machine<E, M> machine = new Machine<>(displayName);
		Block block = registerBlock(id, properties -> new MachineBlock(properties, machine::type, blockEntityFactory), BlockBehaviour.Properties.of()
			.strength(strength)
			.requiresCorrectToolForDrops()
			.sound(SoundType.METAL));
		machine.bind(
			block,
			Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Chemistry.id(id), new BlockEntityType<>(blockEntityFactory, Set.of(block))),
			Registry.register(BuiltInRegistries.MENU, Chemistry.id(id), new MenuType<>(menuFactory, FeatureFlags.VANILLA_SET))
		);
		machines.add(machine);
		simpleBlocks.add(block);
		return machine;
	}

	private void registerFluid(Substance substance) {
		FluidSet set = new FluidSet();
		String id = substance.id();

		FlowingFluid still = Registry.register(BuiltInRegistries.FLUID, Chemistry.id(id), new ChemFluid.Source(set));
		FlowingFluid flowing = Registry.register(BuiltInRegistries.FLUID, Chemistry.id("flowing_" + id), new ChemFluid.Flowing(set));
		set.bindFluids(still, flowing);

		ResourceKey<Block> blockKey = key(Registries.BLOCK, id);
		Block block = Registry.register(BuiltInRegistries.BLOCK, blockKey, new LiquidBlock(still, BlockBehaviour.Properties.of()
			.replaceable()
			.noCollision()
			.strength(100.0F)
			.pushReaction(PushReaction.POPPED)
			.noLootTable()
			.liquid()
			.sound(SoundType.EMPTY)
			.setId(blockKey)));
		set.bindBlock(block);

		Item cell = registerItem(MaterialForm.CELL.prefix() + "_" + id, properties -> new BucketItem(still, properties),
			new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1));
		set.bindContainer(cell);

		items.get(MaterialForm.CELL).put(id, cell);
		substanceByCell.put(cell, id);
		fluids.put(id, set);
		substanceByFluid.put(still, id);
		substanceByFluid.put(flowing, id);
	}

	private void registerCreativeTab() {
		CreativeModeTab tab = CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
			.title(Component.translatable("itemGroup.chemistry.main"))
			.icon(() -> new ItemStack(items.get(MaterialForm.INGOT).get("iron")))
			.displayItems((parameters, output) -> {
				for (MaterialForm form : MaterialForm.values()) {
					items.get(form).values().forEach(output::accept);
				}
				machines.forEach(machine -> output.accept(machine.item()));
				tools.values().forEach(kinds -> kinds.values().forEach(output::accept));
				output.accept(mortar);
				output.accept(wrench);
				conduits.forEach(conduit -> output.accept(conduit.block()));
				output.accept(solarPanel);
				output.accept(creativeBattery);
			})
			.build();
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, key(Registries.CREATIVE_MODE_TAB, "main"), tab);
	}
}
