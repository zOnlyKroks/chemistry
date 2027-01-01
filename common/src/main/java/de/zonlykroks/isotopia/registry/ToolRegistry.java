package de.zonlykroks.isotopia.registry;

import de.zonlykroks.isotopia.Isotopia;
import de.zonlykroks.isotopia.item.MortarItem;
import de.zonlykroks.isotopia.item.ToolKind;
import de.zonlykroks.isotopia.item.WrenchItem;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

public final class ToolRegistry {
	private final Map<String, Map<ToolKind, Item>> tools = new LinkedHashMap<>();
	private Item mortar;
	private Item wrench;
	private Item geiger;

	ToolRegistry() {
	}

	public static TagKey<Item> repairTag(String alloyId) {
		return TagKey.create(Registries.ITEM, Isotopia.id("repairs_" + alloyId + "_tools"));
	}

	public Map<String, Map<ToolKind, Item>> tools() {
		return tools;
	}

	public Item mortar() {
		return mortar;
	}

	public Item geiger() {
		return geiger;
	}

	public Item wrench() {
		return wrench;
	}

	void register() {
		mortar = IsotopiaRegistry.REGISTRAR.item("mortar", MortarItem::new, new Item.Properties().durability(64));
		wrench = IsotopiaRegistry.REGISTRAR.item("wrench", WrenchItem::new, new Item.Properties().stacksTo(1));
		geiger = IsotopiaRegistry.REGISTRAR.item("geiger_counter", Item::new, new Item.Properties().stacksTo(1));

		Map<String, ToolMaterial> materials = new LinkedHashMap<>();
		materials.put("bronze", material("bronze", 320, 6.5F, 2.0F, 12));
		materials.put("steel", material("steel", 750, 7.0F, 2.5F, 10));
		materials.put("stainless_steel", material("stainless_steel", 1100, 7.5F, 3.0F, 12));
		materials.forEach((alloy, material) -> {
			Map<ToolKind, Item> kinds = new EnumMap<>(ToolKind.class);
			for (ToolKind kind : ToolKind.values()) {
				kinds.put(kind, IsotopiaRegistry.REGISTRAR.item(alloy + "_" + kind.path(), Item::new, kind.apply(new Item.Properties(), material)));
			}
			tools.put(alloy, kinds);
		});
	}

	private static ToolMaterial material(String alloy, int durability, float speed, float attackBonus, int enchantability) {
		return new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, durability, speed, attackBonus, enchantability, repairTag(alloy));
	}
}
