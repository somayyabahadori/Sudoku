import java.util.Random;

public class Sudoku {

    private static final int TAILLE = 9;
    private static final int VIDE = 0;

    private static final Random hasard = new Random();

    // Vérifie si un chiffre peut être placé dans une case
    private static boolean estValide(int[][] grille, int ligne, int colonne, int chiffre) {
        for (int i = 0; i < TAILLE; i++) {
            if (grille[ligne][i] == chiffre || grille[i][colonne] == chiffre) {
                return false;
            }
        }
        int debutLigne = (ligne / 3) * 3;
        int debutColonne = (colonne / 3) * 3;
        for (int i = debutLigne; i < debutLigne + 3; i++) {
            for (int j = debutColonne; j < debutColonne + 3; j++) {
                if (grille[i][j] == chiffre) {
                    return false;
                }
            }
        }
        return true;
    }

    // Génère une grille complète avec le retour sur trace
    private static boolean genererGrille(int[][] grille) {
        for (int ligne = 0; ligne < TAILLE; ligne++) {
            for (int colonne = 0; colonne < TAILLE; colonne++) {
                if (grille[ligne][colonne] == VIDE) {
                    int[] chiffres = {1, 2, 3, 4, 5, 6, 7, 8, 9};
                    // Mélanger les chiffres pour varier les grilles
                    for (int i = chiffres.length - 1; i > 0; i--) {
                        int j = hasard.nextInt(i + 1);
                        int temp = chiffres[i];
                        chiffres[i] = chiffres[j];
                        chiffres[j] = temp;
                    }
                    for (int chiffre : chiffres) {
                        if (estValide(grille, ligne, colonne, chiffre)) {
                            grille[ligne][colonne] = chiffre;
                            if (genererGrille(grille)) {
                                return true;
                            }
                            grille[ligne][colonne] = VIDE;
                        }
                    }
                    return false;
                }
            }
        }
        return true;
    }

    // compte les solutions, en s'arrêtant dès que "limite" est atteinte.
    // Avec limite = 2 : renvoie 0, 1 ou 2 (2 signifie "au moins 2").
    private static int compterSolutions(int[][] grille, int limite) {
        for (int ligne = 0; ligne < TAILLE; ligne++) {
            for (int colonne = 0; colonne < TAILLE; colonne++) {
                if (grille[ligne][colonne] == VIDE) {
                    int total = 0;
                    for (int chiffre = 1; chiffre <= 9 && total < limite; chiffre++) {
                        if (estValide(grille, ligne, colonne, chiffre)) {
                            grille[ligne][colonne] = chiffre;
                            total += compterSolutions(grille, limite - total);
                            grille[ligne][colonne] = VIDE;
                        }
                    }
                    return total;
                }
            }
        }
        return 1; // grille pleine : une solution
    }

    // copie d'une grille
    private static int[][] copier(int[][] grille) {
        int[][] copie = new int[TAILLE][TAILLE];
        for (int i = 0; i < TAILLE; i++) {
            copie[i] = grille[i].clone();
        }
        return copie;
    }

    // supprimer des chiffre au hasard (sans test d'unicité)
    private static void supprimerChiffres(int[][] grille, int nombreAEnlever) {
        int supprimes = 0;
        while (supprimes < nombreAEnlever) {
            int ligne = hasard.nextInt(TAILLE);
            int colonne = hasard.nextInt(TAILLE);
            if (grille[ligne][colonne] != VIDE) {
                grille[ligne][colonne] = VIDE;
                supprimes++;
            }
        }
    }

    /*  supprime les cases une à une (ordre aléatoire) et annule
     la suppression si la solution cesse d'être unique */
    private static void supprimerAvecUnicite(int[][] grille) {
        int[] cases = new int[TAILLE * TAILLE];
        for (int i = 0; i < cases.length; i++) {
            cases[i] = i;
        }
        for (int i = cases.length - 1; i > 0; i--) {
            int j = hasard.nextInt(i + 1);
            int temp = cases[i];
            cases[i] = cases[j];
            cases[j] = temp;
        }
        for (int c : cases) {
            int ligne = c / TAILLE;
            int colonne = c % TAILLE;
            int ancien = grille[ligne][colonne];
            grille[ligne][colonne] = VIDE;
            if (compterSolutions(copier(grille), 2) != 1) {
                grille[ligne][colonne] = ancien;
            }
        }
    }

    private static int compterIndices(int[][] grille) {
        int compteur = 0;
        for (int ligne = 0; ligne < TAILLE; ligne++) {
            for (int colonne = 0; colonne < TAILLE; colonne++) {
                if (grille[ligne][colonne] != VIDE) {
                    compteur++;
                }
            }
        }
        return compteur;
    }

    private static void afficherGrille(int[][] grille) {
        for (int ligne = 0; ligne < TAILLE; ligne++) {
            if (ligne % 3 == 0) {
                System.out.println("+-------+-------+-------+");
            }
            for (int colonne = 0; colonne < TAILLE; colonne++) {
                if (colonne % 3 == 0) {
                    System.out.print("| ");
                }
                System.out.print(grille[ligne][colonne] == VIDE ? ". " : grille[ligne][colonne] + " ");
            }
            System.out.println("|");
        }
        System.out.println("+-------+-------+-------+");
    }

    // benchmark du taux d'unicité selon le nombre d'indices
    private static void benchmark(int nbGrilles) {
        System.out.println("indices;grilles_testees;solution_unique;pourcentage");
        for (int indices = 25; indices <= 60; indices += 5) {
            int uniques = 0;
            for (int n = 0; n < nbGrilles; n++) {
                int[][] g = new int[TAILLE][TAILLE];
                genererGrille(g);
                supprimerChiffres(g, TAILLE * TAILLE - indices);
                if (compterSolutions(copier(g), 2) == 1) {
                    uniques++;
                }
            }
            System.out.println(indices + ";" + nbGrilles + ";" + uniques + ";"
                    + (100.0 * uniques / nbGrilles));
        }
    }

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("bench")) {
            benchmark(1000);
            return;
        }

        int[][] complete = new int[TAILLE][TAILLE];
        genererGrille(complete);
        System.out.println("Grille complète :");
        afficherGrille(complete);

        // suppression aléatoire de 40 chiffres
        int[][] partielle = copier(complete);
        supprimerChiffres(partielle, 40);
        System.out.println("\nGrille partielle (40 supprimés) :");
        afficherGrille(partielle);
        System.out.println("Indices : " + compterIndices(partielle)
                + " | solutions (max 2) : " + compterSolutions(copier(partielle), 2));

        // suppression avec garantie d'unicité
        int[][] unique = copier(complete);
        supprimerAvecUnicite(unique);
        System.out.println("\nGrille à solution unique :");
        afficherGrille(unique);
        System.out.println("Indices : " + compterIndices(unique)
                + " | solutions (max 2) : " + compterSolutions(copier(unique), 2));
    }
}

