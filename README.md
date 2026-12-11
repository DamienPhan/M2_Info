# M2_Info
Cours et TP du master 2 Informatique, Toulon 2026-27

| Cours | Contenu |
|---|---|
| `DRI` | Données et Recherche d'Information : XML, recherche d'information, ELK, LLM, RAG |
| `DeepLearning` | TP 1 à 3 |
| `IA_Symbolique` | Logique propositionnelle (Java) |
| `IA_Connexionniste` | Perceptron (Python) |
| `Arithmetique_Crypto` | Multiplication de grands entiers, Montgomery (C, Python) |

## Organisation
- Un dossier par cours, un sous-dossier par TP : `Cours/TP1`, `Cours/TP2`...
- Un seul venv pour tous les cours, dans `.venv`, décrit par `requirements.txt`
- Les TP LLM de DRI tournent sur Google Colab et installent eux-mêmes leurs dépendances

```bash
python3 -m venv .venv            # une seule fois
source .venv/bin/activate
pip install -r requirements.txt
```

Les données, les modèles et le venv restent en local.
