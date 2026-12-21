package de.zonlykroks.chemistry.client.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;

final class ScreenPainter {
	static final int TEXT = 0xFF404040;

	private static final int PANEL = 0xFFC6C6C6;
	private static final int HIGHLIGHT = 0xFFFFFFFF;
	private static final int SHADOW = 0xFF555555;
	private static final int BLACK = 0xFF000000;
	static final int SLOT_FILL = 0xFF8B8B8B;
	static final int SLOT_DARK_FRAME = 0xFF373737;
	static final int INPUT_COLOR = 0xFF7FA8E0;
	static final int OUTPUT_COLOR = 0xFFE0A070;
	private static final int SLOT_DARK = 0xFF373737;

	private ScreenPainter() {
	}

	static void panel(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
		graphics.fill(x, y, x + width, y + height, BLACK);
		graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, PANEL);
		graphics.fill(x + 1, y + 1, x + width - 2, y + 3, HIGHLIGHT);
		graphics.fill(x + 1, y + 1, x + 3, y + height - 2, HIGHLIGHT);
		graphics.fill(x + 3, y + height - 3, x + width - 1, y + height - 1, SHADOW);
		graphics.fill(x + width - 3, y + 3, x + width - 1, y + height - 1, SHADOW);
		graphics.fill(x + 3, y + 3, x + width - 3, y + height - 3, PANEL);
	}

	static void slot(GuiGraphicsExtractor graphics, int slotX, int slotY) {
		slot(graphics, slotX, slotY, SLOT_FILL);
	}

	static void slot(GuiGraphicsExtractor graphics, int slotX, int slotY, int fill) {
		graphics.fill(slotX - 1, slotY - 1, slotX + 17, slotY + 17, SLOT_DARK);
		graphics.fill(slotX, slotY, slotX + 17, slotY + 17, HIGHLIGHT);
		graphics.fill(slotX, slotY, slotX + 16, slotY + 16, fill);
	}

	static void bar(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int fillWidth, int color) {
		graphics.fill(x, y, x + width, y + height, SLOT_DARK);
		if (fillWidth > 0) {
			graphics.fill(x + 1, y + 1, x + 1 + Math.min(fillWidth, width - 2), y + height - 1, color);
		}
	}

	static void tank(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int filledHeight, int color, int frame) {
		graphics.fill(x - 1, y - 1, x + width + 1, y + height + 1, frame);
		graphics.fill(x, y, x + width, y + height, 0xFF1C1C1C);
		if (filledHeight > 0) {
			graphics.fill(x, y + height - filledHeight, x + width, y + height, color);
		}
	}
}
