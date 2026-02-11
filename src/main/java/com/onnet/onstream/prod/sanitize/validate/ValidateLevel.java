package com.onnet.onstream.prod.sanitize.validate;

import java.util.List;

import org.springframework.stereotype.Component;

import com.onnet.onstream.prod.dto.ContentAssets;
import com.onnet.onstream.prod.dto.ContributorVo;
import com.onnet.onstream.prod.dto.DescVo;
import com.onnet.onstream.prod.dto.MoreInfoVo;
import com.onnet.onstream.prod.sanitize.model.Root;

@Component
public class ValidateLevel {
	private static final int MIN_REQUIRED_CAST = 1;
	private static final int MIN_REQUIRED_DIRECTORS = 1;
	private static final int MIN_REQUIRED_BACKDROPS = 1;

	/**
	 * Validates if the Root object meets Level 1 requirements.
	 * 
	 * @param data Root object containing metadata to validate.
	 * @return true if all validations pass, false otherwise.
	 */

	public Boolean validateLevel1(Root data) {
		if (data == null) {
			return false;
		}

		// Level 1 fields:
		// id, onId, title, desc, contentType, categoryType, year, genre
		// cast (1-5), director (1), contentAssets (poster, backdrop, banner)
		// providers, aggregators, ageRating, ageLimit, adultContent, comingSoon
		return hasValidBasicInfo(data) && hasValidContributors(data) && hasValidAgeRatings(data)
				&& hasValidAssets(data.contentAssets);
	}

	/**
	 * Validates if the Root object meets Level 2 requirements.
	 * 
	 * @param data Root object containing metadata to validate.
	 * @return true if validation passes, false otherwise.
	 */
	public Boolean validateLevel2(Root data) {
		if (data == null) {
			return false;
		}

		// Level 2 fields (in addition to Level 1):
		// alternativeTitle, primaryLanguage, releaseDateStr, releaseDate
		// advisoryTags, longDesc, shortDesc, country
		// contentAssets (logo, backdrops[2+], trailer)
		// duration, imdbScore, cast (all), director (all)
		return hasValidMetadataLevel2(data) && verifyAssets(data.contentAssets)
				&& hasValidAlternativeTitles(data.alternativeTitle)
				&& hasValidDescriptions(data.longDesc, data.shortDesc) && data.country != null
				&& !data.country.isEmpty();
	}

	/**
	 * Validates if the Root object meets Level 3 requirements.
	 * 
	 * @param data Root object containing metadata to validate.
	 * @return true if validation passes, false otherwise.
	 */
	public Boolean validateLevel3(Root data) {
		if (data == null) {
			return false;
		}

		// Level 3 fields (in addition to Level 2):
		// searchTags, tagLines, crew, studio, networks
		// moreInfo (awards, budget, gross, trivia, videos)
		// rottenScore, onMetaScore, removedContent
		return hasValidMetadataLevel3(data) && hasValidMoreInfo(data.moreInfo) && hasValidTagLines(data.tagLines)
				&& hasValidSearchTags(data.searchTags) && hasValidCrew(data.crew) && data.studio != null
				&& !data.studio.isEmpty() && data.networks != null && !data.networks.isEmpty()
				&& data.onMetaScore != null && data.onMetaScore > 0.0;
	}

	// Backend use fields (not part of level validation):
	// level, isActive, seasons, seasonCount, firstUpdated, lastUpdated
	// titles (not assigned to any level in documentation)

	private boolean hasValidBasicInfo(Root data) {
		return data.title != null && !data.title.isEmpty() && data.originalTitle != null
				&& !data.originalTitle.isEmpty() && data.desc != null && !data.desc.isEmpty()
				&& data.contentType != null && data.categoryType != null && !data.categoryType.isEmpty()
				&& data.year != null && data.genre != null && !data.genre.isEmpty() && data.comingSoon != null;
	}

	private boolean hasValidContributors(Root data) {
		return verifyContributors(data.cast, MIN_REQUIRED_CAST)
				|| verifyContributors(data.director, MIN_REQUIRED_DIRECTORS);
	}

	private boolean hasValidAgeRatings(Root data) {
		return data.ageLimit != null && data.ageRating != null && !data.ageRating.isEmpty()
				&& data.adultContent != null;
	}

	private boolean hasValidAssets(ContentAssets assets) {
		if (assets == null) {
			return false;
		}
		return assets.poster != null && !assets.poster.isEmpty()
				&& ((assets.backdrop != null && !assets.backdrop.isEmpty())
						|| (assets.banner != null && !assets.banner.isEmpty()));
	}

	private boolean verifyContributors(List<ContributorVo> contributors, int minRequired) {
		if (contributors == null || contributors.isEmpty()) {
			return false;
		}

		int validCount = 0;
		for (ContributorVo contributor : contributors) {
			if (isValidContributor(contributor)) {
				validCount++;
				if (validCount >= minRequired) {
					return true;
				}
			}
		}
		return false;
	}

	private boolean isValidContributor(ContributorVo contributor) {
		return contributor != null && (contributor.getName() != null && !contributor.getName().isEmpty());
	}

	private boolean hasValidMetadataLevel2(Root data) {
		return data.primaryLanguage != null && !data.primaryLanguage.isEmpty() && data.duration != null
				&& data.duration > 0 && data.imdbScore != null && data.imdbScore > 0.0
				&& (data.releaseDate != null || (data.releaseDateStr != null && !data.releaseDateStr.isEmpty()));
	}

	private boolean verifyAssets(ContentAssets data) {
		if (data == null) {
			return false;
		}

		return data.logo != null && !data.logo.isEmpty() && data.backdrops != null && !data.backdrops.isEmpty()
				&& data.backdrops.size() >= MIN_REQUIRED_BACKDROPS;
	}

	private boolean hasValidAlternativeTitles(List<String> alternativeTitles) {
		return alternativeTitles != null && !alternativeTitles.isEmpty();
	}

	private boolean hasValidDescriptions(List<DescVo> longDesc, List<DescVo> shortDesc) {
		return (longDesc != null && !longDesc.isEmpty()) || (shortDesc != null && !shortDesc.isEmpty());
	}

	private boolean hasValidMetadataLevel3(Root data) {
		return data.country != null && !data.country.isEmpty() && data.releaseDate != null
				&& ((data.tagLines != null && !data.tagLines.isEmpty())
						|| (data.advisoryTags != null && !data.advisoryTags.isEmpty()))
				&& data.duration != null && data.duration > 0;
	}

	private boolean hasValidMoreInfo(MoreInfoVo data) {
		if (data == null) {
			return false;
		}

		return ((data.budget != null && data.budget > 0.0) || (data.gross != null && data.gross > 0.0))
				&& ((data.awards != null && !data.awards.isEmpty()) || (data.trivia != null && !data.trivia.isEmpty()))
				&& data.videos != null && !data.videos.isEmpty();
	}

	private boolean hasValidTagLines(List<DescVo> tagLines) {
		return tagLines != null && !tagLines.isEmpty();
	}

	private boolean hasValidSearchTags(List<String> searchTags) {
		return searchTags != null && !searchTags.isEmpty();
	}

	private boolean hasValidCrew(List<ContributorVo> crew) {
		return crew != null && !crew.isEmpty() && crew.stream().allMatch(this::isValidContributor);
	}

	public Boolean isActive(Root root) {
		if (root.contentAssets == null) {
			return false;
		}

		boolean hasPoster = root.contentAssets.poster != null && !root.contentAssets.poster.isEmpty();
		boolean hasBannerOrBackdrop = (root.contentAssets.banner != null && !root.contentAssets.banner.isEmpty())
				|| (root.contentAssets.backdrop != null && !root.contentAssets.backdrop.isEmpty());

		return hasPoster && hasBannerOrBackdrop;
	}

	public Integer getLevel(Root root) {
		return validateLevel1(root) ? validateLevel2(root) ? validateLevel3(root) ? 3 : 2 : 1 : 0;
	}
}