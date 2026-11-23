package com.nowakowskikonrad.cardgame.card;

import com.nowakowskikonrad.cardgame.card.dtos.CardResponse;
import com.nowakowskikonrad.cardgame.common.exception.CardNotFoundException;
import com.nowakowskikonrad.cardgame.security.JwtService;
import com.nowakowskikonrad.cardgame.user.CustomUserDetailsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CardController.class)
public class CardControllerTest {
    @Autowired

    private MockMvc mockMvc;

    @MockitoBean
    private CardService cardService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void shouldReturn404WhenCardMissing() throws Exception {
        given(cardService.getCardById(1L)).willThrow(new CardNotFoundException(1L));

        mockMvc.perform(get("/api/cards/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Card not found."));
    }

    @Test
    void shouldReturnCardWenExists() throws Exception {
        given(cardService.getCardById(1L))
                .willReturn(new CardResponse(1L, "FIREBALL", 3, 5, "The spell with most aura."));

        mockMvc.perform(get("/api/cards/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("FIREBALL"));
    }
}
