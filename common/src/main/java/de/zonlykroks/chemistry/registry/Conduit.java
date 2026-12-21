package de.zonlykroks.chemistry.registry;

import de.zonlykroks.chemistry.block.conduit.ConduitBlockEntity;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class Conduit<E extends ConduitBlockEntity> {
	private final String id;
	private final String displayName;
	private Block block;
	private BlockEntityType<E> type;

	Conduit(String id, String displayName) {
		this.id = id;
		this.displayName = displayName;
	}

	void bind(Block block, BlockEntityType<E> type) {
		this.block = block;
		this.type = type;
	}

	public String id() {
		return id;
	}

	public String displayName() {
		return displayName;
	}

	public Block block() {
		return block;
	}

	public BlockEntityType<E> type() {
		return type;
	}
}
