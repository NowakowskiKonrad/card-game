package com.nowakowskikonrad.cardgame.common.config;

import com.nowakowskikonrad.cardgame.domain.model.commands.GameCommand;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JacksonConfig {

    @Bean
    public JsonMapperBuilderCustomizer customizeMapperForGameCommand() {
        return builder -> {
            builder.addMixIn(GameCommand.class, GameCommandMixIn.class);

            Class<?>[] permittedSubclasses = GameCommand.class.getPermittedSubclasses();
            if (permittedSubclasses != null) {
                for (Class<?> subclass : permittedSubclasses) {
                    builder.addMixIn(subclass, GameCommandMixIn.class);
                }
            }
        };
    }
}
