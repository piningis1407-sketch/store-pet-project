package com.iharshashkou.internetstore.controller.customDesign;

import com.iharshashkou.internetstore.DTO.customDesign.CustomDesignResponse;
import com.iharshashkou.internetstore.entity.User;
import com.iharshashkou.internetstore.entity.customDesignEntity.*;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CustomDesignControllerDeclineTest
        extends BaseCustomDesignControllerTest {

    @Test
    void declineDesign_authenticatedUser_returnsOk() throws Exception {

        CustomDesignResponse response = new CustomDesignResponse(
                5L,
                1L,
                "Столы",
                WoodType.OAK,
                DesignShape.RECTANGULAR,
                true,
                EpoxyColor.BLUE,
                DesignBackground.INTERIOR,
                120,
                80,
                75,
                null,
                "Тестовый проект",
                null,
                null,
                new BigDecimal("25000.00"),
                new BigDecimal("25000.00"),
                CustomDesignStatus.ADDED_TO_CATALOG,
                Instant.parse("2026-11-15T10:00:00Z")
        );

        when(userRepository.findByEmail("user@example.com"))
                .thenReturn(Optional.of(
                        User.builder()
                                .id(10L)
                                .email("user@example.com")
                                .build()
                ));

        when(customDesignService.declineCustomDesign(5L, 10L))
                .thenReturn(response);

        var authentication =
                new UsernamePasswordAuthenticationToken(
                        "user@example.com",
                        null,
                        List.of()
                );

        mockMvc.perform(post("/api/custom-designs/5/decline")
                        .principal(authentication))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.status").value("ADDED_TO_CATALOG"));

        verify(customDesignService).declineCustomDesign(5L, 10L);
    }
}
