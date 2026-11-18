package de.zonlykroks.chemistry.block.thermal;

import de.zonlykroks.chemistry.block.MachineBlockEntity;
import de.zonlykroks.chemistry.heat.ThermalStorage;
import de.zonlykroks.chemistry.menu.SetpointMenu;
import de.zonlykroks.chemistry.menu.machine.HeatShuntMenu;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;

import org.jspecify.annotations.NonNull;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class HeatShuntBlockEntity extends MachineBlockEntity {
	public static final int MIN_THRESHOLD = 300;
	public static final int MAX_THRESHOLD = 3000;

	private static final double CAPACITY_KJ_PER_K = 4.0;
	private static final double VENT_CONDUCTANCE = 1.5;
	private static final int DEFAULT_THRESHOLD = 600;

	private final ThermalStorage thermal = new ThermalStorage(CAPACITY_KJ_PER_K);
	private final ContainerData data = syncData(SetpointMenu.DATA_COUNT, this::dataValue);
	private int threshold = DEFAULT_THRESHOLD;

	public HeatShuntBlockEntity(BlockPos pos, BlockState state) {
		super(ChemistryRegistry.get().machines().heatShunt().type(), pos, state);
	}

	public ThermalStorage thermal() {
		return thermal;
	}

	public void adjustThreshold(int delta) {
		threshold = Math.clamp((long) threshold + delta, MIN_THRESHOLD, MAX_THRESHOLD);
		setChanged();
	}

	private int dataValue(int id) {
		return id == SetpointMenu.DATA_TARGET ? threshold : thermal.roundedKelvin();
	}

	@Override
	public void serverTick(Level level, BlockPos pos, BlockState state) {
		HeatSource.exchange(level, pos, thermal);
		thermal.ventAbove(threshold, VENT_CONDUCTANCE);
	}

	@Override
	public AbstractContainerMenu createMenu(int containerId, @NonNull Inventory inventory, @NonNull Player player) {
		return new HeatShuntMenu(containerId, inventory, data, this::adjustThreshold);
	}

	@Override
	protected void saveAdditional(@NonNull ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("threshold", threshold);
		thermal.save(output, "kelvin");
	}

	@Override
	protected void loadAdditional(@NonNull ValueInput input) {
		super.loadAdditional(input);
		threshold = input.getIntOr("threshold", DEFAULT_THRESHOLD);
		thermal.load(input, "kelvin");
	}
}
