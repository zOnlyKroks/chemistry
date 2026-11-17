package de.zonlykroks.chemistry.block.power;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;

import team.reborn.energy.api.EnergyStorage;
import team.reborn.energy.api.EnergyStorageUtil;

public final class EnergyPush {
	private EnergyPush() {
	}

	public static void toNeighbours(Level level, BlockPos pos, EnergyStorage source, long rate) {
		for (Direction direction : Direction.values()) {
			EnergyStorage target = EnergyStorage.SIDED.find(level, pos.relative(direction), direction.getOpposite());
			if (target == null || !target.supportsInsertion()) {
				continue;
			}
			try (Transaction transaction = Transaction.openOuter()) {
				if (EnergyStorageUtil.move(source, target, rate, transaction) > 0) {
					transaction.commit();
				}
			}
		}
	}
}
