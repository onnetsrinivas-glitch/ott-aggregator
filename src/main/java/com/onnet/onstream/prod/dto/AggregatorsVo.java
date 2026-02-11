package com.onnet.onstream.prod.dto;

import java.util.List;

import org.springframework.data.mongodb.core.mapping.DBRef;

import com.onnet.onstream.prod.sanitize.model.ProviderInfo;

public class AggregatorsVo {

	@DBRef
	public ProviderInfo aggregatorInfo;
	public List<ProvidersVo> providers;

	public ProviderInfo getAggregatorInfo() {
		return aggregatorInfo;
	}

	public void setAggregatorInfo(ProviderInfo aggregatorInfo) {
		this.aggregatorInfo = aggregatorInfo;
	}

	public List<ProvidersVo> getProviders() {
		return providers;
	}

	public void setProviders(List<ProvidersVo> providers) {
		this.providers = providers;
	}

}
