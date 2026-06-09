package com.wafferha;

import com.wafferha.Model.League;
import com.wafferha.Model.User;
import com.wafferha.Repository.LeagueRepository;
import com.wafferha.Repository.UserRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDateTime;
import java.util.List;


@ExtendWith(SpringExtension.class)
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class UserRepositoryTest {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LeagueRepository leagueRepository;

    User user, user1;
    League league;
    List<User> users;
    @BeforeEach
    void setUp() {

        league = new League(
                null,
                "INCOME",
                "BRONZE",
                "Bronze League",
                null
        );

        league = leagueRepository.save(league);

        user = new User(null, "Walaa", "058363", "alwala@ush",
                1,LocalDateTime.now(), 13000, true,
                true,
                true,
                "",
                league
        );

        user1 = new User(
                null, "Ahmad", "053434", "ahmad@gmail.com",
                2, LocalDateTime.now(), 6000, true,
                true,
                true,
                "",
                league
        );

        user = userRepository.save(user);
        user1 = userRepository.save(user1);
    }

    @Test
    public void findUserByIdTest() {
        User foundUser = userRepository.findUserById(user.getId());
        Assertions.assertThat(foundUser).isEqualTo(user);
    }


    @Test
    public void findByLeagueIdTest() {
        users = userRepository.findByLeague_Id(league.getId());
        Assertions.assertThat(users).hasSize(2);
        Assertions.assertThat(users.get(0).getLeague().getId()).isEqualTo(league.getId());
    }



}
