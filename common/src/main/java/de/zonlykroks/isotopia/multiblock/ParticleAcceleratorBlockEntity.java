package de.zonlykroks.isotopia.multiblock;

import de.zonlykroks.isotopia.chem.IsotopiaData;
import de.zonlykroks.isotopia.chem.reaction.Reaction;
import de.zonlykroks.isotopia.chem.reaction.ReactionType;
import de.zonlykroks.isotopia.config.IsotopiaConfig;
import de.zonlykroks.isotopia.registry.IsotopiaRegistry;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class ParticleAcceleratorBlockEntity extends MultiblockControllerBlockEntity {
	public static final int MIN_RING_RADIUS = AcceleratorRing.MIN_RADIUS;
	public static final int MAX_RING_RADIUS = AcceleratorRing.MAX_RADIUS;
	public static final int PROTONS_PER_EXTRA_RADIUS = 20;

	private static final int RING_CHECK_INTERVAL = 20;

	private int ringRadius;

	public ParticleAcceleratorBlockEntity(BlockPos pos, BlockState state) {
		super(IsotopiaRegistry.get().machines().particleAccelerator().type(), pos, state);
		energy(500_000, 25_000, 0);
	}

	public static int requiredRadius(int protons) {
		return MIN_RING_RADIUS + protons / PROTONS_PER_EXTRA_RADIUS;
	}

	public static int maxProtons(int radius) {
		return (radius - MIN_RING_RADIUS + 1) * PROTONS_PER_EXTRA_RADIUS - 1;
	}

	public static long energyCost(int protons) {
		return IsotopiaConfig.get().machines.acceleratorEnergy + IsotopiaConfig.get().machines.acceleratorEnergyPerProton * protons;
	}

	@Override
	protected ReactionType reactionType() {
		return ReactionType.ACCELERATOR;
	}

	@Override
	protected int extraData() {
		return ringRadius;
	}

	@Override
	protected long energyCost(Reaction reaction) {
		return energyCost(IsotopiaData.get().protons(reaction.outputs()));
	}

	@Override
	protected boolean canRunHere(Reaction reaction) {
		return ringRadius >= requiredRadius(IsotopiaData.get().protons(reaction.outputs()));
	}

	@Override
	protected int scanIntervalTicks() {
		return RING_CHECK_INTERVAL;
	}

	@Override
	protected boolean scanStructure(Level level, BlockPos pos) {
		ringRadius = AcceleratorRing.scan(level, pos);
		return ringRadius != AcceleratorRing.NOT_ASSEMBLED;
	}
}
