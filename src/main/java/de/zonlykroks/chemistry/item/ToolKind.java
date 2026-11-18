package de.zonlykroks.chemistry.item;

import java.util.Locale;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

public enum ToolKind {
	PICKAXE("Pickaxe"),
	AXE("Axe"),
	SHOVEL("Shovel"),
	HOE("Hoe"),
	SWORD("Sword");

	private final String label;

	ToolKind(String label) {
		this.label = label;
	}

	public String label() {
		return label;
	}

	public String path() {
		return name().toLowerCase(Locale.ROOT);
	}

	public Item.Properties apply(Item.Properties properties, ToolMaterial material) {
		return switch (this) {
			case PICKAXE -> properties.pickaxe(material, 1.0F, -2.8F);
			case AXE -> properties.axe(material, 6.0F, -3.1F);
			case SHOVEL -> properties.shovel(material, 1.5F, -3.0F);
			case HOE -> properties.hoe(material, -2.0F, -1.0F);
			case SWORD -> properties.sword(material, 3.0F, -2.4F);
		};
	}
}
