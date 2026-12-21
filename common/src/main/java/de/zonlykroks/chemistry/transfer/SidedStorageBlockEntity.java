package de.zonlykroks.chemistry.transfer;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.Direction;

public interface SidedStorageBlockEntity {
	default @Nullable Storage<FluidVariant> getFluidStorage(@Nullable Direction side) {
		return null;
	}

	default @Nullable Storage<ItemVariant> getItemStorage(@Nullable Direction side) {
		return null;
	}
}
