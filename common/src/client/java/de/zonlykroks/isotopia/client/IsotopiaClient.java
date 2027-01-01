package de.zonlykroks.isotopia.client;

import de.zonlykroks.isotopia.Isotopia;
import de.zonlykroks.isotopia.block.pressure.PressureGeneratorBlockEntity;
import de.zonlykroks.isotopia.block.thermal.CryocoolerBlockEntity;
import de.zonlykroks.isotopia.block.thermal.HeatShuntBlockEntity;
import de.zonlykroks.isotopia.block.thermal.HeatSource;
import de.zonlykroks.isotopia.block.thermal.HeaterBlockEntity;
import de.zonlykroks.isotopia.chem.IsotopiaData;
import de.zonlykroks.isotopia.chem.Compositions;
import de.zonlykroks.isotopia.chem.Substance;
import de.zonlykroks.isotopia.client.screen.AcceleratorScreen;
import de.zonlykroks.isotopia.client.screen.AirSeparatorScreen;
import de.zonlykroks.isotopia.client.screen.BatteryScreen;
import de.zonlykroks.isotopia.client.screen.CondenserScreen;
import de.zonlykroks.isotopia.client.screen.GasTurbineScreen;
import de.zonlykroks.isotopia.client.screen.ItemProcessorScreen;
import de.zonlykroks.isotopia.client.screen.NuclearReactorScreen;
import de.zonlykroks.isotopia.client.screen.ReactorScreen;
import de.zonlykroks.isotopia.client.screen.SetpointScreen;
import de.zonlykroks.isotopia.client.screen.SingleTankScreen;
import de.zonlykroks.isotopia.client.screen.VoidScreen;
import de.zonlykroks.isotopia.config.IsotopiaConfig;
import de.zonlykroks.isotopia.menu.machine.CrusherMenu;
import de.zonlykroks.isotopia.menu.machine.CryocoolerMenu;
import de.zonlykroks.isotopia.menu.machine.HeatShuntMenu;
import de.zonlykroks.isotopia.menu.machine.HeaterMenu;
import de.zonlykroks.isotopia.menu.machine.PressMenu;
import de.zonlykroks.isotopia.menu.machine.PressureGeneratorMenu;
import de.zonlykroks.isotopia.menu.machine.SingleTankMenu;
import de.zonlykroks.isotopia.menu.machine.VoidMenu;
import de.zonlykroks.isotopia.registry.IsotopiaRegistry;
import de.zonlykroks.kroklib.client.ConfigScreen;
import de.zonlykroks.kroklib.client.ConfigScreens;

import java.util.List;
import java.util.Locale;
import java.util.OptionalDouble;
import java.util.function.BiConsumer;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.material.Fluid;

public final class IsotopiaClient {
	private static final Component CONFIG_NOTE = Component.literal("Applies when you join a world or run /reload. Servers use their own settings, except for tooltips.");

	private static final Material WATER_STILL = new Material(Identifier.withDefaultNamespace("block/water_still"));
	private static final Material WATER_FLOW = new Material(Identifier.withDefaultNamespace("block/water_flow"));

	private IsotopiaClient() {
	}

	public static void registerConfigScreen() {
		ConfigScreens.register(Isotopia.MOD_ID, parent -> new ConfigScreen<>(parent, Isotopia.MOD_ID, Component.literal("Isotopia Settings"), CONFIG_NOTE,
			IsotopiaConfig.file(), IsotopiaConfig.local(), IsotopiaConfig::saveLocal));
	}

	public static void registerScreens() {
		screen(IsotopiaRegistry.get().machines().reactor().menu(), ReactorScreen::new);
		screen(IsotopiaRegistry.get().machines().pressureReactor().menu(), ReactorScreen::new);
		screen(IsotopiaRegistry.get().machines().electrolyzer().menu(), ReactorScreen::new);
		screen(IsotopiaRegistry.get().machines().oreSeparator().menu(), ReactorScreen::new);
		screen(IsotopiaRegistry.get().machines().distillationColumn().menu(), ReactorScreen::new);
		screen(IsotopiaRegistry.get().machines().gasTurbine().menu(), GasTurbineScreen::new);
		screen(IsotopiaRegistry.get().machines().battery().menu(), BatteryScreen::new);
		IsotopiaClient.<HeaterMenu, SetpointScreen<HeaterMenu>>screen(IsotopiaRegistry.get().machines().heater().menu(),
			(menu, inventory, title) -> new SetpointScreen<>(menu, inventory, title, "K", HeatSource.AMBIENT_KELVIN, HeaterBlockEntity.MAX_TARGET, 0xFFE0401C));
		IsotopiaClient.<CryocoolerMenu, SetpointScreen<CryocoolerMenu>>screen(IsotopiaRegistry.get().machines().cryocooler().menu(),
			(menu, inventory, title) -> new SetpointScreen<>(menu, inventory, title, "K", CryocoolerBlockEntity.MIN_TARGET, CryocoolerBlockEntity.MAX_TARGET, 0xFF4AB8E8));
		IsotopiaClient.<HeatShuntMenu, SetpointScreen<HeatShuntMenu>>screen(IsotopiaRegistry.get().machines().heatShunt().menu(),
			(menu, inventory, title) -> new SetpointScreen<>(menu, inventory, title, "K", HeatSource.AMBIENT_KELVIN, HeatShuntBlockEntity.MAX_THRESHOLD, 0xFFE08A2C));
		IsotopiaClient.<VoidMenu, VoidScreen>screen(IsotopiaRegistry.get().machines().gasVent().menu(), VoidScreen::new);
		IsotopiaClient.<VoidMenu, VoidScreen>screen(IsotopiaRegistry.get().machines().itemVoid().menu(), VoidScreen::new);
		IsotopiaClient.<PressureGeneratorMenu, SetpointScreen<PressureGeneratorMenu>>screen(IsotopiaRegistry.get().machines().pressureGenerator().menu(),
			(menu, inventory, title) -> new SetpointScreen<>(menu, inventory, title, "bar", PressureGeneratorBlockEntity.MIN_TARGET_BAR, PressureGeneratorBlockEntity.MAX_TARGET_BAR, 0xFF5AA0E0));
		screen(IsotopiaRegistry.get().machines().particleAccelerator().menu(), AcceleratorScreen::new);
		screen(IsotopiaRegistry.get().machines().isotopeSeparator().menu(), ReactorScreen::new);
		screen(IsotopiaRegistry.get().machines().decayChamber().menu(), ReactorScreen::new);
		IsotopiaClient.<SingleTankMenu, SingleTankScreen>screen(IsotopiaRegistry.get().machines().waterPump().menu(),
			(menu, inventory, title) -> new SingleTankScreen(menu, inventory, title, "Needs water beside it"));
		screen(IsotopiaRegistry.get().machines().condenser().menu(), CondenserScreen::new);
		IsotopiaClient.<SingleTankMenu, SingleTankScreen>screen(IsotopiaRegistry.get().machines().fluidTank().menu(),
			(menu, inventory, title) -> new SingleTankScreen(menu, inventory, title, "Middle-click tank to void"));
		screen(IsotopiaRegistry.get().machines().nuclearReactor().menu(), NuclearReactorScreen::new);
		screen(IsotopiaRegistry.get().machines().airSeparator().menu(), AirSeparatorScreen::new);
		IsotopiaClient.<CrusherMenu, ItemProcessorScreen<CrusherMenu>>screen(IsotopiaRegistry.get().machines().crusher().menu(),
			(menu, inventory, title) -> new ItemProcessorScreen<>(menu, inventory, title, IsotopiaConfig.get().machines.crusherTicks, 0xFF9A9AA8, "Ore", "Dust"));
		IsotopiaClient.<PressMenu, ItemProcessorScreen<PressMenu>>screen(IsotopiaRegistry.get().machines().press().menu(),
			(menu, inventory, title) -> new ItemProcessorScreen<>(menu, inventory, title, IsotopiaConfig.get().machines.pressTicks, 0xFFC8B48C, "Ingot", "Plate"));
	}

	public static void registerFluidModels(BiConsumer<Fluid, FluidModel.Unbaked> output) {
		IsotopiaData data = IsotopiaData.get();
		IsotopiaRegistry.get().materials().fluids().forEach((id, set) -> output.accept(
			set.fluid(),
			new FluidModel.Unbaked(WATER_STILL, WATER_FLOW, null, BlockTintSources.constant(data.require(id).argb()))
		));
	}

	// formula, plus molar mass if we can work it out
	public static void appendComposition(ItemStack stack, TooltipFlag flag, List<Component> lines) {
		IsotopiaConfig.Tooltips settings = IsotopiaConfig.local().tooltips;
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
		IsotopiaData data = IsotopiaData.get();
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
