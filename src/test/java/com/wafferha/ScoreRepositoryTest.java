package com.wafferha;

import com.wafferha.Model.Score;
import com.wafferha.Repository.ScoreRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@ExtendWith(SpringExtension.class)
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class ScoreRepositoryTest {

    @Autowired
    ScoreRepository scoreRepository;

    Score score1, score2, score3;
    List<Score> scores;

    @BeforeEach
    void setUp() {
        score1 = new Score(null, 1, "MONTHLY", new BigDecimal("10.0"), new BigDecimal("20.0"),
                new BigDecimal("30.0"),
                new BigDecimal("60.0"),
                new BigDecimal("80.0"),
                LocalDateTime.now().minusDays(2));

        score2 = new Score(null, 1, "MONTHLY", new BigDecimal("15.0"), new BigDecimal("25.0"), new BigDecimal("35.0"),
                new BigDecimal("75.0"),
                new BigDecimal("85.0"),
                LocalDateTime.now());

        score3 = new Score(null, 2, "WEEKLY",
                new BigDecimal("5.0"),
                new BigDecimal("10.0"),
                new BigDecimal("15.0"),
                new BigDecimal("30.0"),
                new BigDecimal("50.0"),
                LocalDateTime.now());

        scoreRepository.save(score1);
        scoreRepository.save(score2);
        scoreRepository.save(score3);
    }

    @Test
    public void findByUserIdTest() {
        scores = scoreRepository.findByUserId(1);

        Assertions.assertThat(scores).hasSize(2);
        Assertions.assertThat(scores.get(0).getUserId()).isEqualTo(1);
    }

    @Test
    public void findByUserIdAndPeriodOrderByComputedAtDescTest() {
        scores = scoreRepository.findByUserIdAndPeriodOrderByComputedAtDesc(1, "MONTHLY");

        Assertions.assertThat(scores).hasSize(2);
        Assertions.assertThat(scores.get(0).getComputedAt())
                .isAfterOrEqualTo(scores.get(1).getComputedAt());
    }
}