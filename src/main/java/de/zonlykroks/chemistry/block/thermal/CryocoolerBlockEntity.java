package de.zonlykroks.chemistry.block.thermal;

import de.zonlykroks.chemistry.block.MachineBlockEntity;
import de.zonlykroks.chemistry.block.power.Fuels;
import de.zonlykroks.chemistry.menu.SetpointMenu;
import de.zonlykroks.chemistry.menu.machine.CryocoolerMenu;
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

// Like the heater but pumps heat out. Work per kJ is (T_ambient - T) / T / efficiency, so colder costs more.
public class CryocoolerBlockEntity extends MachineBlockEntity {
	public static final int MIN_TARGET = 20;
	public static final int MAX_TARGET = HeatSource.AMBIENT_KELVIN;

	private static final int DEFAULT_TARGET = 250;
	private static final double CAPACITY_KJ_PER_K = 10.0;
	private static final double MAX_COOLING_KJ_PER_TICK = 20.0;
	private static final double CARNOT_FRACTION = 0.3;
	// fans, pumps, losses
	private static final double MIN_WORK_PER_KJ = 0.05;

	private final ContainerData data = syncData(SetpointMenu.DATA_COUNT, this::dataValue);
	private final ThermalStorage thermal = new ThermalStorage(CAPACITY_KJ_PER_K);
	private int target = DEFAULT_TARGET;
	private int lastKelvin = HeatSource.AMBIENT_KELVIN;

	public CryocoolerBlockEntity(BlockPos pos, BlockState state) {
		super(ChemistryRegistry.get().machines().cryocooler().type(), pos, state);
		energy(20_000, 1_000, 0);
	}

	public ThermalStorage thermal() {
		return thermal;
	}

	public void adjustTarget(int delta) {
		target = Math.clamp((long) target + delta, MIN_TARGET, MAX_TARGET);
		setChanged();
	}

	public static double workPerKilojoule(double kelvin) {
		if (kelvin >= HeatSource.AMBIENT_KELVIN) {
			return MIN_WORK_PER_KJ;
		}
		return Math.max(MIN_WORK_PER_KJ, (HeatSource.AMBIENT_KELVIN - kelvin) / Math.max(kelvin, 1.0) / CARNOT_FRACTION);
	}

	private int dataValue(int id) {
		return id == SetpointMenu.DATA_TARGET ? target : thermal.roundedKelvin();
	}

	@Override
	public void serverTick(Level level, BlockPos pos, BlockState state) {
		HeatSource.exchange(level, pos, thermal);
		double excess = (thermal.kelvin() - target) * thermal.capacity();
		if (excess > 0) {
			double work = workPerKilojoule(thermal.kelvin()) * Fuels.ENERGY_PER_KILOJOULE;
			long wanted = (long) Math.ceil(Math.min(MAX_COOLING_KJ_PER_TICK, excess) * work);
			thermal.addHeat(-drawEnergyUpTo(wanted) / work);
		}
		if (thermal.roundedKelvin() != lastKelvin) {
			lastKelvin = thermal.roundedKelvin();
			setChanged();
		}
	}

	@Override
	public AbstractContainerMenu createMenu(int containerId, @NonNull Inventory inventory, @NonNull Player player) {
		return new CryocoolerMenu(containerId, inventory, data, this::adjustTarget);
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
