package com.kata.bookstore.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.kata.bookstore.configuration.SecurityConfig;
import com.kata.bookstore.dto.LoginRequest;
import com.kata.bookstore.dto.RegisterRequest;
import com.kata.bookstore.dto.UserDto;
import com.kata.bookstore.entity.User;
import com.kata.bookstore.exception.GlobalExceptionHandler;
import com.kata.bookstore.mapper.UserDtoMapper;
import com.kata.bookstore.security.CustomUserDetails;
import com.kata.bookstore.security.CustomUserDetailsService;
import com.kata.bookstore.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebMvcTest(AuthController.class)
@Import({ SecurityConfig.class, GlobalExceptionHandler.class })
class AuthControllerTest {

    private static final String USER_EMAIL = "gaurav@example.com";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private UserDtoMapper userDtoMapper;

    
    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    private User userEntity;
    private CustomUserDetails userDetails;

    @BeforeEach
    void setUp() {
        userEntity = User.create("Gaurav", USER_EMAIL, "encoded-password");
        userDetails = new CustomUserDetails(userEntity);
    }

    @Test
    void registerShouldReturnCreated() throws Exception {
        RegisterRequest request = new RegisterRequest("Gaurav", USER_EMAIL, "Password123");

        mockMvc.perform(post("/api/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Gaurav",
                                  "email": "gaurav@example.com",
                                  "password": "Password123"
                                }
                                """))
                .andExpect(status().isCreated());

        verify(authService).register(request);
    }


    @Test
    void loginShouldReturnOk() throws Exception {
        LoginRequest request = new LoginRequest(USER_EMAIL, "Password123");

        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "gaurav@example.com",
                                  "password": "Password123"
                                }
                                """))
                .andExpect(status().isOk());

        verify(authService).login(
                org.mockito.ArgumentMatchers.eq(request),
                any(HttpServletRequest.class),
                any(HttpServletResponse.class));
    }

    @Test
    void csrfShouldReturnCsrfTokenDetails() throws Exception {
        mockMvc.perform(get("/api/auth/csrf"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.headerName").value("X-CSRF-TOKEN"))
                .andExpect(jsonPath("$.parameterName").exists())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void getCurrentUserShouldReturnCurrentUserDto() throws Exception {
        UserDto userDto = new UserDto("Gaurav", USER_EMAIL);
        when(userDtoMapper.toUserDto(userEntity)).thenReturn(userDto);

        mockMvc.perform(get("/api/auth/me").with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Gaurav"))
                .andExpect(jsonPath("$.email").value(USER_EMAIL));

        verify(userDtoMapper).toUserDto(userEntity);
    }
}
