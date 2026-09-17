package com.nowakowskikonrad.cardgame.card;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

// This test is used to check if Spring Data works.
@DataJpaTest
public class CardRepositoryTest {

    @Autowired
    private CardRepository cardRepository;

    @Test
    void shouldFindCardByName() {
        cardRepository.save(new CardEntity(null, "FIREBALL", 3, 5, "The spell with most aura"));

        Optional<CardEntity> found = cardRepository.findByName("FIREBALL");

        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("FIREBALL");
        assertThat(found.get().getDamage()).isEqualTo(5);
    }

    @Test
    void shouldReturnEmptyOptionalWhenCardMissing() {
        Optional<CardEntity> found = cardRepository.findByName("Doesn't exist");

        assertThat(found).isEmpty();
    }
}
