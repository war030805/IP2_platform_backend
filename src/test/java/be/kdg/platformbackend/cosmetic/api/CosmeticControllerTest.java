package be.kdg.platformbackend.cosmetic.api;

import be.kdg.platformbackend.cosmetic.application.CosmeticService;
import be.kdg.platformbackend.user.domain.UserId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CosmeticControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CosmeticService cosmeticService;

    @Test
    void getAllCosmetics_ShouldReturnList() throws Exception {
        // Arrange
        given(cosmeticService.getAllCosmetics()).willReturn(List.of());

        // Act & Assert
        mockMvc.perform(get("/api/cosmetics")
                        .with(jwt()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void purchaseCosmetic_ShouldReturnOk() throws Exception {
        // Arrange
        UUID cosmeticId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        // Act & Assert
        mockMvc.perform(post("/api/cosmetics/{cosmeticId}/purchase", cosmeticId)
                        .with(jwt().jwt(builder -> builder.subject(userId.toString())))) // Simuleer JWT token
                .andExpect(status().isOk());

        verify(cosmeticService).purchaseCosmeticItem(any(UserId.class), eq(cosmeticId));
    }

    @Test
    void equipCosmeticItem_ShouldReturnOk() throws Exception {
        // Arrange
        UUID cosmeticId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        // Act & Assert
        mockMvc.perform(patch("/api/cosmetics/{cosmeticId}/equip", cosmeticId)
                        .with(jwt().jwt(builder -> builder.subject(userId.toString()))))
                .andExpect(status().isOk());

        verify(cosmeticService).equipCosmeticItem(any(UserId.class), eq(cosmeticId));
    }

    @Test
    void getEquippedCosmetics_ShouldReturnList() throws Exception {
        // Arrange
        UUID userId = UUID.randomUUID();
        given(cosmeticService.getEquippedItemsByUserId(userId)).willReturn(List.of());

        // Act & Assert
        mockMvc.perform(get("/api/cosmetics/users/{userId}/equipped", userId)
                        .with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        verify(cosmeticService).getEquippedItemsByUserId(userId);
    }
}