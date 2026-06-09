package com.wafferha;

import com.wafferha.DTO.In.UserInDTO;
import com.wafferha.DTO.Out.UserOutDTO;
import com.wafferha.Model.League;
import com.wafferha.Model.User;
import com.wafferha.Repository.LeagueRepository;
import com.wafferha.Repository.UserRepository;
import com.wafferha.Service.BehaviorService;
import com.wafferha.Service.LeagueService;
import com.wafferha.Service.UserService;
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

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @InjectMocks
    UserService userService;

    @Mock
    UserRepository userRepository;

    @Mock
    LeagueRepository leagueRepository;

    @Mock
    LeagueService leagueService;

    @Mock
    BehaviorService behaviorService;

    User user;
    User user1;
    League league;
    UserInDTO userInDTO;

    @BeforeEach
    void setUp() {
        league = new League(1, "INCOME", "BRONZE", "Bronze League", null);

        user = new User(1, "Walaa", "058363", "walaa@gmail.com", 1, LocalDateTime.now(), 13000,
                true, true,
                true, "VERIFIED",
                league
        );

        user1 = new User(2, "Ahmad", "053434", "ahmad@gmail.com", 2, LocalDateTime.now(),
                6000, false, true,
                true,
                "NEW", league
        );

        userInDTO = new UserInDTO("Sara", "055555", "sara@gmail.com", 5, 9000,
                true,
                "NEW",
                null
        );
    }

    @Test
    public void createTest() {
        User savedUser = new User(
                3, userInDTO.getName(), userInDTO.getPhoneNumber(), userInDTO.getEmail(), userInDTO.getPaydayDay(), LocalDateTime.now(),
                userInDTO.getMonthlyIncome(),
                userInDTO.isCompetitiveOptIn(),
                false,
                false,
                userInDTO.getIntegrityStatus(),
                null
        );

        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        UserOutDTO result = userService.create(userInDTO);
        Assertions.assertThat(result.getName()).isEqualTo(userInDTO.getName());
        Assertions.assertThat(result.getMonthlyIncome()).isEqualTo(userInDTO.getMonthlyIncome());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    public void setCompetitiveOptInTest() {
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);
        UserOutDTO result = userService.setCompetitiveOptIn(user.getId(), false);
        Assertions.assertThat(result.isCompetitiveOptIn()).isFalse();
        verify(userRepository, times(1)).findById(user.getId());
        verify(userRepository, times(1)).save(user);
    }

    @Test
    public void getAllTest() {
        when(userRepository.findAll()).thenReturn(List.of(user, user1));
        List<UserOutDTO> users = userService.getAll();
        Assertions.assertThat(users).hasSize(2);
        Assertions.assertThat(users.get(0).getName()).isEqualTo(user.getName());
        verify(userRepository, times(1)).findAll();
    }

    @Test
    public void getByIdTest() {
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        UserOutDTO result = userService.getById(user.getId());
        Assertions.assertThat(result.getId()).isEqualTo(user.getId());
        Assertions.assertThat(result.getName()).isEqualTo(user.getName());
        verify(userRepository, times(1)).findById(user.getId());
    }

    @Test
    public void getByLeagueTest() {
        when(userRepository.findByLeague_Id(league.getId())).thenReturn(List.of(user, user1));
        List<UserOutDTO> users = userService.getByLeague(league.getId());
        Assertions.assertThat(users).hasSize(2);
        Assertions.assertThat(users.get(0).getLeagueId()).isEqualTo(league.getId());
        verify(userRepository, times(1)).findByLeague_Id(league.getId());
    }
}