package com.wafferha;

import com.wafferha.DTO.In.LeagueInDTO;
import com.wafferha.DTO.Out.LeagueOutDTO;
import com.wafferha.Model.League;
import com.wafferha.Model.User;
import com.wafferha.Repository.LeagueRepository;
import com.wafferha.Repository.UserRepository;
import com.wafferha.Service.LeagueService;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class LeagueServiceTest {

    @InjectMocks
    LeagueService leagueService;

    @Mock
    LeagueRepository leagueRepository;

    @Mock
    UserRepository userRepository;

    League league;
    User user;
    LeagueInDTO leagueInDTO;

    @BeforeEach
    void setUp() {
        league = new League(1, "incomeBand", "9-15k", "Division 3", null);

        user = new User(
                1,
                "Walaa",
                "058363",
                "walaa@gmail.com",
                1,
                LocalDateTime.now(),
                13000,
                true,
                true,
                true,
                "VERIFIED",
                null
        );

        leagueInDTO = new LeagueInDTO(
                "incomeBand",
                "9-15k"
        );
    }

    @Test
    public void getAllLeaguesTest() {
        when(leagueRepository.findAll()).thenReturn(List.of(league));

        List<LeagueOutDTO> result = leagueService.getAllLeagues();

        Assertions.assertThat(result).hasSize(1);
        Assertions.assertThat(result.get(0).getName()).isEqualTo("Division 3");

        verify(leagueRepository, times(1)).findAll();
    }

    @Test
    public void addLeagueTest() {
        leagueService.addLeague(leagueInDTO);

        verify(leagueRepository, times(1)).save(any(League.class));
    }

    @Test
    public void assignLeagueTest() {
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(leagueRepository.findByName("9-15k")).thenReturn(league);
        when(userRepository.save(user)).thenReturn(user);

        LeagueOutDTO result = leagueService.assignLeague(user.getId());

        Assertions.assertThat(result.getName()).isEqualTo("Division 3");
        Assertions.assertThat(user.getLeague()).isEqualTo(league);

        verify(userRepository, times(1)).findById(user.getId());
        verify(leagueRepository, times(1)).findByName("9-15k");
        verify(userRepository, times(1)).save(user);
    }

    @Test
    public void displayNameForBandTest() {
        String result = LeagueService.displayNameForBand("9-15k");

        Assertions.assertThat(result).isEqualTo("Division 3");
    }
}