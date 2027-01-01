package de.zonlykroks.isotopia.config;

import de.zonlykroks.isotopia.Isotopia;
import de.zonlykroks.kroklib.config.ConfigEntry;
import de.zonlykroks.kroklib.config.ConfigFile;
import de.zonlykroks.kroklib.platform.Loader;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// Server values win while connected, see IsotopiaSync
public final class IsotopiaConfig {
	private static final ConfigFile<IsotopiaConfig> FILE = new ConfigFile<>(IsotopiaConfig.class, IsotopiaConfig::new, Isotopia.MOD_ID + "/config.json");

	private static IsotopiaConfig local = new IsotopiaConfig();
	private static IsotopiaConfig fromServer;

	@ConfigEntry("Machine speeds and energy costs, in E (energy units).")
	public Machines machines = new Machines();

	@ConfigEntry("Generators and storage.")
	public Power power = new Power();

	@ConfigEntry("The nuclear reactor multiblock.")
	public Nuclear nuclear = new Nuclear();

	@ConfigEntry("Radiation from radioactive items in player inventories.")
	public Radiation radiation = new Radiation();

	@ConfigEntry("Ore generation. Only applies to newly generated chunks, and needs a restart.")
	public Worldgen worldgen = new Worldgen();

	@ConfigEntry("Reactions. Add or replace reactions with JSON files in config/isotopia/reactions or in a datapack under data/<namespace>/isotopia/reactions.")
	public Reactions reactions = new Reactions();

	@ConfigEntry("Item tooltips. Client side, the server does not override these.")
	public Tooltips tooltips = new Tooltips();

	public static IsotopiaConfig get() {
		return fromServer != null ? fromServer : local;
	}

	public static IsotopiaConfig local() {
		return local;
	}

	public static void loadLocal() {
		local = FILE.load();
	}

	public static void saveLocal(IsotopiaConfig config) {
		FILE.save(config);
		local = config;
	}

	public static ConfigFile<IsotopiaConfig> file() {
		return FILE;
	}

	public static Path directory() {
		return Loader.get().configDirectory().resolve(Isotopia.MOD_ID);
	}

	public static IsotopiaConfig fromJson(String json) {
		return FILE.fromJson(json);
	}

	public String toJson() {
		return FILE.toJson(this);
	}

	public static void setFromServer(IsotopiaConfig config) {
		fromServer = config;
	}

	public static final class Machines {
		@ConfigEntry(value = "Ticks between reaction attempts in the chemical reactors, electrolyzer, separators and the other reaction machines.", min = 1, max = 1200)
		public int reactionIntervalTicks = 20;

		@ConfigEntry(value = "Electrolyzer efficiency: the reaction's enthalpy is divided by this. Above 1 can create energy from nothing.", min = 0.01, max = 1)
		public double electrolyzerEfficiency = 0.7;

		@ConfigEntry(value = "Minimum electrolyzer energy per run.", min = 0)
		public long electrolyzerMinimumEnergy = 400;

		@ConfigEntry(value = "Ore separator energy per run.", min = 0)
		public long oreSeparatorEnergy = 150;

		@ConfigEntry(value = "Distillation column energy per run.", min = 0)
		public long distillationEnergy = 200;

		@ConfigEntry(value = "Decay chamber energy per decay.", min = 0)
		public long decayChamberEnergy = 120;

		@ConfigEntry(value = "Isotope separator base energy per run.", min = 0)
		public long isotopeSeparatorEnergy = 300;

		@ConfigEntry(value = "Isotope separator energy added per input unit.", min = 0)
		public long isotopeSeparatorEnergyPerInput = 40;

		@ConfigEntry(value = "Particle accelerator base energy per run.", min = 0)
		public long acceleratorEnergy = 5_000;

		@ConfigEntry(value = "Particle accelerator energy added per proton of the product.", min = 0)
		public long acceleratorEnergyPerProton = 1_500;

		@ConfigEntry(value = "Ticks the crusher needs for one item.", min = 1, max = 12_000)
		public int crusherTicks = 100;

		@ConfigEntry(value = "Ticks the press needs for one item.", min = 1, max = 12_000)
		public int pressTicks = 60;

		@ConfigEntry(value = "Ticks the condenser needs for one item.", min = 1, max = 12_000)
		public int condenserTicks = 40;

		@ConfigEntry(value = "Buckets of water the water pump makes per second.", min = 0, max = 16)
		public int waterPumpBucketsPerSecond = 4;

		@ConfigEntry(value = "Water pump energy per bucket.", min = 0)
		public long waterPumpEnergyPerBucket = 150;

		@ConfigEntry(value = "Pressure generator energy per bar of pressure.", min = 0)
		public long pressureGeneratorEnergyPerBar = 30;
	}

	public static final class Power {
		@ConfigEntry(value = "Solar panel output per tick in full daylight.", min = 0)
		public int solarOutputPerTick = 8;

		@ConfigEntry(value = "Gas turbine output per tick while burning fuel.", min = 1)
		public long gasTurbineOutputPerTick = 120;

		@ConfigEntry(value = "Multiplier on the energy every fuel yields in the gas turbine.", min = 0, max = 100)
		public double fuelEnergyMultiplier = 1.0;

		@ConfigEntry(value = "Battery capacity.", min = 1)
		public long batteryCapacity = 500_000;
	}

	public static final class Nuclear {
		@ConfigEntry(value = "Energy released by fissioning one fuel item.", min = 0)
		public double energyPerFuelItem = 600_000;

		@ConfigEntry(value = "Core temperature in kelvin at which the reactor melts down.", min = 400, max = 100_000)
		public double meltdownKelvin = 1500;

		@ConfigEntry("Whether a meltdown explodes. When false the reactor shuts down instead: the loaded fuel is lost and it stays off until it cools below the meltdown temperature.")
		public boolean meltdownExplosions = true;

		@ConfigEntry(value = "Largest meltdown explosion power (a TNT explosion is 4).", min = 0, max = 32)
		public float maxExplosionPower = 12;
	}

	public static final class Radiation {
		@ConfigEntry("Whether radiation harms players. The geiger counter keeps working when off.")
		public boolean enabled = true;

		@ConfigEntry(value = "Ticks between radiation checks.", min = 1, max = 1200)
		public int checkIntervalTicks = 40;

		@ConfigEntry(value = "Dose that causes weakness.", min = 0)
		public double mildDose = 1.0;

		@ConfigEntry(value = "Dose that adds poison.", min = 0)
		public double severeDose = 3.0;

		@ConfigEntry(value = "Dose that adds wither.", min = 0)
		public double lethalDose = 6.0;

		@ConfigEntry(value = "Fraction of the dose each lead plate in the inventory blocks.", min = 0, max = 1)
		public double shieldingPerLeadPlate = 0.1;

		@ConfigEntry(value = "Most of the dose lead plates can block together.", min = 0, max = 1)
		public double maxShielding = 0.9;
	}

	public static final class Worldgen {
		@ConfigEntry("Whether chemistry ores generate at all.")
		public boolean oresEnabled = true;

		@ConfigEntry("Ores that do not generate, by substance id, like \"uraninite\". Vein sizes and counts can be changed with a datapack overriding data/isotopia/worldgen/placed_feature/ore_<id>.json.")
		public List<String> disabledOres = new ArrayList<>();
	}

	public static final class Tooltips {
		@ConfigEntry("Whether item tooltips show the chemical composition, for vanilla items too.")
		public boolean showFormulas = true;

		@ConfigEntry("Whether the composition line also gives the molar mass in g/mol.")
		public boolean showMolarMass = true;

		@ConfigEntry("Whether the composition line only appears while the advanced tooltips key (F3+H) is on.")
		public boolean onlyWithAdvancedTooltips = false;
	}

	public static final class Reactions {
		@ConfigEntry("Reactions that are removed, by id, like \"haber_process\". Applied after datapacks and the reactions folder.")
		public List<String> disabled = new ArrayList<>();
	}
}
