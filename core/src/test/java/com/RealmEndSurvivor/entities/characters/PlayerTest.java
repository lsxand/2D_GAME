package com.RealmEndSurvivor.entities.characters;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.headless.HeadlessApplication;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Box2D;
import com.badlogic.gdx.physics.box2d.World;

class PlayerTest {

    private World world;
    private Player player;

    @BeforeAll
    static void initGdx() {
        // Lance libGDX sans fenêtre, une seule fois pour toute la classe
        new HeadlessApplication(new ApplicationAdapter() {});
        // Faux OpenGL : les Textures se créent sans rien afficher
        Gdx.gl = Mockito.mock(GL20.class);
        Gdx.gl20 = Gdx.gl;
        Box2D.init();   // charge la partie native (C++) de Box2D
    }

    @BeforeEach
    void setUp() {
        // Gravité nulle : jeu vu de dessus
        world = new World(new Vector2(0, 0), true);
        player = new Player(world, 0, 0);
    }

    @AfterEach
    void tearDown() {
        world.dispose();   // libère la mémoire native de Box2D
    }

    // --- Création du joueur ---

    @Test
    void nouveauJoueur_aTousSesPV() {
        assertEquals(player.getMaxHp(), player.getHp());
        assertTrue(player.isAlive());
    }

    // --- takeDamage ---

    @Test
    void takeDamage_reduitLesPV() {
        // Act
        player.takeDamage(10);
        // Assert
        assertEquals(player.getMaxHp() - 10, player.getHp());
    }

    @Test
    void takeDamage_neDescendJamaisSousZero() {
        player.takeDamage(player.getMaxHp() + 50);
        assertEquals(0, player.getHp());
    }

    @Test
    void takeDamage_mortelle_leJoueurNestPlusVivant() {
        player.takeDamage(player.getMaxHp());
        assertFalse(player.isAlive());
    }

    // --- heal ---

    @Test
    void heal_remonteLesPV() {
        // Damage
        player.takeDamage(30);
        // Act
        player.heal(20);
        // Assert
        assertEquals(player.getMaxHp() - 10, player.getHp());
    }

    @Test
    void heal_neDepassePasLeMax() {
        player.takeDamage(10);
        player.heal(500);
        assertEquals(player.getMaxHp(), player.getHp());
    }

    @Test
    void heal_aPVPleins_neChangeRien() {
        player.heal(50);
        assertEquals(player.getMaxHp(), player.getHp());
    }

    // --- Shield ---

    @Test
    void nouveauJoueur_aSonBouclierPlein() {
        assertEquals(player.getMaxShieldHp(), player.getShieldHp());
    }

    @Test
    void raiseShield_bouclierIntact_renvoieTrue() {
        assertTrue(player.raiseShield());
    }

    @Test
    void raiseShield_dejaLeve_renvoieFalse() {
        player.raiseShield();
        assertFalse(player.raiseShield());
    }

    @Test
    void bouclierLeve_absorbeLesDegats() {
        // Arrange
        player.raiseShield();
        // Act
        player.takeDamage(30);
        // Assert : la vie ne bouge pas, le bouclier encaisse
        assertEquals(player.getMaxHp(), player.getHp());
        assertEquals(player.getMaxShieldHp() - 30, player.getShieldHp());
    }

    @Test
    void bouclierLeve_absorbeToutLeCoupQuiLeCasse() {
        player.raiseShield();
        player.takeDamage(player.getMaxShieldHp() + 50);
        assertEquals(0, player.getShieldHp());          // jamais sous 0
        assertEquals(player.getMaxHp(), player.getHp()); // l'excédent ne passe pas
    }

    @Test
    void bouclierCasse_seBaisse_etLeCoupSuivantTouche() {
        player.raiseShield();
        player.takeDamage(player.getMaxShieldHp());
        // Le bouclier est cassé, donc baissé : le coup suivant touche la vie
        player.takeDamage(10);
        assertEquals(player.getMaxHp() - 10, player.getHp());
    }

    @Test
    void bouclierCasse_neSeReleveplus() {
        player.raiseShield();
        player.takeDamage(player.getMaxShieldHp());
        assertFalse(player.raiseShield());
    }

    @Test
    void bouclierBaisse_neProtegePas() {
        player.takeDamage(30);
        assertEquals(player.getMaxShieldHp(), player.getShieldHp());
        assertEquals(player.getMaxHp() - 30, player.getHp());
    }


    // potion à PV pleins       -> renvoie false, nombre de potions inchangé
    // 30 dégâts puis potion    -> renvoie true, PV au max, une potion en moins
    // plus de potion           -> renvoie false, PV inchangés
    // joueur mort              -> renvoie false, PV toujours à 0
}