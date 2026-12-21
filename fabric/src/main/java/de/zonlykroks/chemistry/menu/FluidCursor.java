package de.zonlykroks.chemistry.menu;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageUtil;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;

public final class FluidCursor {
	private FluidCursor() {
	}

	public static boolean interact(Player player, AbstractContainerMenu menu, Storage<FluidVariant> tank) {
		Storage<FluidVariant> held = ContainerItemContext.ofPlayerCursor(player, menu).find(FluidStorage.ITEM);
		return held != null && (move(tank, held) || move(held, tank));
	}

	private static boolean move(Storage<FluidVariant> from, Storage<FluidVariant> to) {
		try (Transaction transaction = Transaction.openOuter()) {
			if (StorageUtil.move(from, to, variant -> true, Long.MAX_VALUE, transaction) > 0) {
				transaction.commit();
				return true;
			}
			return false;
		}
	}
}
