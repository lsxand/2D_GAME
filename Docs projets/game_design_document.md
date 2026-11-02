# Game Design Document (GDD) — Realm's End Survivor

## 1. Fiche d'Identité & Vue d'Ensemble

* **Titre du jeu :** Realm's End Survivor
* **Genre :** Top-Down Action / Horde Survival (Inspiré des *Vampire Survivors-likes* avec visée active)
* **Cible & Modes de jeu :** 
  * **Solo (1 joueur)**
  * **Coopératif Local (2 joueurs - Écran partagé / Caméra partagée)**
* **Univers & Ambiance :** Dark Fantasy (Monde déchu, ruines antiques, menaces occultes)
* **Pitch :** Vous êtes les derniers remparts d'un royaume déchu. Face à des hordes inépuisables de créatures monstrueuses, vous devez survivre à des vagues d'ennemis frénétiques en alternant entre combat au corps à corps, tir de précision et utilisation tactique du décor.

---

## 2. Piliers de Design (Design Pillars)

1. **Visée & Combat Actif :** Contrairement au tir automatique classique du genre, le joueur garde le contrôle total de sa visée et de ses frappes pour une expérience plus dynamique.
2. **Gestion Tactique des Ressources :** Alternance fluide entre une arme de corps à corps à usage illimité et des armes à distance puissantes mais dépendantes de munitions ou de mana.
3. **Environnement Réactif & Risque/Récompense :** Le décor offre du couvert physique et tactique, mais intègre des mécaniques à double tranchant (comme le système d'allergie dans les hautes herbes).

---

## 3. Boucle de Jeu Principale (Core Loop)

```
[ Début de Session (3 à 5 min) ]
               │
               ▼
[ Combat Actif & Gestion Tactique ] ──► [ Interaction Décor (Rochers, Herbes) ]
               │
               ▼
[ Élimination des Hordes ] ──────────► [ Collecte de Coins & Loot d'Armes ]
               │
               ▼
[ Fin de Run (Victoire ou Mort) ] ──► [ Magasin Méta : Potions, Armes, Compétences ]
```

---

## 4. Systèmes de Gameplay & Mécaniques

### 4.1. Commandes & Visée
* **Déplacement :** Multidirectionnel (ZQSD / Stick gauche).
* **Visée & Attaque :** Visée manuelle au curseur (souris) ou stick droit. Tir et attaques déclenchés activement au clic ou à la gâchette.
* **Changement d'arme :** Touche dédiée pour basculer instantanément entre l'arme principale et l'arme secondaire.

### 4.2. Équipement & Armement
* **Inventaire actif :** 2 emplacements d'armes équipables simultanément.
* **Équipement de départ :**
  * 🗡️ **Épée (Corps à corps) :** Attaque rapprochée à usage illimité (aucun coût en ressource).
  * 🔫 **Pistolet basique (À distance) :** Attaque ciblée nécessitant des munitions.
* **Types de ressources & munitions :**
  * **Attaques physiques à distance (Pistolet, Arc) :** Consomment un stock de munitions dédié.
  * **Pouvoirs magiques / Sorts :** Consomment de l'énergie / mana qui se régénère ou se récolte.
* **Obtention du matériel (Système de Loot) :** Les nouvelles armes et consommables tombent directement au sol à la mort des ennemis.

### 4.3. Sensations & Mécaniques du Corps-à-Corps
* **Effet de Recul (*Knockback*) :** Les coups d'épée repoussent légèrement les petits ennemis, permettant de créer de l'espace et de se dégager de l'encerclement.
* **Attaque Chargée :** En maintenant le bouton d'attaque enfoncé, le joueur peut libérer un coup puissant qui étourdit (*stun*) les ennemis touchés pendant une courte durée.

### 4.4. Système de Défense
* **Bouclier temporaire à durabilité :**
  * Active un bouclier capable d'absorber un nombre défini de coups (ex: 3 à 5 impacts).
  * Une fois la durabilité atteinte, le bouclier se brise et entre en temps de recharge (*cooldown*), forçant le joueur à reprendre une posture d'esquive.

---

## 5. Environnement & Interaction avec la Carte

### 5.1. Obstacles Physiques
* **Rochers & Arbres :** Servent d'obstacles solides. Ils bloquent les lignes de vue et les projectiles ennemis, tout en freinant les déplacements de la horde.

### 5.2. Système de Hautes Herbes (Infiltration & Risque)
* **Bonus (Camouflage) :** Entrer dans les hautes herbes rend le joueur invisible pour la majorité des ennemis tant qu'il n'attaque pas.
* **Malus (Allergie au pollen) :** Rester dissimulé plus de **4 secondes consécutives** déclenche une quinte de toux. La toux émet un signal sonore et visuel qui révèle immédiatement la position du joueur à tous les ennemis aux alentours.

---

## 6. Bestiaire & Gestion des Vagues

### 6.1. Types d'Ennemis
* 💀 **Fretin (Trash Mobs) — *ex: Gobelins, Squelettes***  
  PV très bas, vitesse moyenne/élevée. Attaquent en grands groupes pour submerger le joueur.
* 🛡️ **Tanks & Élites — *ex: Orcs armurés, Golems de pierre***  
  PV élevés, vitesse lente. Nécessitent une frappe ciblée ou l'utilisation d'armes à ressources. Laissent tomber le meilleur loot à leur mort.
* 👹 **Boss de Vague — *Créatures cauchemardesques***  
  Apparaissent aux moments clés de la run (ex: à 2 min et 4 min). Disposent de capacités spéciales (charges, attaques de zone AoE).

### 6.2. Structure & Progression de la Session
* **Durée d'une run :** 3 à 5 minutes (Format très nerveux et rapide).
* **Scaling Temporel :**
  * **Toutes les 30 secondes :** Augmentation du rythme d'apparition (*spawn rate*), de la vitesse et des points de vie (PV) des ennemis.
  * **Climax (Fin de timer) :** Apparition d’un Boss ultime ou d’une horde massive à vaincre pour valider la victoire de la session.

---

## 7. Mode Coopératif (Écran Partagé / Coop Local)

* **Gestion de l'Écran & Caméra :** Caméra dynamique unique centrée sur les deux joueurs. Les joueurs sont contraints de rester dans la même zone de l'écran et ne peuvent pas trop s'éloigner l'un de l'autre.
* **Division des Ressources :** 
  * Chaque joueur récupère ses propres munitions et armes au sol.
  * Les *Coins* (pièces récoltées) peuvent être partagés ou dupliqués pour équilibrer la progression des deux joueurs.
* **Mécanique de Réanimation :** 
  * Si un joueur tombe à 0 PV, il entre en état de vulnérabilité. 
  * Le joueur encore vivant doit canaliser une action pendant **3 secondes** à côté de son allié pour le remettre sur pied.

---

## 8. Économie & Progression Méta (Entre les Parties)

* **Monnaie Récoltée :** *Coins* (pièces récoltées sur les ennemis et dans les coffres pendant les vagues).
* **Boutique & Arbre d'Améliorations Permanentes :**
  * **Consommables :** Achat de potions de soin ou de bonus d'inventaire.
  * **Armes de départ :** Déblocage et amélioration des armes sélectionnables avant de lancer une partie (ex: débloquer l'arc ou améliorer le pistolet de départ).
  * **Compétences & Passifs :** Achat d'améliorations passives (augmentation de la santé max, réduction du cooldown du bouclier, puissance du Knockback, etc.).

---

## 9. Interface Utilisateur & Affichage (HUD)

En cours de partie, l'écran affiche les informations essentielles à la survie :
* **Barre de Vie :** Indication claire de la santé du ou des joueurs.
* **Jauge de Bouclier :** Affichage visuel des charges restantes du bouclier et de son statut de recharge.
* **Compteur de Munitions / Énergie :** Nombre de cartouches ou niveau de mana restant pour l'arme à distance équipée.
* **Minuteur de Run :** Affichage du temps restant avant la fin de la vague / le climax (03:00 - 05:00).
* **Compteur de Coins :** Montant cumulé de pièces d'or récoltées pendant la session en cours.