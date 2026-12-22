package de.zonlykroks.isotopia.block.machine.reactor;

import de.zonlykroks.isotopia.chem.reaction.Reaction;
import de.zonlykroks.isotopia.chem.reaction.ReactionType;
import de.zonlykroks.isotopia.config.IsotopiaConfig;
import de.zonlykroks.isotopia.registry.IsotopiaRegistry;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class IsotopeSeparatorBlockEntity extends ReactorBlockEntity {

	public IsotopeSeparatorBlockEntity(BlockPos pos, BlockState state) {
		super(IsotopiaRegistry.get().machines().isotopeSeparator().type(), pos, state);
		energy(200_000, 10_000, 0);
	}

	public static long costFor(Reaction reaction) {
		return IsotopiaConfig.get().machines.isotopeSeparatorEnergy + IsotopiaConfig.get().machines.isotopeSeparatorEnergyPerInput * reaction.inputs().values().stream().mapToInt(Integer::intValue).sum();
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
