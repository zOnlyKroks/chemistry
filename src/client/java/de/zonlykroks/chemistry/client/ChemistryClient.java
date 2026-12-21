package de.zonlykroks.chemistry.client;

import de.zonlykroks.chemistry.block.pressure.PressureGeneratorBlockEntity;
import de.zonlykroks.chemistry.block.thermal.CryocoolerBlockEntity;
import de.zonlykroks.chemistry.block.thermal.HeatShuntBlockEntity;
import de.zonlykroks.chemistry.block.thermal.HeatSource;
import de.zonlykroks.chemistry.block.thermal.HeaterBlockEntity;
import de.zonlykroks.chemistry.chem.ChemistryData;
import de.zonlykroks.chemistry.chem.Compositions;
import de.zonlykroks.chemistry.chem.Substance;
import de.zonlykroks.chemistry.client.network.ClientSync;
import de.zonlykroks.chemistry.client.screen.AcceleratorScreen;
import de.zonlykroks.chemistry.client.screen.AirSeparatorScreen;
import de.zonlykroks.chemistry.client.screen.BatteryScreen;
import de.zonlykroks.chemistry.client.screen.CondenserScreen;
import de.zonlykroks.chemistry.client.screen.GasTurbineScreen;
import de.zonlykroks.chemistry.client.screen.ItemProcessorScreen;
import de.zonlykroks.chemistry.client.screen.NuclearReactorScreen;
import de.zonlykroks.chemistry.client.screen.ReactorScreen;
import de.zonlykroks.chemistry.client.screen.SetpointScreen;
import de.zonlykroks.chemistry.client.screen.SingleTankScreen;
import de.zonlykroks.chemistry.client.screen.VoidScreen;
import de.zonlykroks.chemistry.config.ChemistryConfig;
import de.zonlykroks.chemistry.menu.machine.CrusherMenu;
import de.zonlykroks.chemistry.menu.machine.CryocoolerMenu;
import de.zonlykroks.chemistry.menu.machine.HeatShuntMenu;
import de.zonlykroks.chemistry.menu.machine.HeaterMenu;
import de.zonlykroks.chemistry.menu.machine.PressMenu;
import de.zonlykroks.chemistry.menu.machine.PressureGeneratorMenu;
import de.zonlykroks.chemistry.menu.machine.SingleTankMenu;
import de.zonlykroks.chemistry.menu.machine.VoidMenu;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;

import java.util.List;
import java.util.Locale;
import java.util.OptionalDouble;
import java.util.stream.Stream;

import net.minecraft.ChatFormatting;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;

public class ChemistryClient implements ClientModInitializer {
	private static final Material WATER_STILL = new Material(Identifier.withDefaultNamespace("block/water_still"));
	private static final Material WATER_FLOW = new Material(Identifier.withDefaultNamespace("block/water_flow"));

	@Override
	public void onInitializeClient() {
		ClientSync.register();
		ItemTooltipCallback.EVENT.register(ChemistryClient::appendComposition);
		screen(ChemistryRegistry.get().machines().reactor().menu(), ReactorScreen::new);
		screen(ChemistryRegistry.get().machines().pressureReactor().menu(), ReactorScreen::new);
		screen(ChemistryRegistry.get().machines().electrolyzer().menu(), ReactorScreen::new);
		screen(ChemistryRegistry.get().machines().oreSeparator().menu(), ReactorScreen::new);
		screen(ChemistryRegistry.get().machines().distillationColumn().menu(), ReactorScreen::new);
		screen(ChemistryRegistry.get().machines().gasTurbine().menu(), GasTurbineScreen::new);
		screen(ChemistryRegistry.get().machines().battery().menu(), BatteryScreen::new);
		ChemistryClient.<HeaterMenu, SetpointScreen<HeaterMenu>>screen(ChemistryRegistry.get().machines().heater().menu(),
			(menu, inventory, title) -> new SetpointScreen<>(menu, inventory, title, "K", HeatSource.AMBIENT_KELVIN, HeaterBlockEntity.MAX_TARGET, 0xFFE0401C));
		ChemistryClient.<CryocoolerMenu, SetpointScreen<CryocoolerMenu>>screen(ChemistryRegistry.get().machines().cryocooler().menu(),
			(menu, inventory, title) -> new SetpointScreen<>(menu, inventory, title, "K", CryocoolerBlockEntity.MIN_TARGET, CryocoolerBlockEntity.MAX_TARGET, 0xFF4AB8E8));
		ChemistryClient.<HeatShuntMenu, SetpointScreen<HeatShuntMenu>>screen(ChemistryRegistry.get().machines().heatShunt().menu(),
			(menu, inventory, title) -> new SetpointScreen<>(menu, inventory, title, "K", HeatSource.AMBIENT_KELVIN, HeatShuntBlockEntity.MAX_THRESHOLD, 0xFFE08A2C));
		ChemistryClient.<VoidMenu, VoidScreen>screen(ChemistryRegistry.get().machines().gasVent().menu(), VoidScreen::new);
		ChemistryClient.<VoidMenu, VoidScreen>screen(ChemistryRegistry.get().machines().itemVoid().menu(), VoidScreen::new);
		ChemistryClient.<PressureGeneratorMenu, SetpointScreen<PressureGeneratorMenu>>screen(ChemistryRegistry.get().machines().pressureGenerator().menu(),
			(menu, inventory, title) -> new SetpointScreen<>(menu, inventory, title, "bar", PressureGeneratorBlockEntity.MIN_TARGET_BAR, PressureGeneratorBlockEntity.MAX_TARGET_BAR, 0xFF5AA0E0));
		screen(ChemistryRegistry.get().machines().particleAccelerator().menu(), AcceleratorScreen::new);
		screen(ChemistryRegistry.get().machines().isotopeSeparator().menu(), ReactorScreen::new);
		screen(ChemistryRegistry.get().machines().decayChamber().menu(), ReactorScreen::new);
		ChemistryClient.<SingleTankMenu, SingleTankScreen>screen(ChemistryRegistry.get().machines().waterPump().menu(),
			(menu, inventory, title) -> new SingleTankScreen(menu, inventory, title, "Needs water beside it"));
		screen(ChemistryRegistry.get().machines().condenser().menu(), CondenserScreen::new);
		ChemistryClient.<SingleTankMenu, SingleTankScreen>screen(ChemistryRegistry.get().machines().fluidTank().menu(),
			(menu, inventory, title) -> new SingleTankScreen(menu, inventory, title, "Middle-click tank to void"));
		screen(ChemistryRegistry.get().machines().nuclearReactor().menu(), NuclearReactorScreen::new);
		screen(ChemistryRegistry.get().machines().airSeparator().menu(), AirSeparatorScreen::new);
		ChemistryClient.<CrusherMenu, ItemProcessorScreen<CrusherMenu>>screen(ChemistryRegistry.get().machines().crusher().menu(),
			(menu, inventory, title) -> new ItemProcessorScreen<>(menu, inventory, title, ChemistryConfig.get().machines.crusherTicks, 0xFF9A9AA8, "Ore", "Dust"));
		ChemistryClient.<PressMenu, ItemProcessorScreen<PressMenu>>screen(ChemistryRegistry.get().machines().press().menu(),
			(menu, inventory, title) -> new ItemProcessorScreen<>(menu, inventory, title, ChemistryConfig.get().machines.pressTicks, 0xFFC8B48C, "Ingot", "Plate"));
		ChemistryData data = ChemistryData.get();
		ChemistryRegistry.get().materials().fluids().forEach((id, set) -> {
			int color = data.require(id).argb();
			FluidRenderingRegistry.register(
				set.fluid(),
				new FluidModel.Unbaked(WATER_STILL, WATER_FLOW, null, BlockTintSources.constant(color))
			);
		});
	}

	// formula, plus molar mass if we can work it out
	private static void appendComposition(ItemStack stack, Item.TooltipContext context, TooltipFlag flag, List<Component> lines) {
		ChemistryConfig.Tooltips settings = ChemistryConfig.local().tooltips;
		if (!settings.showFormulas || settings.onlyWithAdvancedTooltips && !flag.isAdvanced()) {
			return;
		}
		Compositions.of(stack.getItem()).ifPresent(formula -> {
			MutableComponent line = Component.literal(Compositions.display(formula)).withStyle(ChatFormatting.DARK_AQUA);
			if (settings.showMolarMass) {
				molarMass(formula).ifPresent(mass -> line.append(Component.literal(
					String.format(Locale.ROOT, "  %.2f g/mol", mass)).withStyle(ChatFormatting.DARK_GRAY)));
			}
			lines.add(line);
		});
	}

	// mixtures have no single molar mass
	private static OptionalDouble molarMass(String formula) {
		ChemistryData data = ChemistryData.get();
		List<Substance> matches = Stream.<Substance>concat(data.elements().stream(), data.compounds().stream())
			.filter(substance -> substance.formula().equals(formula))
			.limit(2)
			.toList();
		return matches.size() == 1 ? data.molarMass(matches.getFirst()) : OptionalDouble.empty();
	}

	private static <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void screen(MenuType<? extends M> type, MenuScreens.ScreenConstructor<M, U> constructor) {
		Registry.register(BuiltInClientRegistries.MENU_SCREEN, BuiltInRegistries.MENU.getKey(type), constructor);
	}
}
