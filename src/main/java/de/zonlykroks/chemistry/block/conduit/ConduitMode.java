package de.zonlykroks.chemistry.block.conduit;

import net.minecraft.util.StringRepresentable;

public enum ConduitMode implements StringRepresentable {
	DISABLED,
	CONNECT,
	EXTRACT,
	INSERT;

	public ConduitMode next() {
		return values()[(ordinal() + 1) % values().length];
	}

	public String label() {
		return name().charAt(0) + name().substring(1).toLowerCase(java.util.Locale.ROOT);
	}

	@Override
	public String getSerializedName() {
		return name().toLowerCase(java.util.Locale.ROOT);
	}
}
