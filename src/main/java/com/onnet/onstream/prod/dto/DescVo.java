package com.onnet.onstream.prod.dto;

public class DescVo {

	public String value;
	public String lang;

	public DescVo(String value, String lang) {
		super();
		this.value = value;
		this.lang = lang;
	}

	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}

	public String getLang() {
		return lang;
	}

	public void setLang(String lang) {
		this.lang = lang;
	}

}
