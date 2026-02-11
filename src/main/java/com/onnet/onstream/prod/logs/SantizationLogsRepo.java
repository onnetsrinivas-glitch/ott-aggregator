package com.onnet.onstream.prod.logs;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface SantizationLogsRepo extends MongoRepository<SantizationLogs, String> {

	@Query("{ 'onDate': { $gte: ?0, $lte: ?1 } }")
	List<SantizationLogs> findByOnDate(LocalDate startDate, LocalDate endDate);

	SantizationLogs findByProviderIdAndContentTypeAndOnDate(String providerId, String type, LocalDate today);

}
