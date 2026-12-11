#include <stdio.h>
#include <stdlib.h>
#include <stdint.h>
#include <string.h>
#include <inttypes.h>
#include <time.h>
#include <stdint.h>

#define NB_LIGNES 10
#define NB_MOTS_OP 4       /* 256 bits */

typedef struct {
    uint64_t *a;   /* 4 mots de 256 bits */
    uint64_t b;    /* 1 entier 64 bits */
    uint64_t *c;   /* a*b sur 320 bits */
} Donnee;


/* ---------------------------------------------------------- */
/* Conversion d'un caractère hexadécimal en entier            */
/* ---------------------------------------------------------- */
uint64_t valeur_hex(char c)
{
    if (c >= '0' && c <= '9')
        return (uint64_t)(c - '0');

    if (c >= 'a' && c <= 'f')
        return c - 'a' + 10;

    if (c >= 'A' && c <= 'F')
        return (uint64_t)(c - 'A' + 10);

}


/* ---------------------------------------------------------- */
/* Convertit une chaîne hexadécimale en tableau de uint64_t   */
/* tab[0] contient les bits de poids faible                   */
/* ---------------------------------------------------------- */

void chaine_vers_entier(const char *chaine,
                       uint64_t *tab,
                       size_t nb_mots)
{
unsigned int longueur, pos, mot, j, decalage;
uint64_t valeur;

    longueur = strlen(chaine);

    /* initialise l'entier à zéro */
    memset(tab, 0, nb_mots * sizeof(uint64_t));

    /*
     * On lit la chaîne de droite à gauche car les caractères
     * de droite représentent les bits de poids faible.
     */
    pos = longueur;

    for (mot = 0; mot < nb_mots && pos > 0; mot++) {

        valeur = 0;
        decalage = 0;

        /*
         * Un uint64_t correspond à 16 chiffres hexadécimaux.
         */
        for (int j = 0; j < 16 && pos > 0; j++) {

            pos--;

            uint64_t v = valeur_hex(chaine[pos]);
            valeur |= (v << decalage);
            decalage += 4;
        }

        tab[mot] = valeur;
    }
}


/* ---------------------------------------------------------- */
/* Affiche un entier représenté par plusieurs uint64_t        */
/* ---------------------------------------------------------- */

void ecrire_entier(const uint64_t *e, size_t nb_mots)
{
    unsigned int i;
for (i = nb_mots; i > 0; i--)
        printf("%016" PRIx64, e[i - 1]);
}



/* ---------------------------------------------------------- */
/* Compare deux grands entiers                                */
/* ---------------------------------------------------------- */

int compare(const uint64_t *a,
            const uint64_t *b,
            size_t nb_mots)
{
    for (size_t i = 0; i < nb_mots; i++) {

        if (a[i] != b[i])
            return 0;
    }

    return 1;
}


/* ---------------------------------------------------------- */
/* Libération du tableau de données                           */
/* ---------------------------------------------------------- */

void liberer_donnees(Donnee *donnees, size_t n)
{
    if (donnees == NULL)
        return;

    for (size_t i = 0; i < n; i++) {
        free(donnees[i].a);
        free(donnees[i].c);
    }

    free(donnees);
}


/* ---------------------------------------------------------- */
/* Lecture du fichier                                         */
/* ---------------------------------------------------------- */

Donnee *lire_donnees(const char *nom_fic)
{
    FILE *f = fopen(nom_fic, "r");

    if (f == NULL) {
        perror("fopen");
        return NULL;
    }

    unsigned int total_lignes = 10;
    unsigned int num_ligne = 0;

    Donnee *tableau =
        malloc(total_lignes * sizeof(Donnee));

    /*
     * 256 bits = 64 caractères hexadécimaux
     * 64 bits  = 16 caractères
     * 320 bits = 80 caractères
     */
    char chaine_a[65];
    char chaine_b[17];
    char chaine_c[81];

    while (fscanf(f,"%64s %16s %80s",chaine_a,chaine_b,chaine_c) == 3) {
            tableau[num_ligne].a =calloc(NB_MOTS_OP, sizeof(uint64_t));
            tableau[num_ligne].c =calloc(NB_MOTS_OP+1, sizeof(uint64_t));
            chaine_vers_entier(chaine_a,tableau[num_ligne].a,NB_MOTS_OP);
            tableau[num_ligne].b = (uint64_t)strtoull(chaine_b, NULL, 16);
            chaine_vers_entier(chaine_c,tableau[num_ligne].c,NB_MOTS_OP+1);
            num_ligne++;
    }

    fclose(f);
    return tableau;
}

/* ---------------------------------------------------------- */
/* Multiplication 256 bits × 64 bits                          */
/* résultat = 320 bits                                       */
/* ---------------------------------------------------------- */

uint64_t *multiplie(const uint64_t *a, uint64_t b)
{
    uint64_t *resultat = calloc(NB_MOTS_OP+1, sizeof(uint64_t));

/* A COMPLETER */

    return resultat;
}

int main(void)
{
    const char *nom_fichier = "donnees.txt";

    Donnee *donnees = lire_donnees(nom_fichier);

    unsigned int i, nb_erreurs;
    uint64_t *calcul;

    nb_erreurs = 0;

    for (i = 0; i < 10; i++) {

        calcul =multiplie(donnees[i].a,donnees[i].b);
        printf("Test %d\n", i + 1);
        printf("a        = 0x");
        ecrire_entier(donnees[i].a, NB_MOTS_OP);
        printf("\n");
        printf("b        = 0x%016" PRIx64 "\n",donnees[i].b);
        printf("attendu  = 0x");
        ecrire_entier(donnees[i].c, NB_MOTS_OP+1);
        printf("\n");
        printf("calcul   = 0x");
        ecrire_entier(calcul, NB_MOTS_OP+1);
        printf("\n");

        if (compare(calcul,donnees[i].c,NB_MOTS_OP+1)) {
            printf("Résultat : OK\n");
        }
        else {
            printf("Résultat : ERREUR\n");
            nb_erreurs++;
        }
        printf("\n");
        free(calcul);
    }

    
    printf("---------------------------------\n");

    if (nb_erreurs == 0) {
        printf("Tous les tests sont corrects\n");
    }
    else {
        printf("%d erreur(s) sur 10 test(s).\n",nb_erreurs);
    }

    liberer_donnees(donnees,10);

    return EXIT_SUCCESS;
}