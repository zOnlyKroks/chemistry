package de.zonlykroks.chemistry.block.machine;

import de.zonlykroks.chemistry.chem.Reaction;
import de.zonlykroks.chemistry.chem.ReactionType;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class IsotopeSeparatorBlockEntity extends ReactorBlockEntity {
	private static final long BASE_COST = 300;
	private static final long COST_PER_INPUT = 40;

	public IsotopeSeparatorBlockEntity(BlockPos pos, BlockState state) {
		super(ChemistryRegistry.get().machines().isotopeSeparator().type(), pos, state);
		energy(200_000, 10_000, 0);
	}

	public static long costFor(Reaction reaction) {
		return BASE_COST + COST_PER_INPUT * reaction.inputs().values().stream().mapToInt(Integer::intValue).sum();
	}

	@Override
	protected ReactionType reactionType() {
		return ReactionType.ISOTOPE_SEPARATION;
	}

	@Override
	protected long energyCost(Reaction reaction) {
		return costFor(reaction);
	}
}
