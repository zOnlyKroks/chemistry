package de.zonlykroks.isotopia.block.machine.reactor;

import de.zonlykroks.isotopia.chem.reaction.Reaction;
import de.zonlykroks.isotopia.chem.reaction.ReactionType;
import de.zonlykroks.isotopia.config.IsotopiaConfig;
import de.zonlykroks.isotopia.registry.IsotopiaRegistry;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class DistillationColumnBlockEntity extends ReactorBlockEntity {
	private static final int RUNS_PER_CYCLE = 2;

	public DistillationColumnBlockEntity(BlockPos pos, BlockState state) {
		super(IsotopiaRegistry.get().machines().distillationColumn().type(), pos, state);
		energy(60_000, 3_000, 0);
	}

	@Override
	protected ReactionType reactionType() {
		return ReactionType.DISTILLATION;
	}

	@Override
	protected int runsPerCycle() {
		return RUNS_PER_CYCLE;
	}

	@Override
	protected long energyCost(Reaction reaction) {
		return IsotopiaConfig.get().machines.distillationEnergy;
	}
}
