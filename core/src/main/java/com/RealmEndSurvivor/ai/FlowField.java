package com.RealmEndSurvivor.ai;

import java.util.Arrays;
import java.util.PriorityQueue;

import com.RealmEndSurvivor.world.B2DWorldCreator;
import com.badlogic.gdx.math.Vector2;

/**
 * Carte des distances vers le joueur, partagée par tous les ennemis (Dijkstra, 8 directions).
 *
 * La map est découpée en cases de CELL_SIZE pixels. Pour chaque case,
 * dist[x][y] contient le coût pour rejoindre le joueur en contournant les murs
 * (UNREACHED = mur ou case inaccessible).
 * Un pas droit coûte 10, un pas en diagonale coûte 14 (≈ 10 × √2).
 * Un ennemi n'a qu'à aller vers la case voisine qui a le plus petit coût.
 */
public class FlowField {

    public static final int CELL_SIZE = 32; // une case = une tile Tiled

    private static final int UNREACHED = Integer.MAX_VALUE;
    private static final int STRAIGHT = 10;
    private static final int DIAGONAL = 14;

    // Les 8 directions : {dx, dy, coût}
    private static final int[][] DIRS = {
            { 1, 0, STRAIGHT }, { -1, 0, STRAIGHT }, { 0, 1, STRAIGHT }, { 0, -1, STRAIGHT },
            { 1, 1, DIAGONAL }, { 1, -1, DIAGONAL }, { -1, 1, DIAGONAL }, { -1, -1, DIAGONAL }
    };

    private final int cols;          // nombre de cases en largeur
    private final int rows;          // nombre de cases en hauteur
    private final boolean[][] free;  // free[x][y] = true si la case n'est pas un mur
    private final int[][] dist;      // dist[x][y] = coût jusqu'au joueur

    // File de priorité : sort toujours la case la moins chère en premier.
    // Chaque élément vaut {coût, x, y}.
    private final PriorityQueue<int[]> queue = new PriorityQueue<>((a, b) -> Integer.compare(a[0], b[0]));

    // Dernière case du joueur, pour ne recalculer que s'il change de case
    private int lastPlayerX = -1;
    private int lastPlayerY = -1;

    /**
     * À créer APRÈS B2DWorldCreator.createCollisions, sinon aucun mur n'est connu.
     *
     * @param mapWidth  largeur de la map en pixels
     * @param mapHeight hauteur de la map en pixels
     */
    public FlowField(int mapWidth, int mapHeight) {
        cols = mapWidth / CELL_SIZE;
        rows = mapHeight / CELL_SIZE;
        free = new boolean[cols][rows];
        dist = new int[cols][rows];

        // On regarde une fois pour toutes quelles cases sont libres (les murs ne bougent pas)
        for (int x = 0; x < cols; x++) {
            for (int y = 0; y < rows; y++) {
                free[x][y] = B2DWorldCreator.isAreaFree(x * CELL_SIZE, y * CELL_SIZE, CELL_SIZE, CELL_SIZE);
            }
        }
        for (int[] col : dist) {
            Arrays.fill(col, UNREACHED);
        }
    }

    /** Convertit une position en pixels en numéro de case. */
    public static int toCell(float pixels) {
        return (int) Math.floor(pixels / CELL_SIZE);
    }

    private boolean inside(int x, int y) {
        return x >= 0 && y >= 0 && x < cols && y < rows;
    }

    private boolean isFree(int x, int y) {
        return inside(x, y) && free[x][y];
    }

    /**
     * Peut-on aller de (x, y) vers (x+dx, y+dy) ?
     * Pour une diagonale, les deux cases droites qu'elle frôle doivent être libres :
     * sinon l'ennemi couperait le coin d'un mur et resterait accroché.
     */
    private boolean canStep(int x, int y, int dx, int dy) {
        if (dx != 0 && dy != 0) {
            return isFree(x + dx, y) && isFree(x, y + dy);
        }
        return true;
    }

    /**
     * Recalcule les coûts à partir du joueur (Dijkstra).
     * À appeler une fois par frame, avec le centre du joueur en pixels.
     */
    public void update(float playerCenterX, float playerCenterY) {
        int px = toCell(playerCenterX);
        int py = toCell(playerCenterY);
        if (!inside(px, py)) {
            return;
        }
        // Le joueur n'a pas changé de case : la carte est toujours bonne
        if (px == lastPlayerX && py == lastPlayerY) {
            return;
        }
        lastPlayerX = px;
        lastPlayerY = py;

        // 1. On efface tout
        for (int[] col : dist) {
            Arrays.fill(col, UNREACHED);
        }
        queue.clear();

        // 2. Départ : la case du joueur coûte 0
        dist[px][py] = 0;
        queue.add(new int[] { 0, px, py });

        // 3. On traite toujours la case la moins chère en premier
        while (!queue.isEmpty()) {
            int[] c = queue.poll();
            int cost = c[0];
            int cx = c[1];
            int cy = c[2];

            // Entrée périmée : on a déjà trouvé mieux pour cette case depuis qu'on l'a ajoutée
            if (cost > dist[cx][cy]) {
                continue;
            }

            for (int[] d : DIRS) {
                int nx = cx + d[0];
                int ny = cy + d[1];
                if (!isFree(nx, ny) || !canStep(cx, cy, d[0], d[1])) {
                    continue;
                }
                int newCost = cost + d[2];
                if (newCost < dist[nx][ny]) { // chemin plus court trouvé
                    dist[nx][ny] = newCost;
                    queue.add(new int[] { newCost, nx, ny });
                }
            }
        }
    }

    /**
     * Donne la direction à suivre pour un ennemi placé en (x, y) pixels.
     *
     * @param out reçoit un vecteur de longueur 1 (direction à suivre)
     * @return false si aucun chemin n'est connu (hors map, ou déjà sur la case
     *         du joueur) : l'ennemi doit alors foncer tout droit
     */
    public boolean getDirection(float x, float y, Vector2 out) {
        int ex = toCell(x);
        int ey = toCell(y);
        if (!inside(ex, ey) || dist[ex][ey] == 0) {
            return false;
        }

        // On cherche la voisine avec le plus petit coût.
        // Si l'ennemi déborde sur une case "mur" (UNREACHED), n'importe quelle voisine atteinte fait l'affaire.
        int bestX = -1;
        int bestY = -1;
        int best = dist[ex][ey];
        for (int[] d : DIRS) {
            int nx = ex + d[0];
            int ny = ey + d[1];
            if (inside(nx, ny) && canStep(ex, ey, d[0], d[1]) && dist[nx][ny] < best) {
                best = dist[nx][ny];
                bestX = nx;
                bestY = ny;
            }
        }
        if (bestX == -1) {
            return false;
        }

        // On vise le centre de cette case voisine
        float targetX = bestX * CELL_SIZE + CELL_SIZE / 2f;
        float targetY = bestY * CELL_SIZE + CELL_SIZE / 2f;
        out.set(targetX - x, targetY - y).nor();
        return true;
    }
}
