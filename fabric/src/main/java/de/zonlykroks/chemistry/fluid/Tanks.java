package de.zonlykroks.chemistry.fluid;

import net.minecraft.core.registries.BuiltInRegistries;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.SingleFluidStorage;

public final class Tanks {
	private Tanks() {
	}

	public static long fill(SingleFluidStorage tank, FluidVariant variant, long amount) {
		if (tank.variant.isBlank()) {
			tank.variant = variant;
		}
		if (!tank.variant.equals(variant)) {
			return 0;
		}
		long accepted = Math.max(0, Math.min(amount, tank.getCapacity() - tank.amount));
		tank.amount += accepted;
		return accepted;
	}

	public static void drain(SingleFluidStorage tank, long amount) {
		tank.amount = Math.max(0, tank.amount - amount);
		if (tank.amount == 0) {
			tank.variant = FluidVariant.blank();
		}
	}

	public static int rawFluidId(SingleFluidStorage tank) {
		return BuiltInRegistries.FLUID.getId(tank.getResource().getFluid());
	}

	public static int milliBuckets(SingleFluidStorage tank) {
		return (int) (tank.getAmount() * 1000 / FluidConstants.BUCKET);
	}
}
