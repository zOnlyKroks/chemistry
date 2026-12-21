package de.zonlykroks.chemistry.fluid;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.FlowingFluid;

public final class FluidSet {
	private FlowingFluid fluid;
	private Block block;
	private Item container;

	public FlowingFluid fluid() {
		return fluid;
	}

	public Block block() {
		return block;
	}

	public Item container() {
		return container;
	}

	public void bindFluid(FlowingFluid fluid) {
		this.fluid = fluid;
	}

	public void bindBlock(Block block) {
		this.block = block;
	}

	public void bindContainer(Item container) {
		this.container = container;
	}
}
