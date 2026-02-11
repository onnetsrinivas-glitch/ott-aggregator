package com.onnet.onstream.prod.sanitize.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.onnet.onstream.prod.sanitize.model.Root;
import com.onnet.onstream.prod.sanitize.repo.RootRepo;

@Service
public class DedupService {

    private final RootRepo rootRepository;
    private final MergeUtility mergeUtility;
    private final FuzzyMatcher fuzzyMatcher;

    public Root ingest(Root incoming) {

        // 1️⃣ Strong match: External IDs
        Root byExternalId = findByExternalIds(incoming);
        if (byExternalId != null) {
            return mergeUtility.merge(byExternalId, incoming);
        }

        // 2️⃣ Provider + sourceContentId
        Root bySource = findBySource(incoming);
        if (bySource != null) {
            return mergeUtility.merge(bySource, incoming);
        }

        // 3️⃣ Fuzzy title match (WEAK → review)
        Root fuzzyMatch = findByFuzzyMatch(incoming);
        if (fuzzyMatch != null) {
            incoming.setMergeStatus(MergeStatus.DUPLICATE);
            incoming.setPrimaryContentId(fuzzyMatch.getId());
            return rootRepository.save(incoming);
        }

        // 4️⃣ No match → create new
        incoming.setMergeStatus(MergeStatus.PRIMARY);
        return rootRepository.save(incoming);
    }

    private Root findByExternalIds(Root incoming) {
        if (incoming.getMoreInfo() == null ||
            incoming.getMoreInfo().getExternalIds() == null) {
            return null;
        }

        String imdb = incoming.getMoreInfo().getExternalIds().getImdb();
        if (imdb != null) {
            return rootRepository.findByExternalIdsImdb(imdb).orElse(null);
        }
        return null;
    }

    private Root findBySource(Root incoming) {
        return incoming.getAsstes().stream()
            .findFirst()
            .flatMap(src ->
                rootRepository.findBySourceAssets(
                    src.getSourceName(),
                    src.getSourceContentId()
                )
            ).orElse(null);
    }

    private Root findByFuzzyMatch(Root incoming) {
        List<Root> candidates =
            rootRepository.findByYearAndContentType(
                incoming.getYear(),
                incoming.getContentType()
            );

        return candidates.stream()
            .filter(r -> fuzzyMatcher.isProbableMatch(
                incoming.getTitle(),
                r.getTitle()
            ))
            .findFirst()
            .orElse(null);
    }
}
