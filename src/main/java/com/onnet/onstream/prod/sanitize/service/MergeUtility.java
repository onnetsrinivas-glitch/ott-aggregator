package com.onnet.onstream.prod.sanitize.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.springframework.stereotype.Component;

import com.onnet.onstream.prod.sanitize.assets.ImageAsset;
import com.onnet.onstream.prod.sanitize.assets.SourceAssets;
import com.onnet.onstream.prod.sanitize.assets.VideoAsset;
import com.onnet.onstream.prod.sanitize.model.Root;

@Component
public class MergeUtility {

    public Root merge(Root existing, Root incoming) {
        mergeSourceAssets(existing, incoming);
        mergeMoreInfo(existing, incoming);
        return existing;
    }

    private void mergeSourceAssets(Root existing, Root incoming) {
        for (SourceAssets src : incoming.getAsstes()) {

            existing.getAsstes().stream()
                .filter(e -> e.getSourceName().equals(src.getSourceName()))
                .findFirst()
                .ifPresentOrElse(
                    e -> mergeProviderAssets(e, src),
                    () -> existing.getAsstes().add(src)
                );
        }
    }

    private void mergeProviderAssets(SourceAssets existing, SourceAssets incoming) {
        // Images
        incoming.getImages().forEach((type, list) ->
            existing.getImages()
                .merge(type, list, this::dedupImages)
        );
        // Videos
        incoming.getVideos().forEach((type, list) ->
            existing.getVideos()
                .merge(type, list, this::dedupVideos)
        );
    }

    private List<ImageAsset> dedupImages(
            List<ImageAsset> oldList,
            List<ImageAsset> newList) {

        Map<String, ImageAsset> map = new LinkedHashMap<>();
        Stream.concat(oldList.stream(), newList.stream())
            .forEach(a -> map.put(a.getSourceImageId(), a));

        return new ArrayList<>(map.values());
    }

    private List<VideoAsset> dedupVideos(
            List<VideoAsset> oldList,
            List<VideoAsset> newList) {

        Map<String, VideoAsset> map = new LinkedHashMap<>();
        Stream.concat(oldList.stream(), newList.stream())
            .forEach(v -> map.put(v.getSourceVideoId(), v));

        return new ArrayList<>(map.values());
    }

    private void mergeMoreInfo(Root existing, Root incoming) {
    	
    }
}
