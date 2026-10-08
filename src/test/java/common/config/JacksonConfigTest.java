package common.config;

import com.nowakowskikonrad.cardgame.common.config.JacksonConfig;
import com.nowakowskikonrad.cardgame.domain.model.commands.GameCommand;
import com.nowakowskikonrad.cardgame.domain.model.commands.PlayCardCommand;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

public class JacksonConfigTest {
    private final ObjectMapper objectMapper = createObjectMapper();

    private ObjectMapper createObjectMapper() {
        JsonMapper.Builder builder = JsonMapper.builder();

        new JacksonConfig().customizeMapperForGameCommand().customize(builder);

        return builder.build();
    }

    @Test
    void shouldSerializeAndDeserializePlayCardCommand() throws Exception {
        // GIVEN
        UUID casterId = UUID.randomUUID();
        UUID targetId = UUID.randomUUID();
        UUID cardId = UUID.randomUUID();
        PlayCardCommand originalCommand = new PlayCardCommand(casterId, targetId, cardId);

        // WHEN
        String json = objectMapper.writeValueAsString(originalCommand);

        // THEN
        assertThat(json).contains("\"type\":\"PLAY_CARD\"");
        assertThat(json).contains(casterId.toString());

        // WHEN
        GameCommand deserializedCommand = objectMapper.readValue(json, GameCommand.class);

        // THEN
        assertThat(deserializedCommand)
                .isInstanceOf(PlayCardCommand.class)
                .isEqualTo(originalCommand);
    }
}
