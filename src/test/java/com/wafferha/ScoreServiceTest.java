package com.wafferha;

import com.wafferha.DTO.Out.ScoreOutDTO;
import com.wafferha.Model.Score;
import com.wafferha.Repository.*;
import com.wafferha.Service.ScoreService;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ScoreServiceTest {

    @InjectMocks
    ScoreService scoreService;

    @Mock
    ScoreRepository scoreRepository;

    @Mock
    UserRepository userRepository;

    @Mock
    BaselineIncomeRepository baselineIncomeRepository;

    @Mock
    IntegrityFlagRepository integrityFlagRepository;

    @Mock
    UserChallengeRepository userChallengeRepository;

    Score score1, score2;

    @BeforeEach
    void setUp() {
        score1 = new Score(
                1,
                1,
                "MONTHLY",
                new BigDecimal("0.1000"),
                new BigDecimal("0.2000"),
                new BigDecimal("0.5000"),
                new BigDecimal("50.0000"),
                new BigDecimal("80.00"),
                LocalDateTime.now().minusDays(2)
        );

        score2 = new Score(
                2,
                1,
                "MONTHLY",
                new BigDecimal("0.2000"),
                new BigDecimal("0.3000"),
                new BigDecimal("0.6000"),
                new BigDecimal("70.0000"),
                new BigDecimal("90.00"),
                LocalDateTime.now()
        );
    }

    @Test
    public void getAllTest() {
        when(scoreRepository.findAll()).thenReturn(List.of(score1, score2));

        List<ScoreOutDTO> result = scoreService.getAll();

        Assertions.assertThat(result).hasSize(2);

        verify(scoreRepository, times(1)).findAll();
    }

    @Test
    public void getByIdTest() {
        when(scoreRepository.findById(score1.getId())).thenReturn(Optional.of(score1));

        ScoreOutDTO result = scoreService.getById(score1.getId());

        Assertions.assertThat(result.getId()).isEqualTo(score1.getId());

        verify(scoreRepository, times(1)).findById(score1.getId());
    }

    @Test
    public void getByUserIdTest() {
        when(scoreRepository.findByUserId(1)).thenReturn(List.of(score1, score2));

        List<ScoreOutDTO> result = scoreService.getByUserId(1);

        Assertions.assertThat(result).hasSize(2);
        Assertions.assertThat(result.get(0).getUserId()).isEqualTo(1);

        verify(scoreRepository, times(1)).findByUserId(1);
    }

    @Test
    public void getLatestForUserTest() {
        when(scoreRepository.findByUserIdAndPeriodOrderByComputedAtDesc(1, "MONTHLY"))
                .thenReturn(List.of(score1, score2));

        ScoreOutDTO result = scoreService.getLatestForUser(1, "MONTHLY");

        Assertions.assertThat(result.getId()).isEqualTo(score2.getId());

        verify(scoreRepository, times(1))
                .findByUserIdAndPeriodOrderByComputedAtDesc(1, "MONTHLY");
    }
}