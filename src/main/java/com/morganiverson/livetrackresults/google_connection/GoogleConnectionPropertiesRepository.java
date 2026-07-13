package com.morganiverson.livetrackresults.google_connection;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
//https://www.baeldung.com/spring-boot-data-sql-and-schema-sql
public interface GoogleConnectionPropertiesRepository extends CrudRepository<GoogleConnectionProperties, String> {
}
