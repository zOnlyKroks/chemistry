package de.zonlykroks.chemistry.client;

import de.zonlykroks.chemistry.block.machine.CrusherBlockEntity;
import de.zonlykroks.chemistry.block.machine.HeaterBlockEntity;
import de.zonlykroks.chemistry.block.machine.PressBlockEntity;
import de.zonlykroks.chemistry.block.machine.PressureGeneratorBlockEntity;
import de.zonlykroks.chemistry.block.thermal.HeatShuntBlockEntity;
import de.zonlykroks.chemistry.block.thermal.HeatSource;
import de.zonlykroks.chemistry.chem.ChemistryData;
import de.zonlykroks.chemistry.client.screen.AcceleratorScreen;
import de.zonlykroks.chemistry.client.screen.AirSeparatorScreen;
import de.zonlykroks.chemistry.client.screen.CondenserScreen;
import de.zonlykroks.chemistry.client.screen.NuclearReactorScreen;
import de.zonlykroks.chemistry.client.screen.SingleTankScreen;
import de.zonlykroks.chemistry.client.screen.BatteryScreen;
import de.zonlykroks.chemistry.client.screen.ItemProcessorScreen;
import de.zonlykroks.chemistry.client.screen.GasTurbineScreen;
import de.zonlykroks.chemistry.client.screen.ReactorScreen;
import de.zonlykroks.chemistry.client.screen.SetpointScreen;
import de.zonlykroks.chemistry.client.screen.VoidScreen;
import de.zonlykroks.chemistry.menu.machine.CrusherMenu;
import de.zonlykroks.chemistry.menu.machine.HeatShuntMenu;
import de.zonlykroks.chemistry.menu.machine.HeaterMenu;
import de.zonlykroks.chemistry.menu.machine.PressMenu;
import de.zonlykroks.chemistry.menu.machine.SingleTankMenu;
import de.zonlykroks.chemistry.menu.machine.PressureGeneratorMenu;
import de.zonlykroks.chemistry.menu.machine.VoidMenu;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;

import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;

public class ChemistryClient implements ClientModInitializer {
	private static final Material WATER_STILL = new Material(Identifier.withDefaultNamespace("block/water_still"));
	private static final Material WATER_FLOW = new Material(Identifier.withDefaultNamespace("block/water_flow"));

	@Override
	public void onInitializeClient() {
		MenuScreens.register(ChemistryRegistry.get().machines().reactor().menu(), ReactorScreen::new);
		MenuScreens.register(ChemistryRegistry.get().machines().pressureReactor().menu(), ReactorScreen::new);
		MenuScreens.register(ChemistryRegistry.get().machines().electrolyzer().menu(), ReactorScreen::new);
		MenuScreens.register(ChemistryRegistry.get().machines().oreSeparator().menu(), ReactorScreen::new);
		MenuScreens.register(ChemistryRegistry.get().machines().distillationColumn().menu(), ReactorScreen::new);
		MenuScreens.register(ChemistryRegistry.get().machines().gasTurbine().menu(), GasTurbineScreen::new);
		MenuScreens.register(ChemistryRegistry.get().machines().battery().menu(), BatteryScreen::new);
		MenuScreens.<HeaterMenu, SetpointScreen<HeaterMenu>>register(ChemistryRegistry.get().machines().heater().menu(),
			(menu, inventory, title) -> new SetpointScreen<>(menu, inventory, title, "K", HeatSource.AMBIENT_KELVIN, HeaterBlockEntity.MAX_TARGET, 0xFFE0401C));
		MenuScreens.<HeatShuntMenu, SetpointScreen<HeatShuntMenu>>register(ChemistryRegistry.get().machines().heatShunt().menu(),
			(menu, inventory, title) -> new SetpointScreen<>(menu, inventory, title, "K", HeatSource.AMBIENT_KELVIN, HeatShuntBlockEntity.MAX_THRESHOLD, 0xFFE08A2C));
		MenuScreens.<VoidMenu, VoidScreen>register(ChemistryRegistry.get().machines().gasVent().menu(), VoidScreen::new);
		MenuScreens.<VoidMenu, VoidScreen>register(ChemistryRegistry.get().machines().itemVoid().menu(), VoidScreen::new);
		MenuScreens.<PressureGeneratorMenu, SetpointScreen<PressureGeneratorMenu>>register(ChemistryRegistry.get().machines().pressureGenerator().menu(),
			(menu, inventory, title) -> new SetpointScreen<>(menu, inventory, title, "bar", PressureGeneratorBlockEntity.MIN_TARGET_BAR, PressureGeneratorBlockEntity.MAX_TARGET_BAR, 0xFF5AA0E0));
		MenuScreens.register(ChemistryRegistry.get().machines().particleAccelerator().menu(), AcceleratorScreen::new);
		MenuScreens.register(ChemistryRegistry.get().machines().isotopeSeparator().menu(), ReactorScreen::new);
		MenuScreens.register(ChemistryRegistry.get().machines().decayChamber().menu(), ReactorScreen::new);
		MenuScreens.<SingleTankMenu, SingleTankScreen>register(ChemistryRegistry.get().machines().waterPump().menu(),
			(menu, inventory, title) -> new SingleTankScreen(menu, inventory, title, "Needs water beside it"));
		MenuScreens.register(ChemistryRegistry.get().machines().condenser().menu(), CondenserScreen::new);
		MenuScreens.<SingleTankMenu, SingleTankScreen>register(ChemistryRegistry.get().machines().fluidTank().menu(),
			(menu, inventory, title) -> new SingleTankScreen(menu, inventory, title, "Middle-click tank to void"));
		MenuScreens.register(ChemistryRegistry.get().machines().nuclearReactor().menu(), NuclearReactorScreen::new);
		MenuScreens.register(ChemistryRegistry.get().machines().airSeparator().menu(), AirSeparatorScreen::new);
		MenuScreens.<CrusherMenu, ItemProcessorScreen<CrusherMenu>>register(ChemistryRegistry.get().machines().crusher().menu(),
			(menu, inventory, title) -> new ItemProcessorScreen<>(menu, inventory, title, CrusherBlockEntity.CRUSH_TICKS, 0xFF9A9AA8, "Ore", "Dust"));
		MenuScreens.<PressMenu, ItemProcessorScreen<PressMenu>>register(ChemistryRegistry.get().machines().press().menu(),
			(menu, inventory, title) -> new ItemProcessorScreen<>(menu, inventory, title, PressBlockEntity.PRESS_TICKS, 0xFFC8B48C, "Ingot", "Plate"));
		ChemistryData data = ChemistryData.get();
		ChemistryRegistry.get().materials().fluids().forEach((id, set) -> {
			int color = data.require(id).argb();
			FluidRenderingRegistry.register(
				set.still(),
				set.flowing(),
				new FluidModel.Unbaked(WATER_STILL, WATER_FLOW, null, BlockTintSources.constant(color))
			);
		});
	}
}
