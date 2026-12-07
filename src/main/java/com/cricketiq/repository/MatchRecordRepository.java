package com.cricketiq.repository;

import com.cricketiq.entity.MatchRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MatchRecordRepository extends JpaRepository<MatchRecord, Long> {

    boolean existsByCricsheetMatchId(String cricsheetMatchId);

    Optional<MatchRecord> findByCricsheetMatchId(String cricsheetMatchId);
}