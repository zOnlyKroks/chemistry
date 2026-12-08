package de.zonlykroks.chemistry.block.machine.reactor;

import de.zonlykroks.chemistry.api.event.ReactionEvents;
import de.zonlykroks.chemistry.block.MachineBlockEntity;
import de.zonlykroks.chemistry.block.thermal.HeatSource;
import de.zonlykroks.chemistry.block.thermal.ThermalStorage;
import de.zonlykroks.chemistry.chem.ChemistryData;
import de.zonlykroks.chemistry.chem.reaction.Reaction;
import de.zonlykroks.chemistry.chem.reaction.ReactionEngine;
import de.zonlykroks.chemistry.chem.reaction.ReactionType;
import de.zonlykroks.chemistry.chem.reaction.Reactions;
import de.zonlykroks.chemistry.config.ChemistryConfig;
import de.zonlykroks.chemistry.menu.machine.ReactorMenu;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorageUtil;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.SingleFluidStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ContainerStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.CombinedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.FilteringStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SidedStorageBlockEntity;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;

public class ReactorBlockEntity extends MachineBlockEntity implements SidedStorageBlockEntity {
	public static final int ITEM_SLOTS = 6;
	public static final int TANKS = 4;
	public static final int DATA_TEMPERATURE = 1;
	public static final int DATA_STATUS = 2;
	public static final int DATA_PRESSURE = 3;
	public static final int DATA_ROLES = 4;
	public static final int DATA_TANKS = 5;
	public static final int ROLE_COUNT = ITEM_SLOTS + TANKS;
	public static final int DATA_EXTRA = DATA_TANKS + TANKS * 2;
	public static final int DATA_EXTRA_2 = DATA_EXTRA + 1;
	public static final int DATA_COUNT = DATA_EXTRA_2 + 1;
	public static final int STATUS_IDLE = 0;
	public static final int STATUS_REACTING = 1;
	public static final int AMBIENT_PRESSURE_BAR = 1;

	// Bit i set means role slot i is an output; items 0-5 then tanks 0-3. Defaults: second half of each group outputs.
	private static final int DEFAULT_OUTPUT_ROLES = 0b11_0011_1000;
	private static final long TANK_CAPACITY = 16 * FluidConstants.BUCKET;

	private final SimpleContainer items = container(ITEM_SLOTS);
	private final ContainerStorage itemStorage = ContainerStorage.of(items, null);
	private final List<SingleFluidStorage> tanks = IntStream.range(0, TANKS)
		.mapToObj(i -> SingleFluidStorage.withFixedCapacity(TANK_CAPACITY, this::setChanged))
		.toList();
	private final CombinedStorage<FluidVariant, SingleFluidStorage> fluidStorage = new CombinedStorage<>(tanks);
	private int outputRoles = DEFAULT_OUTPUT_ROLES;
	private final ContainerData data = syncData(DATA_COUNT, this::dataValue);
	private static final double VESSEL_KJ_PER_K = 10.0;

	private final ThermalStorage thermal = new ThermalStorage(VESSEL_KJ_PER_K);
	protected int status = STATUS_IDLE;
	protected int pressure = AMBIENT_PRESSURE_BAR;

	public ReactorBlockEntity(BlockPos pos, BlockState state) {
		this(ChemistryRegistry.get().machines().reactor().type(), pos, state);
	}

	protected ReactorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	protected SimpleContainer items() {
		return items;
	}

	protected SingleFluidStorage tank(int index) {
		return tanks.get(index);
	}

	public ThermalStorage thermal() {
		return thermal;
	}

	protected MenuType<ReactorMenu> menuType() {
		return ChemistryRegistry.get().machines().reactorMenuFor(getType());
	}

	protected void tickPressure(Level level, BlockPos pos) {
		pressure = AMBIENT_PRESSURE_BAR;
	}

	private int dataValue(int id) {
		switch (id) {
			case DATA_TEMPERATURE:
				return thermal.roundedKelvin();
			case DATA_STATUS:
				return status;
			case DATA_PRESSURE:
				return pressure;
			case DATA_ROLES:
				return outputRoles;
			case DATA_EXTRA:
				return extraData();
			case DATA_EXTRA_2:
				return extraData2();
			default:
				SingleFluidStorage tank = tanks.get((id - DATA_TANKS) / 2);
				if ((id - DATA_TANKS) % 2 == 0) {
					return BuiltInRegistries.FLUID.getId(tank.getResource().getFluid());
				}
				return (int) (tank.getAmount() * 1000 / FluidConstants.BUCKET);
		}
	}

	public void toggleRole(int index) {
		if (index >= 0 && index < ROLE_COUNT) {
			outputRoles ^= 1 << index;
			setChanged();
		}
	}

	private boolean isOutput(int index) {
		return (outputRoles >> index & 1) == 1;
	}

	private Storage<ItemVariant> itemsWithRole(boolean output) {
		List<SingleSlotStorage<ItemVariant>> slots = new ArrayList<>();
		for (int slot = 0; slot < ITEM_SLOTS; slot++) {
			if (isOutput(slot) == output) {
				slots.add(itemStorage.getSlot(slot));
			}
		}
		return new CombinedStorage<>(slots);
	}

	private Storage<FluidVariant> fluidsWithRole(boolean output) {
		List<SingleFluidStorage> selected = new ArrayList<>();
		for (int tank = 0; tank < TANKS; tank++) {
			if (isOutput(ITEM_SLOTS + tank) == output) {
				selected.add(tanks.get(tank));
			}
		}
		return new CombinedStorage<>(selected);
	}

	// Automation may only insert into inputs and extract from outputs.
	@Override
	public @Nullable Storage<FluidVariant> getFluidStorage(@Nullable Direction side) {
		return new CombinedStorage<FluidVariant, Storage<FluidVariant>>(List.of(
			FilteringStorage.insertOnlyOf(fluidsWithRole(false)), FilteringStorage.extractOnlyOf(fluidsWithRole(true))));
	}

	@Override
	public @Nullable Storage<ItemVariant> getItemStorage(@Nullable Direction side) {
		return new CombinedStorage<ItemVariant, Storage<ItemVariant>>(List.of(
			FilteringStorage.insertOnlyOf(itemsWithRole(false)), FilteringStorage.extractOnlyOf(itemsWithRole(true))));
	}

	@Override
	public boolean interact(ItemStack stack, Player player, InteractionHand hand) {
		return FluidStorageUtil.interactWithFluidStorage(getFluidStorage(null), player, hand);
	}

	protected ReactionType reactionType() {
		return ReactionType.THERMAL;
	}

	protected int extraData() {
		return 0;
	}

	protected int extraData2() {
		return 0;
	}

	protected boolean canRunHere(Reaction reaction) {
		return true;
	}

	protected int runsPerCycle() {
		return 1;
	}

	protected long energyCost(Reaction reaction) {
		return 0;
	}

	@Override
	public void serverTick(Level level, BlockPos pos, BlockState state) {
		tickPressure(level, pos);
		HeatSource.exchange(level, pos, thermal);
		if (level.getGameTime() % ChemistryConfig.get().machines.reactionIntervalTicks != 0) {
			return;
		}
		thermal.setCapacity(VESSEL_KJ_PER_K + contentsHeatCapacity());
		int previous = status;
		int runs = 0;
		while (runs < runsPerCycle() && runOnce()) {
			runs++;
		}
		status = runs > 0 ? STATUS_REACTING : STATUS_IDLE;
		if (runs > 0 || previous != status) {
			setChanged();
		}
	}

	private boolean runOnce() {
		ReactionEngine.Ports inputs = new ReactionEngine.Ports(itemsWithRole(false), fluidsWithRole(false));
		ReactionEngine.Ports outputs = new ReactionEngine.Ports(itemsWithRole(true), fluidsWithRole(true));
		for (Reaction reaction : Reactions.all()) {
			if (!ReactionEngine.canRun(reaction, reactionType(), thermal.roundedKelvin(), pressure)) {
				continue;
			}
			if (!canRunHere(reaction) || !ReactionEvents.ALLOW.invoker().allowReaction(level, worldPosition, reaction)) {
				continue;
			}
			long cost = energyCost(reaction);
			if (cost > 0 && !hasEnergy(cost)) {
				continue;
			}
			if (ReactionEngine.tryRun(reaction, inputs, outputs)) {
				drawEnergy(cost);
				if (reactionType() == ReactionType.THERMAL) {
					ChemistryData.get().reactionEnthalpy(reaction, thermal.kelvin()).ifPresent(enthalpy -> thermal.addHeat(-enthalpy));
				}
				ReactionEvents.AFTER.invoker().afterReaction(level, worldPosition, reaction);
				return true;
			}
		}
		return false;
	}

	private double contentsHeatCapacity() {
		ChemistryRegistry registry = ChemistryRegistry.get();
		ChemistryData data = ChemistryData.get();
		double capacity = 0;
		for (int slot = 0; slot < items.getContainerSize(); slot++) {
			ItemStack stack = items.getItem(slot);
			capacity += registry.materials().substanceOf(stack.getItem()).map(id -> stack.getCount() * data.require(id).heatCapacity()).orElse(0.0);
		}
		for (SingleFluidStorage tank : tanks) {
			capacity += registry.materials().substanceOf(tank.getResource().getFluid())
				.map(id -> tank.getAmount() / (double) FluidConstants.BUCKET * data.require(id).heatCapacity())
				.orElse(0.0);
		}
		return capacity;
	}

	@Override
	public AbstractContainerMenu createMenu(int containerId, @NonNull Inventory inventory, @NonNull Player player) {
		return new ReactorMenu(menuType(), containerId, inventory, items, data, tanks, this::toggleRole);
	}

	@Override
	protected void saveAdditional(@NonNull ValueOutput output) {
		super.saveAdditional(output);
		thermal.save(output, "kelvin");
		output.putInt("output_roles", outputRoles);
		for (int i = 0; i < TANKS; i++) {
			tanks.get(i).writeValue(output.child("tank" + i));
		}
	}

	@Override
	protected void loadAdditional(@NonNull ValueInput input) {
		super.loadAdditional(input);
		thermal.load(input, "kelvin");
		outputRoles = input.getIntOr("output_roles", DEFAULT_OUTPUT_ROLES);
		for (int i = 0; i < TANKS; i++) {
			tanks.get(i).readValue(input.childOrEmpty("tank" + i));
		}
	}
}
