package de.zonlykroks.chemistry.fluid;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.FlowingFluid;

public final class FluidSet {
	private FlowingFluid still;
	private FlowingFluid flowing;
	private Block block;
	private Item container;

	public FlowingFluid still() {
		return still;
	}

	public FlowingFluid flowing() {
		return flowing;
	}

	public Block block() {
		return block;
	}

	public Item container() {
		return container;
	}

	public void bindFluids(FlowingFluid still, FlowingFluid flowing) {
		this.still = still;
		this.flowing = flowing;
	}

	public void bindBlock(Block block) {
		this.block = block;
	}

	public void bindContainer(Item container) {
		this.container = container;
	}
}
