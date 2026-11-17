package de.zonlykroks.chemistry.block.machine;

import de.zonlykroks.chemistry.chem.Reaction;
import de.zonlykroks.chemistry.chem.ReactionType;
import de.zonlykroks.chemistry.menu.machine.ReactorMenu;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;

import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.state.BlockState;

public class DistillationColumnBlockEntity extends ReactorBlockEntity {
	private static final long ENERGY_PER_RUN = 200;
	private static final int RUNS_PER_CYCLE = 2;

	public DistillationColumnBlockEntity(BlockPos pos, BlockState state) {
		super(ChemistryRegistry.get().distillationColumn().type(), pos, state);
		energy(60_000, 3_000, 0);
	}

	@Override
	protected MenuType<ReactorMenu> menuType() {
		return ChemistryRegistry.get().distillationColumn().menu();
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
		return ENERGY_PER_RUN;
	}
}
