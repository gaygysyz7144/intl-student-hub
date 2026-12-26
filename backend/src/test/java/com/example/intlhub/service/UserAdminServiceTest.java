package com.example.intlhub.service;

import com.example.intlhub.dto.UserResponse;
import com.example.intlhub.entity.User;
import com.example.intlhub.exception.ApiException;
import com.example.intlhub.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// AI-assisted: unit tests for UserAdminService (admin only, user must exist)
class UserAdminServiceTest {

    private UserMapper userMapper;
    private UserAdminService service;

    @BeforeEach
    void setUp() {
        userMapper = Mockito.mock(UserMapper.class);
        service = new UserAdminService(userMapper);
    }

    private User user(boolean senior) {
        User user = new User();
        user.setId(7L);
        user.setUsername("anna");
        user.setRole("USER");
        user.setIsSenior(senior);
        return user;
    }

    @Test
    void adminCanMarkAUserAsSenior() {
        Mockito.when(userMapper.findById(7L)).thenReturn(user(true));

        UserResponse response = service.setSenior(7L, true, "ADMIN");

        Mockito.verify(userMapper).updateSenior(7L, true);
        assertTrue(response.isSenior());
    }

    @Test
    void adminCanRemoveTheSeniorFlag() {
        Mockito.when(userMapper.findById(7L)).thenReturn(user(false));

        service.setSenior(7L, false, "ADMIN");

        Mockito.verify(userMapper).updateSenior(7L, false);
    }

    @Test
    void normalUserIsRejected() {
        ApiException ex = assertThrows(ApiException.class, () -> service.setSenior(7L, true, "USER"));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
        Mockito.verifyNoInteractions(userMapper);
    }

    @Test
    void missingUserReturnsNotFound() {
        Mockito.when(userMapper.findById(99L)).thenReturn(null);

        ApiException ex = assertThrows(ApiException.class, () -> service.setSenior(99L, true, "ADMIN"));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
        Mockito.verify(userMapper, Mockito.never()).updateSenior(Mockito.anyLong(), Mockito.anyBoolean());
    }
}
