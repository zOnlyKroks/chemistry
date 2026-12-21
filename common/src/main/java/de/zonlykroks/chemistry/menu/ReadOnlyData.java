package de.zonlykroks.chemistry.menu;

import java.util.function.IntUnaryOperator;

import net.minecraft.world.inventory.ContainerData;

public record ReadOnlyData(int count, IntUnaryOperator getter) implements ContainerData {
	@Override
	public int get(int id) {
		return getter.applyAsInt(id);
	}

	@Override
	public void set(int id, int value) {}

	@Override
	public int getCount() {
		return count;
	}
}
