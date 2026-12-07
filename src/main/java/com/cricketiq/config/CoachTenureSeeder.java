package com.cricketiq.config;

import com.cricketiq.entity.CoachTenure;
import com.cricketiq.repository.CoachTenureRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class CoachTenureSeeder implements CommandLineRunner {

    private final CoachTenureRepository coachTenureRepository;

    public CoachTenureSeeder(CoachTenureRepository coachTenureRepository) {
        this.coachTenureRepository = coachTenureRepository;
    }

    @Override
    public void run(String... args) {
        if (coachTenureRepository.count() > 0) {
            return;
        }

        List<CoachTenure> indiaCoaches = List.of(
                new CoachTenure("Gary Kirsten", "India", "ALL",
                        LocalDate.of(2008, 3, 1), LocalDate.of(2011, 4, 2)),
                new CoachTenure("Duncan Fletcher", "India", "ALL",
                        LocalDate.of(2011, 4, 27), LocalDate.of(2015, 3, 26)),
                new CoachTenure("Anil Kumble", "India", "ALL",
                        LocalDate.of(2016, 6, 23), LocalDate.of(2017, 6, 20)),
                new CoachTenure("Ravi Shastri", "India", "ALL",
                        LocalDate.of(2017, 7, 11), LocalDate.of(2021, 11, 8)),
                new CoachTenure("Rahul Dravid", "India", "ALL",
                        LocalDate.of(2021, 11, 17), LocalDate.of(2024, 6, 29)),
                new CoachTenure("Gautam Gambhir", "India", "ALL",
                        LocalDate.of(2024, 7, 10), null)
        );

        coachTenureRepository.saveAll(indiaCoaches);
        System.out.println("Seeded " + indiaCoaches.size() + " India head coach tenures.");
    }
}