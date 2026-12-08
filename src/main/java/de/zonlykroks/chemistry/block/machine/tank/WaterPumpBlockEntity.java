package de.zonlykroks.chemistry.block.machine.tank;

import de.zonlykroks.chemistry.config.ChemistryConfig;
import de.zonlykroks.chemistry.fluid.ProducerTank;
import de.zonlykroks.chemistry.menu.machine.SingleTankMenu;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;

import java.util.List;

import org.jspecify.annotations.NonNull;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.SingleFluidStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageUtil;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;

public class WaterPumpBlockEntity extends SingleTankBlockEntity {
	private static final long TANK_CAPACITY = 16 * FluidConstants.BUCKET;
	private static final int TICKS_PER_CYCLE = 20;

	private final ProducerTank tank = new ProducerTank(TANK_CAPACITY, this::setChanged);

	public WaterPumpBlockEntity(BlockPos pos, BlockState state) {
		super(ChemistryRegistry.get().machines().waterPump().type(), pos, state, DATA_FIRST_FREE);
		energy(20_000, 1_000, 0);
	}

	@Override
	protected SingleFluidStorage tank() {
		return tank;
	}

	@Override
	public void serverTick(Level level, BlockPos pos, BlockState state) {
		if (level.getGameTime() % TICKS_PER_CYCLE != 0) {
			return;
		}
		if (tank.getAmount() < TANK_CAPACITY && hasSource(level, pos)) {
			long buckets = Math.min(ChemistryConfig.get().machines.waterPumpBucketsPerSecond, (TANK_CAPACITY - tank.getAmount()) / FluidConstants.BUCKET);
			if (buckets > 0 && drawEnergy(ChemistryConfig.get().machines.waterPumpEnergyPerBucket * buckets)) {
				tank.produce(ChemistryRegistry.get().materials().variant("water"), buckets * FluidConstants.BUCKET);
			}
		}
		pushToNeighbours(level, pos);
	}

	private static boolean hasSource(Level level, BlockPos pos) {
		for (Direction direction : Direction.values()) {
			var fluid = level.getFluidState(pos.relative(direction));
			if (fluid.getType() == Fluids.WATER && fluid.isSource()) {
				return true;
			}
		}
		return false;
	}

	private void pushToNeighbours(Level level, BlockPos pos) {
		if (tank.getAmount() <= 0) {
			return;
		}
		for (Direction direction : Direction.values()) {
			Storage<FluidVariant> target = FluidStorage.SIDED.find(level, pos.relative(direction), direction.getOpposite());
			if (target == null) {
				continue;
			}
			try (Transaction transaction = Transaction.openOuter()) {
				if (StorageUtil.move(tank, target, variant -> true, tank.getAmount(), transaction) > 0) {
					transaction.commit();
				}
			}
		}
	}

	@Override
	public AbstractContainerMenu createMenu(int containerId, @NonNull Inventory inventory, @NonNull Player player) {
		return new SingleTankMenu(ChemistryRegistry.get().machines().waterPump().menu(), containerId, inventory, data(), List.of(tank));
	}
}
