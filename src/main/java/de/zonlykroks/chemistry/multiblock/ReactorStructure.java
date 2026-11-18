package de.zonlykroks.chemistry.multiblock;

import de.zonlykroks.chemistry.block.machine.ReactorPortBlockEntity;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;
import de.zonlykroks.chemistry.registry.MachineRegistry;

import java.util.Optional;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public record ReactorStructure(int fuelRods, int controlRods, Set<BlockPos> shell) {
	public static final int MIN_SIDE = 5;
	public static final int MAX_SIDE = 13;

	private static final int MAX_SHELL_BLOCKS = 6 * MAX_SIDE * MAX_SIDE;

	public static Optional<ReactorStructure> scan(Level level, BlockPos origin) {
		MachineRegistry machines = ChemistryRegistry.get().machines();
		Block casing = machines.reactorCasing();
		Block port = machines.reactorPort();
		Block fuelRod = machines.fuelRod();
		Block controlRod = machines.controlRod();

		Optional<Set<BlockPos>> found = StructureScan.floodFill(level, origin, block -> block == casing || block == port, StructureScan.FACES, MAX_SHELL_BLOCKS);
		if (found.isEmpty()) {
			return Optional.empty();
		}
		Set<BlockPos> shell = found.get();
		StructureScan.Bounds bounds = StructureScan.Bounds.of(shell);
		if (!validSide(bounds.sizeX()) || !validSide(bounds.sizeY()) || !validSide(bounds.sizeZ())) {
			return Optional.empty();
		}
		if (shell.size() != bounds.boundaryCount() || !shell.stream().allMatch(bounds::onBoundary) || bounds.faceTouches(origin) != 1) {
			return Optional.empty();
		}

		int height = bounds.sizeY() - 2;
		int fuelColumns = 0;
		int controlColumns = 0;
		for (int x = bounds.minX() + 1; x < bounds.maxX(); x++) {
			for (int z = bounds.minZ() + 1; z < bounds.maxZ(); z++) {
				BlockState bottom = level.getBlockState(new BlockPos(x, bounds.minY() + 1, z));
				Block kind = bottom.getBlock();
				boolean empty = bottom.isAir();
				if (!empty && kind != fuelRod && kind != controlRod) {
					return Optional.empty();
				}
				for (int y = bounds.minY() + 2; y < bounds.maxY(); y++) {
					BlockState here = level.getBlockState(new BlockPos(x, y, z));
					if (empty ? !here.isAir() : here.getBlock() != kind) {
						return Optional.empty();
					}
				}
				fuelColumns += kind == fuelRod ? 1 : 0;
				controlColumns += kind == controlRod ? 1 : 0;
			}
		}
		if (fuelColumns == 0 || controlColumns == 0) {
			return Optional.empty();
		}
		return Optional.of(new ReactorStructure(fuelColumns * height, controlColumns * height, shell));
	}

	public void linkPorts(Level level, BlockPos controller) {
		for (BlockPos pos : shell) {
			if (level.getBlockEntity(pos) instanceof ReactorPortBlockEntity port) {
				port.link(controller);
			}
		}
	}

	private static boolean validSide(int side) {
		return side >= MIN_SIDE && side <= MAX_SIDE;
	}
}
