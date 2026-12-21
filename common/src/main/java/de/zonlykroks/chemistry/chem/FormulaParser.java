package de.zonlykroks.chemistry.chem;

import java.util.Map;
import java.util.TreeMap;

public final class FormulaParser {
	private final String formula;
	private int pos;

	private FormulaParser(String formula) {
		this.formula = formula;
	}

	public static Map<String, Integer> parse(String formula) {
		FormulaParser parser = new FormulaParser(formula);
		Map<String, Integer> result = parser.parseGroup();
		if (parser.pos != formula.length()) {
			throw parser.error("unexpected character");
		}
		return result;
	}

	private Map<String, Integer> parseGroup() {
		Map<String, Integer> atoms = new TreeMap<>();
		while (pos < formula.length() && formula.charAt(pos) != ')') {
			char c = formula.charAt(pos);
			if (c == '(') {
				pos++;
				Map<String, Integer> inner = parseGroup();
				if (pos >= formula.length() || formula.charAt(pos) != ')') {
					throw error("missing ')'");
				}
				pos++;
				int multiplier = parseCount();
				inner.forEach((symbol, count) -> atoms.merge(symbol, count * multiplier, Integer::sum));
			} else if (Character.isUpperCase(c)) {
				int start = pos++;
				while (pos < formula.length() && Character.isLowerCase(formula.charAt(pos))) {
					pos++;
				}
				atoms.merge(formula.substring(start, pos), parseCount(), Integer::sum);
			} else {
				throw error("unexpected character");
			}
		}
		return atoms;
	}

	private int parseCount() {
		int start = pos;
		while (pos < formula.length() && Character.isDigit(formula.charAt(pos))) {
			pos++;
		}
		return start == pos ? 1 : Integer.parseInt(formula.substring(start, pos));
	}

	private IllegalArgumentException error(String message) {
		return new IllegalArgumentException("Invalid formula '" + formula + "' at " + pos + ": " + message);
	}
}
