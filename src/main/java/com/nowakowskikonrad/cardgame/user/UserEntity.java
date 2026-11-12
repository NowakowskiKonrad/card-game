package com.nowakowskikonrad.cardgame.user;

import com.nowakowskikonrad.cardgame.player.PlayerEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @OneToOne
    PlayerEntity player;

    @Column(nullable = false)
    String username;

    @Column(nullable = false)
    String password;
}
