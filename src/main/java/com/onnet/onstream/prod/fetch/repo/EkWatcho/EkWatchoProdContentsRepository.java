package com.onnet.onstream.prod.fetch.repo.EkWatcho;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.onnet.onstream.prod.fetch.model.EkWatchoProdContents;

@Repository
public interface EkWatchoProdContentsRepository
		extends MongoRepository<EkWatchoProdContents, String>, EkWatchoCustomRepository {

}
