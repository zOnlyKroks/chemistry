package de.zonlykroks.isotopia.block.machine.reactor;

import de.zonlykroks.isotopia.chem.reaction.Reaction;
import de.zonlykroks.isotopia.chem.reaction.ReactionType;
import de.zonlykroks.isotopia.config.IsotopiaConfig;
import de.zonlykroks.isotopia.registry.IsotopiaRegistry;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class DecayChamberBlockEntity extends ReactorBlockEntity {

	private static final int DECAYS_PER_CYCLE = 4;

	public DecayChamberBlockEntity(BlockPos pos, BlockState state) {
		super(IsotopiaRegistry.get().machines().decayChamber().type(), pos, state);
		energy(100_000, 5_000, 0);
	}

	@Override
	protected ReactionType reactionType() {
		return ReactionType.DECAY;
	}

	@Override
	protected int runsPerCycle() {
		return DECAYS_PER_CYCLE;
	}

	@Override
	protected long energyCost(Reaction reaction) {
		return IsotopiaConfig.get().machines.decayChamberEnergy;
	}
}
