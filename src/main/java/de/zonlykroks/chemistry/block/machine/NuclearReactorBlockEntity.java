package de.zonlykroks.chemistry.block.machine;

import de.zonlykroks.chemistry.config.ChemistryConfig;
import de.zonlykroks.chemistry.api.event.NuclearReactorEvents;
import de.zonlykroks.chemistry.block.power.EnergyPush;
import de.zonlykroks.chemistry.block.power.Fuels;
import de.zonlykroks.chemistry.block.thermal.HeatSource;
import de.zonlykroks.chemistry.chem.Reaction;
import de.zonlykroks.chemistry.chem.ReactionType;
import de.zonlykroks.chemistry.fluid.Tanks;
import de.zonlykroks.chemistry.multiblock.FissionFuels;
import de.zonlykroks.chemistry.multiblock.ReactorStructure;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;
import de.zonlykroks.chemistry.registry.MaterialRegistry;

import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.SingleFluidStorage;

public class NuclearReactorBlockEntity extends MultiblockControllerBlockEntity {
	public static final int FUEL_SLOTS = 3;
	public static final int COOLANT_TANK = 0;
	public static final int NEUTRON_TANK = 2;
	public static final int ASSEMBLED_FLAG = 1 << 14;
	public static final int ROD_MASK = ASSEMBLED_FLAG - 1;
	public static final double OPERATING_KELVIN = 330;

	private static final int CYCLE_TICKS = 20;
	private static final double VESSEL_KJ_PER_K_BASE = 600;
	private static final double VESSEL_KJ_PER_K_PER_ROD = 60;
	private static final double THERMAL_RATIO = 3.0;
	private static final double POWER_PER_ROD_TICK = 20;
	private static final double COOLANT_KJ_PER_BUCKET = 12_000;
	private static final long PUSH_RATE = 2_000;
	private static final double BACKGROUND_NEUTRON_CHANCE = 0.25;
	private static final double CONTROL_ABSORPTION = 2.5;
	private static final double MIN_REACTIVITY = 0.15;
	private static final double BASE_REACTIVITY = 1.2;

	private double fuelEnergy;
	private int fuelRods;
	private int controlRods;

	public NuclearReactorBlockEntity(BlockPos pos, BlockState state) {
		super(ChemistryRegistry.get().machines().nuclearReactor().type(), pos, state);
		energy(1_000_000, 0, PUSH_RATE);
	}

	public static long energyPerBurn() {
		return Math.round(ChemistryConfig.get().nuclear.energyPerFuelItem);
	}

	public static double heatPerBurn() {
		return ChemistryConfig.get().nuclear.energyPerFuelItem * THERMAL_RATIO / Fuels.ENERGY_PER_KILOJOULE;
	}

	public static boolean isAssembled(int extra) {
		return (extra & ASSEMBLED_FLAG) != 0;
	}

	public static int fuelRodsOf(int extra) {
		return extra & ROD_MASK;
	}

	public static double reactivity(int fuel, int control) {
		return Math.max(MIN_REACTIVITY, BASE_REACTIVITY - CONTROL_ABSORPTION * control / Math.max(1, fuel + control));
	}

	public static double outputPerTick(int fuel, int control) {
		return POWER_PER_ROD_TICK * fuel * reactivity(fuel, control);
	}

	@Override
	protected ReactionType reactionType() {
		return ReactionType.FISSION;
	}

	@Override
	protected int extraData() {
		return isAssembled() ? (fuelRods & ROD_MASK) | ASSEMBLED_FLAG : 0;
	}

	@Override
	protected int extraData2() {
		return controlRods;
	}

	@Override
	protected int scanIntervalTicks() {
		return CYCLE_TICKS;
	}

	@Override
	protected boolean scanStructure(Level level, BlockPos pos) {
		Optional<ReactorStructure> structure = ReactorStructure.scan(level, pos);
		fuelRods = structure.map(ReactorStructure::fuelRods).orElse(0);
		controlRods = structure.map(ReactorStructure::controlRods).orElse(0);
		structure.ifPresent(found -> found.linkPorts(level, pos));
		return structure.isPresent();
	}

	@Override
	protected void tickMultiblock(Level level, BlockPos pos, BlockState state) {
		HeatSource.exchange(level, pos, thermal());
		EnergyPush.toNeighbours(level, pos, energyStorage(), PUSH_RATE);
		if (level.getGameTime() % CYCLE_TICKS != 0) {
			return;
		}
		thermal().setCapacity(VESSEL_KJ_PER_K_BASE + VESSEL_KJ_PER_K_PER_ROD * fuelRods);
		boolean overheated = thermal().kelvin() >= ChemistryConfig.get().nuclear.meltdownKelvin;
		double produced = isAssembled() && !level.hasNeighborSignal(pos) && !overheated ? produce(level) : 0;
		cool();
		status = produced > 0 ? STATUS_REACTING : STATUS_IDLE;
		if (isAssembled() && thermal().kelvin() >= ChemistryConfig.get().nuclear.meltdownKelvin && meltdown(level, pos)) {
			return;
		}
		setChanged();
	}

	private double produce(Level level) {
		SimpleContainer items = items();
		SingleFluidStorage neutrons = tank(NEUTRON_TANK);
		double demand = outputPerTick(fuelRods, controlRods) * CYCLE_TICKS;
		if (fuelEnergy < demand) {
			loadFuel(level, items, neutrons);
		}
		double produced = Math.min(demand, fuelEnergy);
		fuelEnergy -= produced;
		if (produced > 0) {
			addEnergy(Math.round(produced));
			thermal().addHeat(produced * THERMAL_RATIO / Fuels.ENERGY_PER_KILOJOULE);
		}
		return produced;
	}

	private void loadFuel(Level level, SimpleContainer items, SingleFluidStorage neutrons) {
		Optional<Reaction> fuel = FissionFuels.next(items, FUEL_SLOTS);
		if (fuel.isEmpty()) {
			return;
		}
		Reaction reaction = fuel.get();
		MaterialRegistry materials = ChemistryRegistry.get().materials();
		if (neutrons.getAmount() < FluidConstants.BUCKET) {
			if (level.getRandom().nextDouble() < BACKGROUND_NEUTRON_CHANCE) {
				Tanks.fill(neutrons, materials.variant(FissionFuels.NEUTRON), FluidConstants.BUCKET);
			}
			return;
		}
		if (!FissionFuels.hasRoomForFragments(items, FUEL_SLOTS, reaction)) {
			return;
		}
		FissionFuels.consume(items, FUEL_SLOTS, reaction);
		Tanks.drain(neutrons, FluidConstants.BUCKET);
		Tanks.fill(neutrons, materials.variant(FissionFuels.NEUTRON), reaction.outputs().getOrDefault(FissionFuels.NEUTRON, 0) * FluidConstants.BUCKET);
		FissionFuels.depositFragments(items, FUEL_SLOTS, reaction);
		fuelEnergy += ChemistryConfig.get().nuclear.energyPerFuelItem;
	}

	private void cool() {
		double excess = thermal().kelvin() - OPERATING_KELVIN;
		SingleFluidStorage coolant = tank(COOLANT_TANK);
		if (excess <= 0 || !coolant.variant.equals(ChemistryRegistry.get().materials().variant("water")) || coolant.amount < FluidConstants.BUCKET) {
			return;
		}
		double neededBuckets = excess * thermal().capacity() / COOLANT_KJ_PER_BUCKET;
		long available = coolant.amount / FluidConstants.BUCKET;
		long used = Math.min(Math.min(available, Math.max(1, fuelRods)), (long) Math.ceil(neededBuckets));
		Tanks.drain(coolant, used * FluidConstants.BUCKET);
		thermal().addHeat(-Math.min(excess * thermal().capacity(), used * COOLANT_KJ_PER_BUCKET));
	}

	/**
	 * @return whether the reactor exploded
	 */
	private boolean meltdown(Level level, BlockPos pos) {
		ChemistryConfig.Nuclear config = ChemistryConfig.get().nuclear;
		float power = Math.min(config.maxExplosionPower, 4F + fuelRods / 2F);
		if (NuclearReactorEvents.MELTDOWN.invoker().onMeltdown(level, pos, power)) {
			return false;
		}
		if (!config.meltdownExplosions || power <= 0) {
			// Shut down instead: the loaded fuel is spent, and the reactor stays off until it has cooled.
			fuelEnergy = 0;
			return false;
		}
		level.explode(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, power, Level.ExplosionInteraction.BLOCK);
		return true;
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putDouble("fuel_energy", fuelEnergy);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		fuelEnergy = input.getDoubleOr("fuel_energy", 0);
	}
}
