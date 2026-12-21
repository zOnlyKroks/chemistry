package de.zonlykroks.chemistry.transfer;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

public record FluidVariant(Fluid fluid, DataComponentPatch components) {
	// same format as Fabric's, so existing tanks still load
	public static final Codec<FluidVariant> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		BuiltInRegistries.FLUID.byNameCodec().fieldOf("fluid").forGetter(FluidVariant::fluid),
		DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(FluidVariant::components)
	).apply(instance, FluidVariant::of));

	private static final FluidVariant BLANK = new FluidVariant(Fluids.EMPTY, DataComponentPatch.EMPTY);

	public static FluidVariant blank() {
		return BLANK;
	}

	public static FluidVariant of(Fluid fluid) {
		return of(fluid, DataComponentPatch.EMPTY);
	}

	public static FluidVariant of(Fluid fluid, DataComponentPatch components) {
		return fluid == Fluids.EMPTY ? BLANK : new FluidVariant(fluid, components);
	}

	public Fluid getFluid() {
		return fluid;
	}

	public boolean isBlank() {
		return fluid == Fluids.EMPTY;
	}
}
