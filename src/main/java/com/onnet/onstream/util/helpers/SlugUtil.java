package com.onnet.onstream.util.helpers;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

public class SlugUtil {

	private static final Pattern NONLATIN = Pattern.compile("[^\\w-]");
	private static final Pattern WHITESPACE = Pattern.compile("[\\s]");
	private static final Pattern EDGES_DASHES = Pattern.compile("(^-|-$)");
	private static final Pattern MULTIPLE_DASHES = Pattern.compile("-+");

	public static String getSlug(String input) {
		if (input == null) {
			throw new IllegalArgumentException("Input cannot be null");
		}
		String normalized = Normalizer.normalize(input, Normalizer.Form.NFD);
		normalized = normalized.replaceAll("[\\p{InCombiningDiacriticalMarks}]", "");
		normalized = WHITESPACE.matcher(normalized).replaceAll("-");
		normalized = NONLATIN.matcher(normalized).replaceAll("");
		normalized = normalized.toLowerCase(Locale.ENGLISH);
		normalized = MULTIPLE_DASHES.matcher(normalized).replaceAll("-");
		normalized = EDGES_DASHES.matcher(normalized).replaceAll("");
		return normalized;
	}
}
