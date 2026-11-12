package com.nowakowskikonrad.cardgame.gamematch;

import com.nowakowskikonrad.cardgame.domain.model.GameState;
import com.nowakowskikonrad.cardgame.domain.model.GameStatus;
import com.nowakowskikonrad.cardgame.player.PlayerEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "game_matches")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GameMatchEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private UUID publicId;

    @ManyToOne(fetch = FetchType.LAZY)
    private PlayerEntity player1;

    @ManyToOne(fetch = FetchType.LAZY)
    private PlayerEntity player2;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private GameStatus status;

    private UUID winner;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private GameState gameStateJson;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    public GameMatchEntity fromDomainState(GameState gameState) {
        return new GameMatchEntity(
                this.id,
                this.publicId,
                this.player1,
                this.player2,
                gameState.status(),
                gameState.winner(),
                gameState,
                this.createdAt,
                Instant.now()
        );
    }
}
