package gym3.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import gym3.api.dto.*;
import gym3.api.exception.GlobalExceptionHandler;
import gym3.config.ServiceFactory;
import gym3.model.SignupDTO;
import gym3.model.domain.Admin;
import gym3.service.*;
import gym3.validator.EmailValidator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AuthApiController.class)
@Import(GlobalExceptionHandler.class)
class AuthApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @MockBean
    private UserProfileService userProfileService;

    @MockBean
    private EmailValidator emailValidator;

    @MockBean
    private ServiceFactory serviceFactory;

    @Test
    void loginReturnsProfileWhenCredentialsAreValid() throws Exception {
        when(authService.authenticate("admin@gym.com", "secret")).thenReturn(true);
        when(userProfileService.findProfile("admin@gym.com"))
                .thenReturn(Optional.of(new Admin("admin", "admin@gym.com")));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("admin@gym.com", "secret"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("admin"))
                .andExpect(jsonPath("$.email").value("admin@gym.com"));
    }

    @Test
    void loginReturnsUnauthorizedWhenCredentialsAreInvalid() throws Exception {
        when(authService.authenticate("admin@gym.com", "wrong")).thenReturn(false);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("admin@gym.com", "wrong"))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void signupCreatesAccountWhenEmailIsValid() throws Exception {
        when(emailValidator.isValid("new@gym.com")).thenReturn(true);
        when(authService.register(any(SignupDTO.class))).thenReturn(true);

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SignupRequest("newuser", "new@gym.com", "pass123"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Account created successfully."));
    }

    @Test
    void signupReturnsBadRequestWhenEmailIsInvalid() throws Exception {
        when(emailValidator.isValid("bad-email")).thenReturn(false);

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SignupRequest("newuser", "bad-email", "pass123"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid email address."));
    }

    @Test
    void getProfileReturnsNotFoundWhenMissing() throws Exception {
        when(userProfileService.findProfile("missing@gym.com")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/auth/profile").param("email", "missing@gym.com"))
                .andExpect(status().isNotFound());
    }
}
