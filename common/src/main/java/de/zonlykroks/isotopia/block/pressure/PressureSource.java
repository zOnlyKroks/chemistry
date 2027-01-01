package de.zonlykroks.isotopia.block.pressure;

import de.zonlykroks.kroklib.transfer.BlockLookup;

public interface PressureSource {
	BlockLookup<PressureSource> LOOKUP = new BlockLookup<>();

	int pressureBar();
}
