package de.zonlykroks.chemistry.registry;

import de.zonlykroks.chemistry.block.MachineBlockEntity;
import de.zonlykroks.chemistry.menu.MachineMenu;

import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class Machine<E extends MachineBlockEntity, M extends MachineMenu> {
	private final String displayName;
	private Block block;
	private Item item;
	private BlockEntityType<E> type;
	private MenuType<M> menu;

	Machine(String displayName) {
		this.displayName = displayName;
	}

	void bind(Block block, BlockEntityType<E> type, MenuType<M> menu) {
		this.block = block;
		this.item = block.asItem();
		this.type = type;
		this.menu = menu;
	}

	public String displayName() {
		return displayName;
	}

	public Block block() {
		return block;
	}

	public Item item() {
		return item;
	}

	public BlockEntityType<E> type() {
		return type;
	}

	public MenuType<M> menu() {
		return menu;
	}
}
