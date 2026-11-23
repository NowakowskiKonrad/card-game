package com.nowakowskikonrad.cardgame.common.config;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.nowakowskikonrad.cardgame.domain.model.commands.EndTurnCommand;
import com.nowakowskikonrad.cardgame.domain.model.commands.ForfeitGameCommand;
import com.nowakowskikonrad.cardgame.domain.model.commands.PlayCardCommand;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = PlayCardCommand.class, name = "PLAY_CARD"),
        @JsonSubTypes.Type(value = EndTurnCommand.class, name = "END_TURN"),
        @JsonSubTypes.Type(value = ForfeitGameCommand.class, name = "FORFEIT_GAME")
})
public interface GameCommandMixIn {
}
