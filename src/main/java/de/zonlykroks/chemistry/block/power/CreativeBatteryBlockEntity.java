package de.zonlykroks.chemistry.block.power;

import de.zonlykroks.chemistry.block.ServerTicking;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import team.reborn.energy.api.base.InfiniteEnergyStorage;

public class CreativeBatteryBlockEntity extends BlockEntity implements ServerTicking {
	private static final long PUSH_RATE = 1_000_000;

	public CreativeBatteryBlockEntity(BlockPos pos, BlockState state) {
		super(ChemistryRegistry.get().creativeBatteryType(), pos, state);
	}

	@Override
	public void serverTick(Level level, BlockPos pos, BlockState state) {
		EnergyPush.toNeighbours(level, pos, InfiniteEnergyStorage.INSTANCE, PUSH_RATE);
	}
}
