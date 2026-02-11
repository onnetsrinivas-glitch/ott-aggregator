package com.onnet.onstream.prod.sanitize.assets;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import com.onnet.onstream.prod.dto.DescVo;

public class PersonMore {

	public List<DescVo> biography;
	public List<DescVo> names;
	public Map<String, String> externalIds;
	public List<SourceAssets> assets;
	public String knownForDepartment;
	public Double popularity;
	public String placeOfBirth;
	public LocalDate dob;

	public List<DescVo> getBiography() {
		return biography;
	}

	public void setBiography(List<DescVo> biography) {
		this.biography = biography;
	}

	public List<DescVo> getNames() {
		return names;
	}

	public void setNames(List<DescVo> names) {
		this.names = names;
	}

	public Map<String, String> getExternalIds() {
		return externalIds;
	}

	public void setExternalIds(Map<String, String> externalIds) {
		this.externalIds = externalIds;
	}

	public List<SourceAssets> getAssets() {
		return assets;
	}

	public void setAssets(List<SourceAssets> assets) {
		this.assets = assets;
	}

	public String getKnownForDepartment() {
		return knownForDepartment;
	}

	public void setKnownForDepartment(String knownForDepartment) {
		this.knownForDepartment = knownForDepartment;
	}

	public Double getPopularity() {
		return popularity;
	}

	public void setPopularity(Double popularity) {
		this.popularity = popularity;
	}

	public String getPlaceOfBirth() {
		return placeOfBirth;
	}

	public void setPlaceOfBirth(String placeOfBirth) {
		this.placeOfBirth = placeOfBirth;
	}

	public LocalDate getDob() {
		return dob;
	}

	public void setDob(LocalDate dob) {
		this.dob = dob;
	}

}
