package de.zonlykroks.chemistry.block.power;

import de.zonlykroks.chemistry.block.MachineBlockEntity;
import de.zonlykroks.chemistry.config.ChemistryConfig;
import de.zonlykroks.chemistry.menu.machine.GasTurbineMenu;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;

import java.util.Optional;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorageUtil;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.SingleFluidStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SidedStorageBlockEntity;

import team.reborn.energy.api.base.SimpleEnergyStorage;

public class GasTurbineBlockEntity extends MachineBlockEntity implements SidedStorageBlockEntity {
	public static final int DATA_OUTPUT = 3;
	public static final int DATA_COUNT = 4;

	private static final long TANK_CAPACITY = 8 * FluidConstants.BUCKET;
	private static final long PUSH_RATE = 400;

	private final SingleFluidStorage tank = new FuelTank(this::setChanged);
	private final SimpleEnergyStorage energy = energy(20_000, 0, PUSH_RATE);
	private final ContainerData data = syncData(DATA_COUNT, this::dataValue);
	private int output;

	public GasTurbineBlockEntity(BlockPos pos, BlockState state) {
		super(ChemistryRegistry.get().machines().gasTurbine().type(), pos, state);
	}

	private int dataValue(int id) {
		return switch (id) {
			case 1 -> BuiltInRegistries.FLUID.getId(tank.getResource().getFluid());
			case 2 -> (int) (tank.getAmount() * 1000 / FluidConstants.BUCKET);
			default -> output;
		};
	}

	@Override
	public void serverTick(Level level, BlockPos pos, BlockState state) {
		output = 0;
		long energyPerUnit = fuelEnergyPerUnit();
		if (energyPerUnit > 0 && energy.capacity - energy.amount >= ChemistryConfig.get().power.gasTurbineOutputPerTick) {
			long droplets = Math.ceilDiv(ChemistryConfig.get().power.gasTurbineOutputPerTick * FluidConstants.BUCKET, energyPerUnit);
			if (tank.amount >= droplets) {
				tank.amount -= droplets;
				if (tank.amount == 0) {
					tank.variant = FluidVariant.blank();
				}
				energy.amount += ChemistryConfig.get().power.gasTurbineOutputPerTick;
				output = (int) ChemistryConfig.get().power.gasTurbineOutputPerTick;
				setChanged();
			}
		}
		EnergyPush.toNeighbours(level, pos, energy, PUSH_RATE);
	}

	private long fuelEnergyPerUnit() {
		return tank.getResource().isBlank() ? 0 : fuelOf(tank.getResource()).flatMap(Fuels::energyPerUnit).orElse(0);
	}

	private static Optional<String> fuelOf(FluidVariant variant) {
		return ChemistryRegistry.get().materials().substanceOf(variant.getFluid());
	}

	@Override
	public boolean interact(ItemStack stack, Player player, InteractionHand hand) {
		return FluidStorageUtil.interactWithFluidStorage(tank, player, hand);
	}

	@Override
	public @Nullable Storage<FluidVariant> getFluidStorage(@Nullable Direction side) {
		return tank;
	}

	@Override
	public AbstractContainerMenu createMenu(int containerId, @NonNull Inventory inventory, @NonNull Player player) {
		return new GasTurbineMenu(containerId, inventory, data, tank);
	}

	@Override
	protected void saveAdditional(@NonNull ValueOutput output) {
		super.saveAdditional(output);
		tank.writeValue(output.child("tank"));
	}

	@Override
	protected void loadAdditional(@NonNull ValueInput input) {
		super.loadAdditional(input);
		tank.readValue(input.childOrEmpty("tank"));
	}

	private static final class FuelTank extends SingleFluidStorage {
		private final Runnable onChange;

		private FuelTank(Runnable onChange) {
			this.onChange = onChange;
		}

		@Override
		protected long getCapacity(FluidVariant variant) {
			return TANK_CAPACITY;
		}

		@Override
		protected boolean canInsert(FluidVariant variant) {
			return fuelOf(variant).flatMap(Fuels::energyPerUnit).isPresent();
		}

		@Override
		protected void onFinalCommit() {
			onChange.run();
		}
	}
}
