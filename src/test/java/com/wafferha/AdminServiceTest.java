package com.wafferha;




import com.wafferha.Api.ApiException;
import com.wafferha.Model.Admin;
import com.wafferha.Repository.AdminRepository;
import com.wafferha.Service.AdminService;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AdminServiceTest {

    @InjectMocks
    AdminService adminService;

    @Mock
    AdminRepository adminRepository;

    Admin admin;
    Admin admin1;
    List<Admin> admins;

    @BeforeEach
    void setUp() {
        admin = new Admin(1, "Walaa", "walaa@gmail.com");
        admin1 = new Admin(2, "Ahmad", "ahmad@gmail.com");

        admins = List.of(admin, admin1);
    }

    @Test
    public void requireAdminSuccessTest() {
        when(adminRepository.existsById(admin.getId())).thenReturn(true);

        adminService.requireAdmin(admin.getId());

        verify(adminRepository, times(1)).existsById(admin.getId());
    }

    @Test
    public void requireAdminFailTest() {
        when(adminRepository.existsById(admin.getId())).thenReturn(false);

        Assertions.assertThatThrownBy(() -> adminService.requireAdmin(admin.getId()))
                .isInstanceOf(ApiException.class);

        verify(adminRepository, times(1)).existsById(admin.getId());
    }

    @Test
    public void getAllAdminsTest() {
        when(adminRepository.findAll()).thenReturn(admins);

        List<Admin> result = adminService.getAllAdmins();

        Assertions.assertThat(result).hasSize(admins.size());

        verify(adminRepository, times(1)).findAll();
    }
}