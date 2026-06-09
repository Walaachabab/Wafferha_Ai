package com.wafferha;

import com.wafferha.Model.Season;
import com.wafferha.Repository.SeasonRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDateTime;


@ExtendWith(SpringExtension.class)
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class SeasonRepositoryTest {

    @Autowired
    SeasonRepository seasonRepository;

    Season season;

    @BeforeEach
    void setUp() {
        season = new Season(
                null, "MONTHLY", "Ramadan Season", "Saving Challenge",
                2026, LocalDateTime.now(),
                LocalDateTime.now().plusMonths(1),
                LocalDateTime.now().plusMonths(2),
                "ACTIVE",
                null,
                null
        );

        season = seasonRepository.save(season);
    }

    @Test
    public void findSeasonByIdTest() {
        Season foundSeason = seasonRepository.findSeasonById(season.getId());

        Assertions.assertThat(foundSeason).isEqualTo(season);
    }
}
