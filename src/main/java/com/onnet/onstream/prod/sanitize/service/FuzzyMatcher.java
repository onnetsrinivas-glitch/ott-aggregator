package com.onnet.onstream.prod.sanitize.service;

import org.springframework.stereotype.Component;

@Component
public class FuzzyMatcher {

	private static final double THRESHOLD = 0.85;

	public boolean isProbableMatch(String a, String b) {
		if (a == null || b == null)
			return false;

		double score = similarity(normalize(a), normalize(b));
		return score >= THRESHOLD;
	}

	private String normalize(String s) {
		return s.toLowerCase().replaceAll("[^a-z0-9 ]", "").trim();
	}

	private double similarity(String s1, String s2) {
		int maxLen = Math.max(s1.length(), s2.length());
		if (maxLen == 0)
			return 1.0;

		return (maxLen - levenshtein(s1, s2)) / (double) maxLen;
	}

	private int levenshtein(String s1, String s2) {
		int[] costs = new int[s2.length() + 1];
		for (int j = 0; j < costs.length; j++)
			costs[j] = j;

		for (int i = 1; i <= s1.length(); i++) {
			costs[0] = i;
			int nw = i - 1;
			for (int j = 1; j <= s2.length(); j++) {
				int cj = Math.min(1 + Math.min(costs[j], costs[j - 1]),
						s1.charAt(i - 1) == s2.charAt(j - 1) ? nw : nw + 1);
				nw = costs[j];
				costs[j] = cj;
			}
		}
		return costs[s2.length()];
	}
}
