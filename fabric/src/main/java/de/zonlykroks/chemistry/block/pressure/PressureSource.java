package de.zonlykroks.chemistry.block.pressure;

import de.zonlykroks.chemistry.Chemistry;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.Direction;

import net.fabricmc.fabric.api.lookup.v1.block.BlockApiLookup;

public interface PressureSource {
	BlockApiLookup<PressureSource, @Nullable Direction> SIDED =
		BlockApiLookup.get(Chemistry.id("sided_pressure"), PressureSource.class, Direction.class);

	int pressureBar();
}
