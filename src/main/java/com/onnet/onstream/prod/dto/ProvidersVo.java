package com.onnet.onstream.prod.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import com.onnet.onstream.prod.sanitize.model.AudioInfo;
import com.onnet.onstream.prod.sanitize.model.ProviderInfo;
import com.onnet.onstream.prod.sanitize.model.VideoInfo;

@Document(collection = "prodContentProviderInfo")
public class ProvidersVo {

	@Id
	public String id;
	@DBRef
	public ProviderInfo providerInfo;
	public String onId;
	public String contentId;
	public Boolean free;
	public Boolean rent;
	public Boolean buy;
	public List<String> audioLangs;
	public List<String> ccLangs;
	public Boolean promoted;
	@DBRef
	public List<AudioInfo> audioTech;
	@DBRef
	public List<VideoInfo> videoTech;
	@DBRef
	public List<VideoInfo> videoType;
	public List<SubtitleInfo> ccInfo;
	public List<String> freeCountries;
	public List<String> blockedCountries;
	public Boolean original;
	public Boolean advertising;
	public LocalDate ending;
	public ProviderLinks links;
	public LocalDateTime createdAt;
	public LocalDateTime updatedAt;
	public Boolean deleted;

}
