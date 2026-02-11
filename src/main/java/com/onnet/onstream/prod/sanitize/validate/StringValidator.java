package com.onnet.onstream.prod.sanitize.validate;

import java.text.Normalizer;

import org.apache.commons.codec.language.Soundex;
import org.springframework.stereotype.Service;

@Service
public class StringValidator {

	public Boolean validate(String name, String name2) {
		if (name == null || name.isEmpty() || name2 == null || name2.isEmpty()) {
			return false;
		}

		String normalizedName1 = normalizeName(name);
		String normalizedName2 = normalizeName(name2);

		int trueConditions = 0;

		if (name.equalsIgnoreCase(name2)) {
			trueConditions++;
		}
		if (normalizedName1.equalsIgnoreCase(name2)) {
			trueConditions++;
		}
		if (normalizedName2.equalsIgnoreCase(name)) {
			trueConditions++;
		}
		if (areNamesPhoneticallySimilar(normalizedName1, normalizedName2)) {
			trueConditions++;
		}
		if (levenshteinDistance(normalizedName1, normalizedName2) <= 2) {
			trueConditions++;
		}

		return trueConditions >= 2;
	}

	private static String normalizeName(String name) {
		if (name.isEmpty()) {
			return "";
		}

		String normalized = Normalizer.normalize(name, Normalizer.Form.NFD);
		normalized = normalized.replaceAll("[Łł]", "L").replaceAll("[Đđ]", "D").replaceAll("[Øø]", "O")
				.replaceAll("[Ææ]", "AE").replaceAll("[Þþ]", "TH").replaceAll("[ß]", "SS").replaceAll("[Œœ]", "OE")
				.replaceAll("[\\p{M}]", "").replaceAll("[^\\p{L}\\s]", "").toLowerCase().trim()
				.replaceAll(".\\([a-z])", "$1").replaceAll("([a-z])\\.", "$1").replaceAll("\\s+", "");

		return normalized;
	}

	private static boolean areNamesPhoneticallySimilar(String name1, String name2) {
		Soundex soundex = new Soundex();
		return soundex.encode(name1).equals(soundex.encode(name2));
	}

	private static int levenshteinDistance(String s1, String s2) {
		int[][] dp = new int[s1.length() + 1][s2.length() + 1];

		for (int i = 0; i <= s1.length(); i++) {
			for (int j = 0; j <= s2.length(); j++) {
				if (i == 0) {
					dp[i][j] = j;
				} else if (j == 0) {
					dp[i][j] = i;
				} else {
					dp[i][j] = Math.min(Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
							dp[i - 1][j - 1] + (s1.charAt(i - 1) == s2.charAt(j - 1) ? 0 : 1));
				}
			}
		}

		return dp[s1.length()][s2.length()];
	}
}
