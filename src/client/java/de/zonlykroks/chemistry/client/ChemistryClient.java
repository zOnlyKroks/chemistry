package de.zonlykroks.chemistry.client;

import de.zonlykroks.chemistry.block.machine.HeaterBlockEntity;
import de.zonlykroks.chemistry.block.machine.PressureGeneratorBlockEntity;
import de.zonlykroks.chemistry.block.thermal.HeatShuntBlockEntity;
import de.zonlykroks.chemistry.block.thermal.HeatSource;
import de.zonlykroks.chemistry.chem.ChemistryData;
import de.zonlykroks.chemistry.client.screen.AirSeparatorScreen;
import de.zonlykroks.chemistry.client.screen.BatteryScreen;
import de.zonlykroks.chemistry.client.screen.CrusherScreen;
import de.zonlykroks.chemistry.client.screen.GasTurbineScreen;
import de.zonlykroks.chemistry.client.screen.ReactorScreen;
import de.zonlykroks.chemistry.client.screen.SetpointScreen;
import de.zonlykroks.chemistry.client.screen.VoidScreen;
import de.zonlykroks.chemistry.menu.machine.HeatShuntMenu;
import de.zonlykroks.chemistry.menu.machine.HeaterMenu;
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
		MenuScreens.register(ChemistryRegistry.get().reactor().menu(), ReactorScreen::new);
		MenuScreens.register(ChemistryRegistry.get().pressureReactor().menu(), ReactorScreen::new);
		MenuScreens.register(ChemistryRegistry.get().electrolyzer().menu(), ReactorScreen::new);
		MenuScreens.register(ChemistryRegistry.get().oreSeparator().menu(), ReactorScreen::new);
		MenuScreens.register(ChemistryRegistry.get().distillationColumn().menu(), ReactorScreen::new);
		MenuScreens.register(ChemistryRegistry.get().gasTurbine().menu(), GasTurbineScreen::new);
		MenuScreens.register(ChemistryRegistry.get().battery().menu(), BatteryScreen::new);
		MenuScreens.<HeaterMenu, SetpointScreen<HeaterMenu>>register(ChemistryRegistry.get().heater().menu(),
			(menu, inventory, title) -> new SetpointScreen<>(menu, inventory, title, "K", HeatSource.AMBIENT_KELVIN, HeaterBlockEntity.MAX_TARGET, 0xFFE0401C));
		MenuScreens.<HeatShuntMenu, SetpointScreen<HeatShuntMenu>>register(ChemistryRegistry.get().heatShunt().menu(),
			(menu, inventory, title) -> new SetpointScreen<>(menu, inventory, title, "K", HeatSource.AMBIENT_KELVIN, HeatShuntBlockEntity.MAX_THRESHOLD, 0xFFE08A2C));
		MenuScreens.<VoidMenu, VoidScreen>register(ChemistryRegistry.get().gasVent().menu(), VoidScreen::new);
		MenuScreens.<VoidMenu, VoidScreen>register(ChemistryRegistry.get().itemVoid().menu(), VoidScreen::new);
		MenuScreens.<PressureGeneratorMenu, SetpointScreen<PressureGeneratorMenu>>register(ChemistryRegistry.get().pressureGenerator().menu(),
			(menu, inventory, title) -> new SetpointScreen<>(menu, inventory, title, "bar", PressureGeneratorBlockEntity.MIN_TARGET_BAR, PressureGeneratorBlockEntity.MAX_TARGET_BAR, 0xFF5AA0E0));
		MenuScreens.register(ChemistryRegistry.get().airSeparator().menu(), AirSeparatorScreen::new);
		MenuScreens.register(ChemistryRegistry.get().crusher().menu(), CrusherScreen::new);
		ChemistryData data = ChemistryData.get();
		ChemistryRegistry.get().fluids().forEach((id, set) -> {
			int color = data.require(id).argb();
			FluidRenderingRegistry.register(
				set.still(),
				set.flowing(),
				new FluidModel.Unbaked(WATER_STILL, WATER_FLOW, null, BlockTintSources.constant(color))
			);
		});
	}
}
