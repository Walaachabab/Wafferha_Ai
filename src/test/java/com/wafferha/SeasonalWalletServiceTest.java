package com.wafferha;


import com.wafferha.DTO.Out.SeasonalPointsLedgerOutDTO;
import com.wafferha.DTO.Out.SeasonalWalletOutDTO;
import com.wafferha.Model.SeasonalPointsLedger;
import com.wafferha.Model.SeasonalWallet;
import com.wafferha.Repository.SeasonalPointsLedgerRepository;
import com.wafferha.Repository.SeasonalWalletRepository;
import com.wafferha.Service.SeasonalWalletService;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class SeasonalWalletServiceTest {

    @InjectMocks
    SeasonalWalletService seasonalWalletService;

    @Mock
    SeasonalWalletRepository seasonalWalletRepository;

    @Mock
    SeasonalPointsLedgerRepository seasonalPointsLedgerRepository;

    SeasonalWallet wallet;
    SeasonalPointsLedger ledger;

    @BeforeEach
    void setUp() {

        wallet = new SeasonalWallet(
                1,
                1,
                1,
                100,
                150,
                50,
                0, LocalDateTime.now().plusMonths(1),
                "ACTIVE",
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        ledger = new SeasonalPointsLedger(
                1,
                1,
                1,
                1,
                100,
                "Challenge Reward",
                10,
                LocalDateTime.now()
        );
    }

    @Test
    public void getAllTest() {

        when(seasonalWalletRepository.findAll())
                .thenReturn(List.of(wallet));

        List<SeasonalWalletOutDTO> result =
                seasonalWalletService.getAll();

        Assertions.assertThat(result).hasSize(1);
        verify(seasonalWalletRepository, times(1)).findAll();;

    }
    @Test
    public void getByIdTest() {

        when(seasonalWalletRepository.findById(wallet.getId()))
                .thenReturn(Optional.of(wallet));

        SeasonalWalletOutDTO result =
                seasonalWalletService.getById(wallet.getId());

        Assertions.assertThat(result.getId())
                .isEqualTo(wallet.getId());

        verify(seasonalWalletRepository, times(1))
                .findById(wallet.getId());
    }

    @Test
    public void getByUserTest() {

        when(seasonalWalletRepository.findByUserId(wallet.getUserId()))
                .thenReturn(List.of(wallet));

        List<SeasonalWalletOutDTO> result =
                seasonalWalletService.getByUser(wallet.getUserId());

        Assertions.assertThat(result).hasSize(1);

        verify(seasonalWalletRepository, times(1))
                .findByUserId(wallet.getUserId());
    }

    @Test
    public void getAllLedgerTest() {

        when(seasonalPointsLedgerRepository.findAll())
                .thenReturn(List.of(ledger));

        List<SeasonalPointsLedgerOutDTO> result =
                seasonalWalletService.getAllLedger();

        Assertions.assertThat(result).hasSize(1);

        verify(seasonalPointsLedgerRepository, times(1))
                .findAll();
    }

    @Test
    public void getLedgerByIdTest() {

        when(seasonalPointsLedgerRepository.findById(ledger.getId()))
                .thenReturn(Optional.of(ledger));

        SeasonalPointsLedgerOutDTO result =
                seasonalWalletService.getLedgerById(ledger.getId());

        Assertions.assertThat(result.getId())
                .isEqualTo(ledger.getId());

        verify(seasonalPointsLedgerRepository, times(1))
                .findById(ledger.getId());
    }
}