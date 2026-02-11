package com.onnet.onstream.prod.sanitize.assets;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class SourceAssets {

	public String sourceContentId;
	public String sourceName;
	public String imgprefix;
	public String sourceId;
	public Map<String, List<ImageAsset>> images;
	public Map<String, List<VideoAsset>> videos;
	public LocalDateTime lastSyncedAt;

	public String getSourceContentId() {
		return sourceContentId;
	}

	public void setSourceContentId(String sourceContentId) {
		this.sourceContentId = sourceContentId;
	}

	public String getSourceName() {
		return sourceName;
	}

	public void setSourceName(String sourceName) {
		this.sourceName = sourceName;
	}

	public String getImgprefix() {
		return imgprefix;
	}

	public void setImgprefix(String imgprefix) {
		this.imgprefix = imgprefix;
	}

	public String getSourceId() {
		return sourceId;
	}

	public void setSourceId(String sourceId) {
		this.sourceId = sourceId;
	}

	public Map<String, List<ImageAsset>> getImages() {
		return images;
	}

	public void setImages(Map<String, List<ImageAsset>> images) {
		this.images = images;
	}

	public Map<String, List<VideoAsset>> getVideos() {
		return videos;
	}

	public void setVideos(Map<String, List<VideoAsset>> videos) {
		this.videos = videos;
	}

	public LocalDateTime getLastSyncedAt() {
		return lastSyncedAt;
	}

	public void setLastSyncedAt(LocalDateTime lastSyncedAt) {
		this.lastSyncedAt = lastSyncedAt;
	}

}
