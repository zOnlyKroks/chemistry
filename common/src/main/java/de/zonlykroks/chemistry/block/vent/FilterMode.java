package de.zonlykroks.chemistry.block.vent;

public enum FilterMode {
	ALL("Void everything"),
	ONLY_FILTER("Void only the filter"),
	EXCEPT_FILTER("Void all except filter");

	private final String label;

	FilterMode(String label) {
		this.label = label;
	}

	public String label() {
		return label;
	}

	public FilterMode next() {
		return values()[(ordinal() + 1) % values().length];
	}

	public boolean admits(boolean filterSet, boolean matchesFilter) {
		return switch (this) {
			case ALL -> true;
			case ONLY_FILTER -> filterSet && matchesFilter;
			case EXCEPT_FILTER -> !(filterSet && matchesFilter);
		};
	}
}
