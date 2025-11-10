package com.francisco.userapi.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.francisco.userapi.config.JwtService;
import com.francisco.userapi.model.User;
import com.francisco.userapi.repository.UserRepository;

@SpringBootTest(classes = {com.francisco.userapi.UserApiApplication.class, com.francisco.userapi.config.TestConfig.class})
@AutoConfigureMockMvc
@ActiveProfiles("test")
@org.springframework.kafka.test.context.EmbeddedKafka(partitions = 1, topics = {"user-events"})
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String token;

    @BeforeEach
    void setUp() {
        User admin = userRepository.findByEmail("admin@example.com")
                .orElseGet(() -> {
                    User newAdmin = new User();
                    newAdmin.setName("Admin");
                    newAdmin.setEmail("admin@example.com");
                    newAdmin.setPassword(passwordEncoder.encode("admin123"));
                    newAdmin.setRole("ADMIN");
                    return userRepository.save(newAdmin);
                });
        token = jwtService.generateToken(java.util.Collections.emptyMap(), admin.getEmail());
    }

    @Test
    public void testGetCurrentUser_WithValidToken() throws Exception {
        mockMvc.perform(get("/api/users/me")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("admin@example.com"))
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andExpect(jsonPath("$.name").value("Admin"));
    }

    @Test
    public void testGetCurrentUser_WithoutToken() throws Exception {
        mockMvc.perform(get("/api/users/me")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }
}
