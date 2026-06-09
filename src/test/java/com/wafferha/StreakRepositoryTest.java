package com.wafferha;

import com.wafferha.Model.Streak;
import com.wafferha.Repository.StreakRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@ExtendWith(SpringExtension.class)
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class StreakRepositoryTest {

    @Autowired
    StreakRepository streakRepository;

    Streak streak1;
    Streak streak2;

    @BeforeEach
    void setUp() {

        streak1 = new Streak(null, 1, "DAILY", 5, 10, LocalDate.now(),
                2
        );

        streak2 = new Streak(null, 1, "WEEKLY", 3, 7, LocalDate.now(),
                1
        );

        streak1 = streakRepository.save(streak1);
        streak2 = streakRepository.save(streak2);
    }

    @Test
    public void findByUserIdTest() {

        List<Streak> streaks = streakRepository.findByUserId(1);

        Assertions.assertThat(streaks).hasSize(2);
    }

    @Test
    public void findByUserIdAndTypeTest() {

        Optional<Streak> streak = streakRepository.findByUserIdAndType(1, "DAILY");

        Assertions.assertThat(streak).isPresent();
        Assertions.assertThat(streak.get().getType()).isEqualTo("DAILY");
    }
}