package de.zonlykroks.isotopia.registry;

import de.zonlykroks.isotopia.Isotopia;
import de.zonlykroks.kroklib.registry.Registrar;

import java.util.List;
import java.util.stream.Stream;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public final class IsotopiaRegistry {
	static final Registrar REGISTRAR = new Registrar(Isotopia.MOD_ID);

	private static final IsotopiaRegistry INSTANCE = new IsotopiaRegistry();

	private final MaterialRegistry materials = new MaterialRegistry();
	private final MachineRegistry machines = new MachineRegistry();
	private final ToolRegistry tools = new ToolRegistry();

	private IsotopiaRegistry() {
	}

	public static IsotopiaRegistry get() {
		return INSTANCE;
	}

	public MaterialRegistry materials() {
		return materials;
	}

	public MachineRegistry machines() {
		return machines;
	}

	public ToolRegistry tools() {
		return tools;
	}

	public List<Block> simpleBlocks() {
		return Stream.concat(materials.oreBlocks().stream(), machines.cubeBlocks().stream()).toList();
	}

	public List<Block> droppingBlocks() {
		return Stream.concat(simpleBlocks().stream(), machines.customModelBlocks().stream()).toList();
	}

	public void registerAll() {
		materials.register();
		machines.register();
		tools.register();
		registerCreativeTab();
	}

	private void registerCreativeTab() {
		CreativeModeTab tab = CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
			.title(Component.translatable("itemGroup.isotopia.main"))
			.icon(() -> new ItemStack(materials.items(MaterialForm.INGOT).get("iron")))
			.displayItems((parameters, output) -> {
				for (MaterialForm form : MaterialForm.values()) {
					materials.items(form).values().forEach(output::accept);
				}
				machines.all().forEach(machine -> output.accept(machine.item()));
				tools.tools().values().forEach(kinds -> kinds.values().forEach(output::accept));
				output.accept(tools.mortar());
				output.accept(tools.wrench());
				output.accept(tools.geiger());
				machines.conduits().forEach(conduit -> output.accept(conduit.block()));
				output.accept(machines.reactorCasing());
				output.accept(machines.reactorPort());
				output.accept(machines.fuelRod());
				output.accept(machines.controlRod());
				output.accept(machines.acceleratorTube());
				output.accept(machines.acceleratorMagnet());
				output.accept(machines.solarPanel());
				output.accept(machines.creativeBattery());
			})
			.build();
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, REGISTRAR.key(Registries.CREATIVE_MODE_TAB, "main"), tab);
	}
}
