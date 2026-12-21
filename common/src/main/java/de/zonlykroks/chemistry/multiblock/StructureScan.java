package de.zonlykroks.chemistry.multiblock;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public final class StructureScan {
	public static final List<Vec3i> FACES = Arrays.stream(Direction.values())
		.map(direction -> new Vec3i(direction.getStepX(), direction.getStepY(), direction.getStepZ()))
		.toList();

	public static final List<Vec3i> HORIZONTAL_NEIGHBOURS = horizontalNeighbours();

	private StructureScan() {
	}

	private static List<Vec3i> horizontalNeighbours() {
		List<Vec3i> offsets = new ArrayList<>();
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				if (dx != 0 || dz != 0) {
					offsets.add(new Vec3i(dx, 0, dz));
				}
			}
		}
		return List.copyOf(offsets);
	}

	public static Optional<Set<BlockPos>> floodFill(Level level, BlockPos origin, Predicate<Block> member, List<Vec3i> offsets, int limit) {
		Set<BlockPos> found = new HashSet<>();
		Deque<BlockPos> frontier = new ArrayDeque<>();
		found.add(origin);
		frontier.add(origin);
		while (!frontier.isEmpty()) {
			BlockPos current = frontier.poll();
			for (Vec3i offset : offsets) {
				BlockPos next = current.offset(offset);
				if (member.test(level.getBlockState(next).getBlock()) && found.add(next)) {
					if (found.size() > limit) {
						return Optional.empty();
					}
					frontier.add(next);
				}
			}
		}
		return Optional.of(found);
	}

	public record Bounds(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
		public static Bounds of(Collection<BlockPos> positions) {
			int minX = Integer.MAX_VALUE;
			int minY = Integer.MAX_VALUE;
			int minZ = Integer.MAX_VALUE;
			int maxX = Integer.MIN_VALUE;
			int maxY = Integer.MIN_VALUE;
			int maxZ = Integer.MIN_VALUE;
			for (BlockPos pos : positions) {
				minX = Math.min(minX, pos.getX());
				minY = Math.min(minY, pos.getY());
				minZ = Math.min(minZ, pos.getZ());
				maxX = Math.max(maxX, pos.getX());
				maxY = Math.max(maxY, pos.getY());
				maxZ = Math.max(maxZ, pos.getZ());
			}
			return new Bounds(minX, minY, minZ, maxX, maxY, maxZ);
		}

		public int sizeX() {
			return maxX - minX + 1;
		}

		public int sizeY() {
			return maxY - minY + 1;
		}

		public int sizeZ() {
			return maxZ - minZ + 1;
		}

		public boolean onBoundary(BlockPos pos) {
			return pos.getX() == minX || pos.getX() == maxX || pos.getY() == minY || pos.getY() == maxY || pos.getZ() == minZ || pos.getZ() == maxZ;
		}

		public int boundaryCount() {
			return sizeX() * sizeY() * sizeZ() - (sizeX() - 2) * (sizeY() - 2) * (sizeZ() - 2);
		}

		public int faceTouches(BlockPos pos) {
			int touches = 0;
			touches += pos.getX() == minX || pos.getX() == maxX ? 1 : 0;
			touches += pos.getY() == minY || pos.getY() == maxY ? 1 : 0;
			touches += pos.getZ() == minZ || pos.getZ() == maxZ ? 1 : 0;
			return touches;
		}
	}
}
