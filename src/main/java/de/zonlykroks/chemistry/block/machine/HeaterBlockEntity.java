package de.zonlykroks.chemistry.block.machine;

import de.zonlykroks.chemistry.block.MachineBlockEntity;
import de.zonlykroks.chemistry.block.power.Fuels;
import de.zonlykroks.chemistry.block.thermal.HeatSource;
import de.zonlykroks.chemistry.heat.ThermalStorage;
import de.zonlykroks.chemistry.menu.SetpointMenu;
import de.zonlykroks.chemistry.menu.machine.HeaterMenu;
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

public class HeaterBlockEntity extends MachineBlockEntity {
	public static final int MIN_TARGET = 300;
	public static final int MAX_TARGET = 3000;

	private static final int DEFAULT_TARGET = 600;
	private static final double CAPACITY_KJ_PER_K = 10.0;
	private static final double MAX_HEAT_KJ_PER_TICK = 20.0;

	private final ContainerData data = syncData(SetpointMenu.DATA_COUNT, this::dataValue);
	private int target = DEFAULT_TARGET;
	private final ThermalStorage thermal = new ThermalStorage(CAPACITY_KJ_PER_K);
	private int lastKelvin = HeatSource.AMBIENT_KELVIN;

	public HeaterBlockEntity(BlockPos pos, BlockState state) {
		super(ChemistryRegistry.get().machines().heater().type(), pos, state);
		energy(20_000, 1_000, 0);
	}

	public ThermalStorage thermal() {
		return thermal;
	}

	public void adjustTarget(int delta) {
		target = Math.clamp((long) target + delta, MIN_TARGET, MAX_TARGET);
		setChanged();
	}

	private int dataValue(int id) {
		return id == SetpointMenu.DATA_TARGET ? target : thermal.roundedKelvin();
	}

	@Override
	public void serverTick(Level level, BlockPos pos, BlockState state) {
		HeatSource.exchange(level, pos, thermal);
		double shortfall = (target - thermal.kelvin()) * thermal.capacity();
		if (shortfall > 0) {
			long wanted = (long) Math.ceil(Math.min(MAX_HEAT_KJ_PER_TICK, shortfall) * Fuels.ENERGY_PER_KILOJOULE);
			thermal.addHeat(drawEnergyUpTo(wanted) / (double) Fuels.ENERGY_PER_KILOJOULE);
		}
		if (thermal.roundedKelvin() != lastKelvin) {
			lastKelvin = thermal.roundedKelvin();
			setChanged();
		}
	}

	@Override
	public AbstractContainerMenu createMenu(int containerId, @NonNull Inventory inventory, @NonNull Player player) {
		return new HeaterMenu(containerId, inventory, data, this::adjustTarget);
	}

	@Override
	protected void saveAdditional(@NonNull ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("target", target);
		thermal.save(output, "kelvin");
	}

	@Override
	protected void loadAdditional(@NonNull ValueInput input) {
		super.loadAdditional(input);
		target = input.getIntOr("target", DEFAULT_TARGET);
		thermal.load(input, "kelvin");
	}
}
