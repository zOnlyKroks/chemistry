package de.zonlykroks.isotopia.block.power;

import de.zonlykroks.isotopia.config.IsotopiaConfig;
import de.zonlykroks.isotopia.registry.IsotopiaRegistry;
import de.zonlykroks.kroklib.block.ServerTicking;
import de.zonlykroks.kroklib.transfer.EnergyPush;
import de.zonlykroks.kroklib.transfer.EnergyStorage;
import de.zonlykroks.kroklib.transfer.SimpleEnergyStorage;

import org.jspecify.annotations.NonNull;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class SolarPanelBlockEntity extends BlockEntity implements ServerTicking {
	private static final long PUSH_RATE = 200;
	private static final int FULL_SKY_LIGHT = 15;

	private final SimpleEnergyStorage storage = new SimpleEnergyStorage(4_000, 0, PUSH_RATE) {
		@Override
		protected void onFinalCommit() {
			setChanged();
		}
	};

	public SolarPanelBlockEntity(BlockPos pos, BlockState state) {
		super(IsotopiaRegistry.get().machines().solarPanelType(), pos, state);
	}

	public EnergyStorage storage() {
		return storage;
	}

	@Override
	public void serverTick(Level level, BlockPos pos, BlockState state) {
		boolean sunlit = level.isBrightOutside() && !level.isRaining() && level.getBrightness(LightLayer.SKY, pos.above()) >= FULL_SKY_LIGHT;
		if (sunlit && storage.amount < storage.capacity) {
			storage.amount = Math.min(storage.capacity, storage.amount + IsotopiaConfig.get().power.solarOutputPerTick);
			setChanged();
		}
		EnergyPush.toNeighbours(level, pos, storage, PUSH_RATE);
	}

	@Override
	protected void saveAdditional(@NonNull ValueOutput output) {
		super.saveAdditional(output);
		output.putLong("energy", storage.amount);
	}

	@Override
	protected void loadAdditional(@NonNull ValueInput input) {
		super.loadAdditional(input);
		storage.amount = Math.min(storage.capacity, input.getLongOr("energy", 0L));
	}
}
