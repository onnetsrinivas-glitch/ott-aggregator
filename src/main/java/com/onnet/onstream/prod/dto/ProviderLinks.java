package com.onnet.onstream.prod.dto;

public class ProviderLinks {

	public String androidLink;
	public String deeplink;
	public String iosLink;
	public String patchLink;
	public String playbackUrl;
	public String webLink;

	public ProviderLinks() {
		super();
	}

	public ProviderLinks(String androidLink, String deeplink, String iosLink, String patchLink, String playbackUrl,
			String webLink) {
		super();
		this.androidLink = androidLink;
		this.deeplink = deeplink;
		this.iosLink = iosLink;
		this.patchLink = patchLink;
		this.playbackUrl = playbackUrl;
		this.webLink = webLink;
	}

	public String getAndroidLink() {
		return androidLink;
	}

	public void setAndroidLink(String androidLink) {
		this.androidLink = androidLink;
	}

	public String getDeeplink() {
		return deeplink;
	}

	public void setDeeplink(String deeplink) {
		this.deeplink = deeplink;
	}

	public String getIosLink() {
		return iosLink;
	}

	public void setIosLink(String iosLink) {
		this.iosLink = iosLink;
	}

	public String getPatchLink() {
		return patchLink;
	}

	public void setPatchLink(String patchLink) {
		this.patchLink = patchLink;
	}

	public String getPlaybackUrl() {
		return playbackUrl;
	}

	public void setPlaybackUrl(String playbackUrl) {
		this.playbackUrl = playbackUrl;
	}

	public String getWebLink() {
		return webLink;
	}

	public void setWebLink(String webLink) {
		this.webLink = webLink;
	}

}
