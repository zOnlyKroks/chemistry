package de.zonlykroks.chemistry.block.thermal;

import de.zonlykroks.chemistry.Chemistry;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.Direction;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import net.fabricmc.fabric.api.lookup.v1.block.BlockApiLookup;

public final class ThermalStorage {
	public static final BlockApiLookup<ThermalStorage, @Nullable Direction> SIDED =
		BlockApiLookup.get(Chemistry.id("sided_thermal"), ThermalStorage.class, Direction.class);

	public static final double AMBIENT_KELVIN = 298.0;

	private double capacityKilojoulesPerKelvin;
	private double kelvin = AMBIENT_KELVIN;

	public ThermalStorage(double capacityKilojoulesPerKelvin) {
		this.capacityKilojoulesPerKelvin = capacityKilojoulesPerKelvin;
	}

	public double kelvin() {
		return kelvin;
	}

	public int roundedKelvin() {
		return (int) Math.round(kelvin);
	}

	public double capacity() {
		return capacityKilojoulesPerKelvin;
	}

	public void setCapacity(double kilojoulesPerKelvin) {
		capacityKilojoulesPerKelvin = kilojoulesPerKelvin;
	}

	public void addHeat(double kilojoules) {
		kelvin = Math.max(0, kelvin + kilojoules / capacityKilojoulesPerKelvin);
	}

	public void loseToAmbient(double conductance) {
		kelvin -= conductance * (kelvin - AMBIENT_KELVIN) / capacityKilojoulesPerKelvin;
	}

	// Vents heat to the environment, but only the part above the threshold, so the body settles at the threshold instead of cooling past it.
	public void ventAbove(double thresholdKelvin, double conductance) {
		if (kelvin <= thresholdKelvin) {
			return;
		}
		double vented = Math.min(conductance * (kelvin - AMBIENT_KELVIN), (kelvin - thresholdKelvin) * capacityKilojoulesPerKelvin);
		kelvin -= vented / capacityKilojoulesPerKelvin;
	}

	public void exchangeWithFixed(double sourceKelvin, double conductance) {
		double flow = Math.min(Math.abs(sourceKelvin - kelvin) * capacityKilojoulesPerKelvin, conductance * Math.abs(sourceKelvin - kelvin));
		kelvin += Math.signum(sourceKelvin - kelvin) * flow / capacityKilojoulesPerKelvin;
	}

	// Heat only flows from hot to cold; the transfer is capped at the amount that would equalise both bodies, so it never overshoots.
	public void conductTo(ThermalStorage other, double conductance, boolean allowOut, boolean allowIn) {
		double difference = kelvin - other.kelvin;
		if (difference == 0 || (difference > 0 && !allowOut) || (difference < 0 && !allowIn)) {
			return;
		}
		double equalising = Math.abs(difference) * capacityKilojoulesPerKelvin * other.capacityKilojoulesPerKelvin
			/ (capacityKilojoulesPerKelvin + other.capacityKilojoulesPerKelvin);
		double flow = Math.signum(difference) * Math.min(conductance * Math.abs(difference), equalising);
		kelvin -= flow / capacityKilojoulesPerKelvin;
		other.kelvin += flow / other.capacityKilojoulesPerKelvin;
	}

	public void save(ValueOutput output, String name) {
		output.putDouble(name, kelvin);
	}

	public void load(ValueInput input, String name) {
		kelvin = input.getDoubleOr(name, AMBIENT_KELVIN);
	}
}
