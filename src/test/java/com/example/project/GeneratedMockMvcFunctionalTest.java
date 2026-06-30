import com.example.project.model.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class GeneratedSeleniumFunctionalTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void testGetAllUsers() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/user/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    public void testGetUser() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/user/get")
                .param("email", "test@example.com")
                .param("password", "password123"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    public void testGetProfile() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/user/profile")
                .param("email", "test@example.com"))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testAddUser() throws Exception {
        User user = new User();
        user.setFirstname("John");
        user.setLastname("Doe");
        user.setEmail("test@example.com");
        user.setPassword("password123");
        user.setDob(LocalDate.of(1990, 1, 1));
        user.setPhone("1234567890");
        user.setAddress("123 Main St");

        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/user/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User registered successfully"));
    }

    @Test
    public void testAddUserWithExistingEmail() throws Exception {
        User user = new User();
        user.setFirstname("John");
        user.setLastname("Doe");
        user.setEmail("test@example.com");
        user.setPassword("password123");
        user.setDob(LocalDate.of(1990, 1, 1));
        user.setPhone("1234567890");
        user.setAddress("123 Main St");

        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/user/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User registered successfully"));

        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/user/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isConflict());
    }

    @Test
    public void testUpdateUser() throws Exception {
        User user = new User();
        user.setFirstname("John");
        user.setLastname("Doe");
        user.setEmail("test@example.com");
        user.setPassword("password123");
        user.setDob(LocalDate.of(1990, 1, 1));
        user.setPhone("1234567890");
        user.setAddress("123 Main St");

        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/user/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User registered successfully"));

        User updatedUser = new User();
        updatedUser.setFirstname("Jane");
        updatedUser.setLastname("Doe");
        updatedUser.setDob(LocalDate.of(1991, 1, 1));
        updatedUser.setPhone("0987654321");
        updatedUser.setAddress("456 Elm St");

        mockMvc.perform(MockMvcRequestBuilders.put("/api/v1/user/update")
                .param("email", "test@example.com")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User updated successfully"));
    }

    @Test
    public void testUpdateNonExistingUser() throws Exception {
        User updatedUser = new User();
        updatedUser.setFirstname("Jane");
        updatedUser.setLastname("Doe");
        updatedUser.setDob(LocalDate.of(1991, 1, 1));
        updatedUser.setPhone("0987654321");
        updatedUser.setAddress("456 Elm St");

        mockMvc.perform(MockMvcRequestBuilders.put("/api/v1/user/update")
                .param("email", "test@example.com")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedUser)))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testDeleteUser() throws Exception {
        User user = new User();
        user.setFirstname("John");
        user.setLastname("Doe");
        user.setEmail("test@example.com");
        user.setPassword("password123");
        user.setDob(LocalDate.of(1990, 1, 1));
        user.setPhone("1234567890");
        user.setAddress("123 Main St");

        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/user/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User registered successfully"));

        mockMvc.perform(MockMvcRequestBuilders.delete("/api/v1/user/delete")
                .param("email", "test@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User deleted successfully"));
    }

    @Test
    public void testDeleteNonExistingUser() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.delete("/api/v1/user/delete")
                .param("email", "test@example.com"))
                .andExpect(status().isNotFound());
    }
}