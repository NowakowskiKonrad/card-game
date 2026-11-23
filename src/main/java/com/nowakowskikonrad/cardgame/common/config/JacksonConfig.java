package com.nowakowskikonrad.cardgame.common.config;

import com.nowakowskikonrad.cardgame.domain.model.commands.GameCommand;
import org.hibernate.cfg.AvailableSettings;
import org.hibernate.type.format.jackson.Jackson3JsonFormatMapper;
import org.springframework.boot.hibernate.autoconfigure.HibernatePropertiesCustomizer;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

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

    @Bean
    public HibernatePropertiesCustomizer jsonFormatMapperCustomizer(JsonMapper jsonMapper) {
        return properties -> properties.put(
                AvailableSettings.JSON_FORMAT_MAPPER,
                new Jackson3JsonFormatMapper(jsonMapper)
        );
    }
}
