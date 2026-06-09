package com.wafferha;


import com.wafferha.Model.Admin;
import com.wafferha.Repository.AdminRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.AutoConfigureDataJpa;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;
@ExtendWith(SpringExtension.class)
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class AdminRepositoryTest {

    @Autowired
    AdminRepository adminRepository;

    Admin admin;

    @BeforeEach
    void setUp() {

        admin = new Admin(null, "Walaa", "walaa@gmail.com"
        );

        admin = adminRepository.save(admin);
    }

    @Test
    public void findByNameTest() {

        Admin foundAdmin = adminRepository.findByName("Walaa");

        Assertions.assertThat(foundAdmin).isEqualTo(admin);
    }
}