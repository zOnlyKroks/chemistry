package de.zonlykroks.isotopia.multiblock;

import de.zonlykroks.isotopia.registry.IsotopiaRegistry;
import de.zonlykroks.isotopia.registry.MachineRegistry;
import de.zonlykroks.kroklib.world.StructureScan;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public final class AcceleratorRing {
	public static final int MIN_RADIUS = 3;
	public static final int MAX_RADIUS = 12;
	public static final int NOT_ASSEMBLED = 0;

	private static final int MAX_BLOCKS = 8 * MAX_RADIUS;

	private AcceleratorRing() {
	}

	public static Set<BlockPos> cells(BlockPos center, int radius) {
		Set<BlockPos> cells = new HashSet<>();
		int x = radius;
		int z = 0;
		int error = 1 - radius;
		while (x >= z) {
			for (int signX : new int[] {-1, 1}) {
				for (int signZ : new int[] {-1, 1}) {
					cells.add(center.offset(signX * x, 0, signZ * z));
					cells.add(center.offset(signX * z, 0, signZ * x));
				}
			}
			z++;
			if (error < 0) {
				error += 2 * z + 1;
			} else {
				x--;
				error += 2 * (z - x) + 1;
			}
		}
		return cells;
	}

	public static int scan(Level level, BlockPos origin) {
		MachineRegistry machines = IsotopiaRegistry.get().machines();
		Block tube = machines.acceleratorTube();
		Block magnet = machines.acceleratorMagnet();

		Optional<Set<BlockPos>> found = StructureScan.floodFill(level, origin, block -> block == tube || block == magnet, StructureScan.HORIZONTAL_NEIGHBOURS, MAX_BLOCKS);
		if (found.isEmpty()) {
			return NOT_ASSEMBLED;
		}
		Set<BlockPos> ring = found.get();
		StructureScan.Bounds bounds = StructureScan.Bounds.of(ring);
		int width = bounds.sizeX();
		if (width != bounds.sizeZ() || width % 2 == 0) {
			return NOT_ASSEMBLED;
		}
		int radius = (width - 1) / 2;
		if (radius < MIN_RADIUS || radius > MAX_RADIUS) {
			return NOT_ASSEMBLED;
		}
		BlockPos center = new BlockPos(bounds.minX() + radius, origin.getY(), bounds.minZ() + radius);
		if (!ring.equals(cells(center, radius))) {
			return NOT_ASSEMBLED;
		}
		for (BlockPos pole : new BlockPos[] {center.east(radius), center.west(radius), center.north(radius), center.south(radius)}) {
			if (!pole.equals(origin) && level.getBlockState(pole).getBlock() != magnet) {
				return NOT_ASSEMBLED;
			}
		}
		return radius;
	}
}
