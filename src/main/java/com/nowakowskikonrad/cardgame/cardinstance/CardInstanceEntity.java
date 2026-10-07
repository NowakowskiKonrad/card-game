package com.nowakowskikonrad.cardgame.cardinstance;

import com.nowakowskikonrad.cardgame.card.CardEntity;
import com.nowakowskikonrad.cardgame.player.PlayerEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "card_instances")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CardInstanceEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private UUID publicId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "card_id")
    private CardEntity card;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id")
    private PlayerEntity player;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private int baseDamage;

    @Column(nullable = false)
    private int baseMana;

    @Column(nullable = false)
    private int damageModifier;

    @Column(nullable = false)
    private int manaModifier;
}
