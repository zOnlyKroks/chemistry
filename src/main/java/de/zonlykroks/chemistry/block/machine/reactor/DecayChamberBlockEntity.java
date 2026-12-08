package de.zonlykroks.chemistry.block.machine.reactor;

import de.zonlykroks.chemistry.chem.reaction.Reaction;
import de.zonlykroks.chemistry.chem.reaction.ReactionType;
import de.zonlykroks.chemistry.config.ChemistryConfig;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class DecayChamberBlockEntity extends ReactorBlockEntity {

	private static final int DECAYS_PER_CYCLE = 4;

	public DecayChamberBlockEntity(BlockPos pos, BlockState state) {
		super(ChemistryRegistry.get().machines().decayChamber().type(), pos, state);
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
		return ChemistryConfig.get().machines.decayChamberEnergy;
	}
}
