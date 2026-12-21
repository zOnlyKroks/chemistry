package de.zonlykroks.chemistry.block.power;

import de.zonlykroks.chemistry.transfer.BlockLookup;
import de.zonlykroks.chemistry.transfer.EnergyStorage;
import de.zonlykroks.chemistry.transfer.Transaction;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

public final class EnergyPush {
	private EnergyPush() {
	}

	public static void toNeighbours(Level level, BlockPos pos, EnergyStorage source, long rate) {
		for (Direction direction : Direction.values()) {
			EnergyStorage target = BlockLookup.ENERGY.find(level, pos.relative(direction), direction.getOpposite());
			if (target == null || !target.supportsInsertion()) {
				continue;
			}
			try (Transaction transaction = Transaction.openOuter()) {
				if (EnergyStorage.move(source, target, rate, transaction) > 0) {
					transaction.commit();
				}
			}
		}
	}
}
