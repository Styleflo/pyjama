# Pyjama

<p align="center">
  <img src="src/main/resources/static/logo_light.svg" alt="Pyjama logo" width="200"/>
</p>

**Pyjama** est un compilateur écrit en Java pour un sous-langage de Python (MiniPython). Il transforme du code source MiniPython en LLVM IR, qui peut ensuite être interprété ou compilé en assembleur natif. Le projet inclut également une interface web interactive.

## Table des matières

1. [Introduction](#introduction)
2. [Équipe](#équipe)
3. [Fonctionnalités](#fonctionnalités)
4. [Prérequis](#prérequis)
5. [Installation](#installation)
6. [Utilisation](#utilisation)
7. [Exemples](#exemples)
8. [Tests](#tests)

---

## Introduction

Pyjama prend en charge un sous-ensemble de Python incluant :

- Les **fonctions** (`def`, `return`)
- Les **structures de contrôle** (`if`/`else`, `for ... in range(...)`)
- Les **opérations arithmétiques et comparaisons** (`+`, `-`, `*`, `//`, `%`, `==`, `!=`, `<`, `<=`, `>`, `>=`)
- L'affichage avec `print`
- Les types **entiers**, **chaînes de caractères** et **booléens**

La chaîne de compilation se déroule en plusieurs étapes :

```
Source MiniPython → Lexer → Parser (LL1) → AST → Table des symboles (TDS) → LLVM IR → Assembleur
```

## Équipe

- Zoé Le Gleut
- Hippolyte Cosserat
- Ely Martouret
- Florian Touraine

## Fonctionnalités

- **Analyse lexicale** : tokenisation du code source MiniPython
- **Analyse syntaxique LL1** : vérification de la grammaire et construction de l'AST
- **Table des symboles** : gestion de la portée des variables et des fonctions
- **Génération LLVM IR** : production de code intermédiaire LLVM
- **Interface web** : éditeur en ligne avec coloration syntaxique, visualisation de l'AST et exécution du code compilé

## Prérequis

- **Java 21** ou supérieur
- **Gradle** (le wrapper `gradlew` est inclus dans le projet)
- **LLVM** (`lli` et `llc`) pour l'exécution et la compilation du code généré

## Installation

Cloner le dépôt et construire le projet :

```bash
git clone https://github.com/hcosserat/pyjama.git
cd pyjama
./gradlew build
```

## Utilisation

### Lancer l'interface web

```bash
./gradlew bootRun
```

L'interface est ensuite accessible à l'adresse [http://localhost:8080](http://localhost:8080).

Elle permet de :
- Saisir du code MiniPython dans un éditeur avec coloration syntaxique
- Visualiser l'AST généré
- Obtenir le code LLVM IR correspondant
- Exécuter le programme directement depuis le navigateur

### API REST

Le compilateur expose également une API REST :

| Endpoint | Méthode | Description |
|---|---|---|
| `/api/parse` | `POST` | Analyse le code source et retourne l'AST et le LLVM IR |
| `/api/execute-llvm` | `POST` | Exécute du code LLVM IR avec `lli` |
| `/api/compile-llvm` | `POST` | Compile du code LLVM IR en assembleur avec `llc` |

## Exemples

Les exemples se trouvent dans le répertoire `examples/`.

### Suite de Fibonacci

```python
def fibonacci(n):
    if n <= 1:
        return n

    f_n_1 = fibonacci(n-1)
    f_n_2 = fibonacci(n-2)
    return f_n_1 + f_n_2

limit = 20
for i in range(limit):
    fib_value = fibonacci(i)
    print(fib_value)
```

### Factorielle et coefficients binomiaux

```python
def fact(x):
    if x == 0:
        return 1
    fact_x_1 = fact(x-1)
    return fact_x_1 * x

def bino(k, n):
    fact_n = fact(n)
    fact_k = fact(k)
    fact_n_k = fact(n-k)
    return fact_n // (fact_n_k * fact_k)

a = bino(4, 10)
print(a)
```

## Tests

Pour lancer les tests :

```bash
./gradlew test
```

