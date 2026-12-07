package com.cricketiq.repository;

import com.cricketiq.entity.CoachTenure;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface CoachTenureRepository extends JpaRepository<CoachTenure, Long> {

    List<CoachTenure> findByTeamIgnoreCase(String team);

    @Query("""
        SELECT c FROM CoachTenure c
        WHERE LOWER(c.team) = LOWER(:team)
          AND (UPPER(c.format) = UPPER(:format) OR c.format = 'ALL')
          AND c.startDate <= :matchDate
          AND (c.endDate IS NULL OR c.endDate >= :matchDate)
        ORDER BY CASE WHEN UPPER(c.format) = UPPER(:format) THEN 0 ELSE 1 END,
                 c.startDate DESC
    """)
    List<CoachTenure> findActiveCoaches(
            @Param("team") String team,
            @Param("format") String format,
            @Param("matchDate") LocalDate matchDate
    );
}