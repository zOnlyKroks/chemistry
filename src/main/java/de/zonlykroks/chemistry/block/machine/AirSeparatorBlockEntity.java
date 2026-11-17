package de.zonlykroks.chemistry.block.machine;

import de.zonlykroks.chemistry.block.MachineBlockEntity;
import de.zonlykroks.chemistry.menu.machine.AirSeparatorMenu;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;

import java.util.List;
import java.util.Map;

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
import net.fabricmc.fabric.api.transfer.v1.storage.base.CombinedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SidedStorageBlockEntity;

public class AirSeparatorBlockEntity extends MachineBlockEntity implements SidedStorageBlockEntity {
	public static final List<String> GASES = List.of("nitrogen", "oxygen", "argon");
	public static final int DATA_COUNT = 1 + GASES.size() * 2;

	private static final long TANK_CAPACITY = 16 * FluidConstants.BUCKET;
	private static final int TICKS_PER_CYCLE = 20;
	private static final long POWER_PER_TICK = 30;
	private static final Map<String, Integer> AIR_PERMYRIAD = Map.of("nitrogen", 7808, "oxygen", 2095, "argon", 93);
	private static final long HALF_PERMYRIAD_SCALE = 20000;

	private final List<OutputTank> tanks = GASES.stream().map(gas -> new OutputTank(this::setChanged)).toList();
	private final CombinedStorage<FluidVariant, OutputTank> fluidStorage = new CombinedStorage<>(tanks);
	private final ContainerData data = syncData(DATA_COUNT, this::dataValue);
	private int workTicks;

	public AirSeparatorBlockEntity(BlockPos pos, BlockState state) {
		super(ChemistryRegistry.get().airSeparator().type(), pos, state);
		energy(20_000, 1_000, 0);
	}

	private int dataValue(int id) {
		OutputTank tank = tanks.get((id - 1) / 2);
		if ((id - 1) % 2 == 0) {
			return BuiltInRegistries.FLUID.getId(tank.getResource().getFluid());
		}
		return (int) (tank.getAmount() * 1000 / FluidConstants.BUCKET);
	}

	@Override
	public void serverTick(Level level, BlockPos pos, BlockState state) {
		boolean demand = tanks.stream().anyMatch(tank -> tank.getAmount() < TANK_CAPACITY);
		if (!demand || !drawEnergy(POWER_PER_TICK)) {
			return;
		}
		if (++workTicks < TICKS_PER_CYCLE) {
			return;
		}
		workTicks = 0;
		for (int i = 0; i < GASES.size(); i++) {
			FluidVariant gas = FluidVariant.of(ChemistryRegistry.get().fluids().get(GASES.get(i)).still());
			tanks.get(i).produce(gas, FluidConstants.BUCKET * AIR_PERMYRIAD.get(GASES.get(i)) / HALF_PERMYRIAD_SCALE);
		}
	}

	@Override
	public boolean interact(ItemStack stack, Player player, InteractionHand hand) {
		return FluidStorageUtil.interactWithFluidStorage(fluidStorage, player, hand);
	}

	@Override
	public @Nullable Storage<FluidVariant> getFluidStorage(@Nullable Direction side) {
		return fluidStorage;
	}

	@Override
	public AbstractContainerMenu createMenu(int containerId, @NonNull Inventory inventory, @NonNull Player player) {
		return new AirSeparatorMenu(containerId, inventory, data, tanks);
	}

	@Override
	protected void saveAdditional(@NonNull ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("work_ticks", workTicks);
		for (int i = 0; i < tanks.size(); i++) {
			tanks.get(i).writeValue(output.child("tank" + i));
		}
	}

	@Override
	protected void loadAdditional(@NonNull ValueInput input) {
		super.loadAdditional(input);
		workTicks = input.getIntOr("work_ticks", 0);
		for (int i = 0; i < tanks.size(); i++) {
			tanks.get(i).readValue(input.childOrEmpty("tank" + i));
		}
	}

	private static final class OutputTank extends SingleFluidStorage {
		private final Runnable onChange;

		private OutputTank(Runnable onChange) {
			this.onChange = onChange;
		}

		private void produce(FluidVariant variant, long amount) {
			if (this.variant.isBlank()) {
				this.variant = variant;
			}
			if (this.variant.equals(variant)) {
				this.amount = Math.min(TANK_CAPACITY, this.amount + amount);
				onChange.run();
			}
		}

		@Override
		protected long getCapacity(FluidVariant variant) {
			return TANK_CAPACITY;
		}

		@Override
		protected boolean canInsert(FluidVariant variant) {
			return false;
		}

		@Override
		protected void onFinalCommit() {
			onChange.run();
		}
	}
}
