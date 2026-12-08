package de.zonlykroks.chemistry.block.machine;

import de.zonlykroks.chemistry.config.ChemistryConfig;
import de.zonlykroks.chemistry.block.MachineBlockEntity;
import de.zonlykroks.chemistry.menu.SetpointMenu;
import de.zonlykroks.chemistry.menu.machine.PressureGeneratorMenu;
import de.zonlykroks.chemistry.pressure.PressureSource;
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

public class PressureGeneratorBlockEntity extends MachineBlockEntity implements PressureSource {
	public static final int MIN_TARGET_BAR = 1;
	public static final int MAX_TARGET_BAR = 300;

	private static final int DEFAULT_TARGET_BAR = 150;
	private static final double AMBIENT_BAR = 1.0;
	private static final double COMPRESSION_BAR_PER_TICK = 2.0;
	private static final double VENTING_BAR_PER_TICK = 2.0;
	private static final double LEAK_FRACTION_PER_TICK = 0.002;

	private final ContainerData data = syncData(SetpointMenu.DATA_COUNT, this::dataValue);
	private int target = DEFAULT_TARGET_BAR;
	private double pressure = AMBIENT_BAR;

	public PressureGeneratorBlockEntity(BlockPos pos, BlockState state) {
		super(ChemistryRegistry.get().machines().pressureGenerator().type(), pos, state);
		energy(40_000, 2_000, 0);
	}

	private int dataValue(int id) {
		return id == SetpointMenu.DATA_TARGET ? target : pressureBar();
	}

	@Override
	public int pressureBar() {
		return (int) Math.round(pressure);
	}

	public void adjustTarget(int delta) {
		target = Math.clamp((long) target + delta, MIN_TARGET_BAR, MAX_TARGET_BAR);
		setChanged();
	}

	@Override
	public void serverTick(Level level, BlockPos pos, BlockState state) {
		double previous = pressure;
		pressure = Math.max(AMBIENT_BAR, pressure - LEAK_FRACTION_PER_TICK * (pressure - AMBIENT_BAR));
		if (pressure < target) {
			double wanted = Math.min(COMPRESSION_BAR_PER_TICK, target - pressure);
			pressure += drawEnergyUpTo((long) Math.ceil(wanted * ChemistryConfig.get().machines.pressureGeneratorEnergyPerBar)) / (double) ChemistryConfig.get().machines.pressureGeneratorEnergyPerBar;
		} else if (pressure > target) {
			pressure = Math.max(target, pressure - VENTING_BAR_PER_TICK);
		}
		if (Math.round(previous) != Math.round(pressure)) {
			setChanged();
		}
	}

	@Override
	public AbstractContainerMenu createMenu(int containerId, @NonNull Inventory inventory, @NonNull Player player) {
		return new PressureGeneratorMenu(containerId, inventory, data, this::adjustTarget);
	}

	@Override
	protected void saveAdditional(@NonNull ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("target", target);
		output.putDouble("pressure", pressure);
	}

	@Override
	protected void loadAdditional(@NonNull ValueInput input) {
		super.loadAdditional(input);
		target = input.getIntOr("target", DEFAULT_TARGET_BAR);
		pressure = input.getDoubleOr("pressure", AMBIENT_BAR);
	}
}
