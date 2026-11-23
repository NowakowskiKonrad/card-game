package com.nowakowskikonrad.cardgame;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.hamcrest.Matchers.*;
        import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
        import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Import(TestcontainersConfiguration.class)
class FullGameFlowE2ETest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldExecuteFullGameLifecycleAcrossAllEndpoints() throws Exception {
        String p1RegisterJson = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "username": "geralt_e2e",
                                    "password": "password123",
                                    "playerName": "Geralt"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.playerPublicId").isNotEmpty())
                .andReturn().getResponse().getContentAsString();

        String p1Id = JsonPath.read(p1RegisterJson, "$.playerPublicId");

        String p2RegisterJson = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "username": "yennefer_e2e",
                                    "password": "password123",
                                    "playerName": "Yennefer"
                                }
                                """))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        String p2Id = JsonPath.read(p2RegisterJson, "$.playerPublicId");

        String p1LoginJson = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "username": "geralt_e2e",
                                    "password": "password123"
                                }
                                """))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String p1Token = JsonPath.read(p1LoginJson, "$.token");

        String p2LoginJson = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "username": "yennefer_e2e",
                                    "password": "password123"
                                }
                                """))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String p2Token = JsonPath.read(p2LoginJson, "$.token");

        mockMvc.perform(get("/api/players")
                        .header("Authorization", "Bearer " + p1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].publicId", hasItem(p2Id)))
                .andExpect(jsonPath("$[*].publicId", not(hasItem(p1Id))));

        mockMvc.perform(get("/api/players/{publicId}", p2Id)
                        .header("Authorization", "Bearer " + p1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Yennefer"));

        String allCardsJson = mockMvc.perform(get("/api/cards")
                        .header("Authorization", "Bearer " + p1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andReturn().getResponse().getContentAsString();

        Number firstCardIdNum = JsonPath.read(allCardsJson, "$[0].id");
        long firstCardId = firstCardIdNum.longValue();
        int cardManaCost = JsonPath.read(allCardsJson, "$[0].manaCost");
        int cardDamage = JsonPath.read(allCardsJson, "$[0].damage");

        mockMvc.perform(get("/api/cards/{id}", firstCardId)
                        .header("Authorization", "Bearer " + p1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(firstCardId));

        String p1AddedJson = mockMvc.perform(post("/api/deck/me/cards")
                        .header("Authorization", "Bearer " + p1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "cardId": %d,
                                    "quantity": 6
                                }
                                """.formatted(firstCardId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$", hasSize(6)))
                .andReturn().getResponse().getContentAsString();

        List<String> p1CardInstanceIds = JsonPath.read(p1AddedJson, "$[*].publicId");
        String extraCardInstanceId = p1CardInstanceIds.getLast();

        mockMvc.perform(delete("/api/deck/me/cards/{instanceId}", extraCardInstanceId)
                        .header("Authorization", "Bearer " + p1Token))
                .andExpect(status().isNoContent());

        String p1DeckJson = mockMvc.perform(get("/api/deck/me")
                        .header("Authorization", "Bearer " + p1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)))
                .andReturn().getResponse().getContentAsString();

        String keptInstanceId = JsonPath.read(p1DeckJson, "$[0].publicId");

        mockMvc.perform(get("/api/deck/{id}", p1Id)
                        .header("Authorization", "Bearer " + p2Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)));

        mockMvc.perform(get("/api/card-instances/{id}", keptInstanceId)
                        .header("Authorization", "Bearer " + p1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publicId").value(keptInstanceId));

        mockMvc.perform(post("/api/deck/me/cards")
                        .header("Authorization", "Bearer " + p2Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "cardId": %d,
                                    "quantity": 5
                                }
                                """.formatted(firstCardId)))
                .andExpect(status().isCreated());

        String matchStartedJson = mockMvc.perform(post("/api/game")
                        .header("Authorization", "Bearer " + p1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "player1": "%s",
                                    "player2": "%s"
                                }
                                """.formatted(p1Id, p2Id)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.turnNumber").value(1))
                .andExpect(jsonPath("$.activePlayerId").value(p1Id))
                .andExpect(jsonPath("$.isMyTurn").value(true))
                .andExpect(jsonPath("$.me.hand", hasSize(3)))
                .andReturn().getResponse().getContentAsString();

        String matchId = JsonPath.read(matchStartedJson, "$.matchId");
        String cardInHandId = JsonPath.read(matchStartedJson, "$.me.hand[0].publicId");

        mockMvc.perform(get("/api/game")
                        .header("Authorization", "Bearer " + p1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].matchId", hasItem(matchId)));

        mockMvc.perform(get("/api/game/{matchId}", matchId)
                        .header("Authorization", "Bearer " + p2Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.matchId").value(matchId))
                .andExpect(jsonPath("$.isMyTurn").value(false))
                .andExpect(jsonPath("$.opponent.handSize").value(3));

        String afterPlayJson = mockMvc.perform(post("/api/game/{matchId}/move", matchId)
                        .header("Authorization", "Bearer " + p1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "type": "PLAY_CARD",
                                    "playerId": "%s",
                                    "targetId": "%s",
                                    "cardId": "%s"
                                }
                                """.formatted(p1Id, p2Id, cardInHandId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.me.mana").value(3 - cardManaCost))
                .andExpect(jsonPath("$.opponent.hp").value(30 - cardDamage))
                .andReturn().getResponse().getContentAsString();

        String activeAfterPlay = JsonPath.read(afterPlayJson, "$.activePlayerId");
        if (p1Id.equals(activeAfterPlay)) {
            mockMvc.perform(post("/api/game/{matchId}/move", matchId)
                            .header("Authorization", "Bearer " + p1Token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                        "type": "END_TURN",
                                        "playerId": "%s"
                                    }
                                    """.formatted(p1Id)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.activePlayerId").value(p2Id))
                    .andExpect(jsonPath("$.turnNumber").value(2));
        }

        mockMvc.perform(post("/api/game/{matchId}/move", matchId)
                        .header("Authorization", "Bearer " + p2Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "type": "FORFEIT_GAME",
                                    "playerId": "%s"
                                }
                                """.formatted(p2Id)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FINISHED"))
                .andExpect(jsonPath("$.winnerId").value(p1Id));
    }
}
