package com.nowakowskikonrad.cardgame.gamelog;

import com.nowakowskikonrad.cardgame.domain.model.commands.GameCommand;
import com.nowakowskikonrad.cardgame.gamematch.GameMatchEntity;
import com.nowakowskikonrad.cardgame.player.PlayerEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;

@Entity
@Table(name = "game_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GameLogEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long sequenceNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    private GameMatchEntity gameMatch;

    @ManyToOne(fetch = FetchType.LAZY)
    private PlayerEntity player;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private GameCommand action;

    @Column(nullable = false)
    private Instant createdAt;
}
