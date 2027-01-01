package de.zonlykroks.isotopia.client.screen;

import de.zonlykroks.isotopia.chem.IsotopiaData;
import de.zonlykroks.isotopia.chem.Substance;
import de.zonlykroks.isotopia.menu.TankSource;
import de.zonlykroks.isotopia.registry.IsotopiaRegistry;
import de.zonlykroks.kroklib.client.ContainerPainter;

import java.util.Optional;
import java.util.function.IntUnaryOperator;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;

final class TankPanel {
	private static final int CAPACITY_MB = 16000;

	private final int x;
	private final int y;
	private final int stride;
	private final int width;
	private final int height;
	private final int count;

	TankPanel(int x, int y, int stride, int width, int height, int count) {
		this.x = x;
		this.y = y;
		this.stride = stride;
		this.width = width;
		this.height = height;
		this.count = count;
	}

	void draw(GuiGraphicsExtractor graphics, int left, int top, TankSource source, IntUnaryOperator frameColor) {
		for (int tank = 0; tank < count; tank++) {
			int milliBuckets = source.tankMilliBuckets(tank);
			int filled = milliBuckets > 0 ? Math.max(1, milliBuckets * height / CAPACITY_MB) : 0;
			int color = substance(source, tank).map(Substance::argb).orElse(0xFF888888);
			ContainerPainter.tank(graphics, left + x + tank * stride, top + y, width, height, filled, color, frameColor.applyAsInt(tank));
		}
	}

	int hoveredTank(double mouseX, double mouseY, int left, int top) {
		return hovered((int) mouseX - left, (int) mouseY - top);
	}

	Optional<Component> tooltip(TankSource source, int mouseX, int mouseY, int left, int top) {
		int tank = hoveredTank(mouseX, mouseY, left, top);
		if (tank < 0) {
			return Optional.empty();
		}
		int milliBuckets = source.tankMilliBuckets(tank);
		String text = milliBuckets <= 0 ? "Empty" : substance(source, tank).map(Substance::displayName).orElse("Unknown") + ": " + milliBuckets + " mB";
		return Optional.of(Component.literal(text));
	}

	private int hovered(int relativeMouseX, int relativeMouseY) {
		int offsetX = relativeMouseX - x;
		int offsetY = relativeMouseY - y;
		if (offsetX < 0 || offsetY < 0 || offsetY >= height) {
			return -1;
		}
		int tank = offsetX / stride;
		return offsetX % stride < width && tank < count ? tank : -1;
	}

	private static Optional<Substance> substance(TankSource source, int tank) {
		return IsotopiaRegistry.get()
			.materials()
			.substanceOf(BuiltInRegistries.FLUID.byId(source.tankFluidId(tank)))
			.map(IsotopiaData.get()::require);
	}
}
