# benchmark-java-collection-alternatives

## Sommaire

- [Description](#description)
- [Environnement](#environnement)
- [Prérequis](#prérequis)
- [Installation](#installation)
- [Exécution des benchmarks](#exécution-des-benchmarks)
- [Résultats](#résultats)
  - [fastutil](#fastutil)
    - [HashSet vs IntOpenHashSet](#hashset-vs-intopenhashset)
    - [ArrayList vs IntArrayList](#arraylist-vs-intarraylist)
    - [HashMap vs Int2IntOpenHashMap](#hashmap-vs-int2intopenhashmap)
  - [agrona](#agrona)
    - [ArrayList vs Agrona IntArrayList](#arraylist-vs-agrona-intarraylist)
    - [HashMap vs Agrona Int2IntHashMap](#hashmap-vs-agrona-int2inthashmap)
    - [HashSet vs Agrona IntHashSet](#hashset-vs-agrona-inthashset)
  - [eclipse-collections](#eclipse-collections)
    - [HashSet vs Eclipse IntHashSet](#hashset-vs-eclipse-inthashset)
    - [ArrayList vs Eclipse IntArrayList](#arraylist-vs-eclipse-intarraylist)
    - [HashMap vs MutableIntIntMap](#hashmap-vs-mutableintintmap)
  - [HPPC](#hppc)
    - [HashMap vs IntIntMap](#hashmap-vs-intintmap)
    - [ArrayList vs HPPC IntArrayList](#arraylist-vs-hppc-intarraylist)
    - [HashSet vs HPPC IntHashSet](#hashset-vs-hppc-inthashset)
  - [Chronicle Map](#chronicle-map)
    - [HashMap vs ChronicleMap](#hashmap-vs-chroniclemap)

---

## Description

Ce dépôt contient des benchmarks JMH (Java Microbenchmark Harness) comparant les performances des collections standards de java.util avec leurs équivalents optimisés ([fastutil](https://github.com/vigna/fastutil), [agrona](https://github.com/aeron-io/agrona), [eclipse-collections](https://github.com/eclipse-collections/eclipse-collections), [HPPC](https://github.com/carrotsearch/hppc), [Chronicle Map](https://github.com/OpenHFT/Chronicle-Map)).

Opérations testées : `add`/`put`, `get`/`contains`, `remove` et `iterate`.

## Environnement

- **OS** : Win10
- **CPU** : i7-7700HQ
- **RAM** : 32GB
- **JDK** : 21
- **JMH** : 1.37

## Prérequis

- Java 21
- Maven 3.6.3 ou plus (ou utiliser le wrapper)

## Installation

- Cloner le répôt:

```bash
git clone https://github.com/Hogwai/benchmark-java-collection-alternatives.git
```

- Télécharger les dépendances:

```bash
mvn clean install
```

## Exécution des benchmarks

### Ligne de commande

```bash
mvn clean package && java -jar target/benchmarks.jar
```

### Intellij

Pour lancer les benchmarks directement depuis intellij, il est nécessaire d'installer le plugin [JMH Java Microbenchmark Harness](https://plugins.jetbrains.com/plugin/7529-jmh-java-microbenchmark-harness)

## Résultats

### fastutil

Les temps sont en microsecondes (µs/op), mesurés avec JMH (5 itérations d'échauffement, 5 itérations de mesure, 2 forks).

#### HashSet vs IntOpenHashSet

Les tableaux ci-dessous présentent les résultats du benchmark comparant `java.util.HashSet<Integer>` et `it.unimi.dsi.fastutil.ints.IntOpenHashSet` pour les opérations `add`, `contains`, `remove` et `iterate`.

##### Opération `add`

| Taille   | java.util.HashSet (µs/op) | fastutil.IntOpenHashSet (µs/op) | Gain (rapport) |
|----------|---------------------------|---------------------------------|----------------|
| 100      | 1,750 ± 0,098             | 0,359 ± 0,021                   | ~4,87x         |
| 1000     | 17,030 ± 0,211            | 3,180 ± 0,207                   | ~5,35x         |
| 10 000   | 142,175 ± 7,993           | 52,269 ± 8,926                  | ~2,72x         |
| 100 000  | 2000,463 ± 76,154         | 739,544 ± 30,210                | ~2,70x         |

##### Opération `contains`

| Taille   | java.util.HashSet (µs/op) | fastutil.IntOpenHashSet (µs/op) | Gain (rapport) |
|----------|---------------------------|---------------------------------|----------------|
| 100      | 0,216 ± 0,020             | 0,104 ± 0,005                   | ~2,08x         |
| 1000     | 2,870 ± 0,400             | 1,035 ± 0,065                   | ~2,77x         |
| 10 000   | 28,112 ± 3,126            | 12,116 ± 0,740                  | ~2,32x         |
| 100 000  | 290,259 ± 28,938          | 189,197 ± 10,495                | ~1,53x         |

##### Opération `remove`

| Taille   | java.util.HashSet (µs/op) | fastutil.IntOpenHashSet (µs/op) | Gain (rapport) |
|----------|---------------------------|---------------------------------|----------------|
| 100      | 2,875                     | 1,167                           | ~2,46x         |
| 1000     | 33,531                    | 13,221                          | ~2,54x         |
| 10 000   | 342,808                   | 331,707                         | ~1,03x         |
| 100 000  | 5806,998                  | 3603,997                        | ~1,61x         |

##### Opération `iterate`

| Taille   | java.util.HashSet (µs/op) | fastutil.IntOpenHashSet (µs/op) | Gain (rapport) |
|----------|---------------------------|---------------------------------|----------------|
| 100      | 0,525                     | 0,119                           | ~4,41x         |
| 1000     | 9,483                     | 0,927                           | ~10,23x        |
| 10 000   | 80,566                    | 37,088                          | ~2,17x         |
| 100 000  | 1351,383                  | 952,769                         | ~1,42x         |

##### Observations

- **add** : `IntOpenHashSet` est **2,7 à 5,3x plus rapide**, avec un gain maximal à 1000 éléments.
- **contains** : `IntOpenHashSet` est **1,5 à 2,8x plus rapide**, avec un avantage décroissant pour les grandes tailles.
- **remove** : `IntOpenHashSet` est **1,03 à 2,54x plus rapide**, avec les meilleurs gains aux petites tailles et des performances quasi identiques à 10 000 éléments.
- **iterate** : `IntOpenHashSet` est **1,42 à 10,23x plus rapide**, avec un gain remarquable de ~10x à 1 000 éléments.

#### ArrayList vs IntArrayList

Les tableaux ci-dessous présentent les résultats du benchmark comparant `java.util.ArrayList<Integer>` et `it.unimi.dsi.fastutil.ints.IntArrayList` pour les opérations `add`, `get`, `remove` et `iterate`.

##### Opération `add`

| Taille   | java.util.ArrayList (µs/op) | fastutil.IntArrayList (µs/op) | Gain (rapport) |
|----------|-----------------------------|-------------------------------|----------------|
| 100      | 0,474 ± 0,020               | 0,115 ± 0,011                 | ~4,12x         |
| 1000     | 5,160 ± 0,543               | 1,148 ± 0,054                 | ~4,49x         |
| 10 000   | 52,625 ± 2,441              | 12,416 ± 0,239                | ~4,24x         |
| 100 000  | 563,262 ± 17,496            | 108,858 ± 4,085               | ~5,17x         |

##### Opération `get`

| Taille   | java.util.ArrayList (µs/op) | fastutil.IntArrayList (µs/op) | Gain (rapport) |
|----------|-----------------------------|-------------------------------|----------------|
| 100      | 1,251 ± 0,098               | 1,222 ± 0,023                 | ~1,02x         |
| 1000     | 12,424 ± 0,320              | 12,194 ± 0,326                | ~1,02x         |
| 10 000   | 129,480 ± 5,467             | 129,017 ± 11,554              | ~1,00x         |
| 100 000  | 1622,351 ± 96,042           | 1811,133 ± 407,451            | ~0,90x         |

##### Opération `remove`

| Taille   | java.util.ArrayList (µs/op) | fastutil.IntArrayList (µs/op) | Gain (rapport) |
|----------|-----------------------------|-------------------------------|----------------|
| 100      | 0,275                       | 0,104                         | ~2,64x         |
| 1000     | 3,147                       | 1,054                         | ~2,99x         |
| 10 000   | 28,662                      | 11,234                        | ~2,55x         |
| 100 000  | 281,859                     | 120,243                       | ~2,34x         |

##### Opération `iterate`

| Taille   | java.util.ArrayList (µs/op) | fastutil.IntArrayList (µs/op) | Gain (rapport) |
|----------|-----------------------------|-------------------------------|----------------|
| 100      | 0,086                       | 0,024                         | ~3,58x         |
| 1000     | 0,836                       | 0,179                         | ~4,67x         |
| 10 000   | 8,252                       | 2,093                         | ~3,94x         |
| 100 000  | 93,657                      | 23,126                        | ~4,05x         |

##### Observations

- **add** : `IntArrayList` est **4 à 5x plus rapide**, avec un gain maximal à 100 000 éléments.
- **get** : Les performances sont **quasi identiques** (~1,0-1,02x), avec une légère variabilité à grande échelle où `ArrayList` peut être marginalement plus rapide.
- **remove** : `IntArrayList` est **2,34 à 2,99x plus rapide**, avec un avantage constant sur toutes les tailles.
- **iterate** : `IntArrayList` est **3,58 à 4,67x plus rapide**, avec le meilleur gain à 1 000 éléments.

#### HashMap vs Int2IntOpenHashMap

Les tableaux ci-dessous présentent les résultats du benchmark comparant `java.util.HashMap<Integer, Integer>` et `it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap` pour les opérations `put`, `get`, `remove` et `iterate`.

##### Opération `put`

| Taille   | java.util.HashMap (µs/op) | fastutil.Int2IntOpenHashMap (µs/op) | Gain (rapport) |
|----------|---------------------------|-------------------------------------|----------------|
| 100      | 1,837 ± 0,126             | 0,482 ± 0,028                       | ~3,81x         |
| 1000     | 19,235 ± 1,882            | 4,870 ± 0,206                       | ~3,95x         |
| 10 000   | 174,106 ± 6,519           | 76,930 ± 13,478                     | ~2,26x         |
| 100 000  | 2751,915 ± 375,027        | 1122,377 ± 112,861                  | ~2,45x         |

##### Opération `get`

| Taille   | java.util.HashMap (µs/op) | fastutil.Int2IntOpenHashMap (µs/op) | Gain (rapport) |
|----------|---------------------------|-------------------------------------|----------------|
| 100      | 1,420 ± 0,059             | 2,095 ± 0,089                       | ~0,68x         |
| 1000     | 19,008 ± 2,295            | 18,672 ± 0,557                      | ~1,02x         |
| 10 000   | 266,739 ± 19,672          | 208,464 ± 9,795                     | ~1,28x         |
| 100 000  | 6693,834 ± 1182,978       | 2468,793 ± 89,490                   | ~2,71x         |

##### Opération `remove`

| Taille   | java.util.HashMap (µs/op) | fastutil.Int2IntOpenHashMap (µs/op) | Gain (rapport) |
|----------|---------------------------|-------------------------------------|----------------|
| 100      | 2,815                     | 1,697                               | ~1,66x         |
| 1000     | 27,565                    | 24,462                              | ~1,13x         |
| 10 000   | 308,798                   | 371,287                             | ~0,83x         |
| 100 000  | 5749,331                  | 4814,876                            | ~1,19x         |

##### Opération `iterate`

| Taille   | java.util.HashMap (µs/op) | fastutil.Int2IntOpenHashMap (µs/op) | Gain (rapport) |
|----------|---------------------------|-------------------------------------|----------------|
| 100      | 0,384                     | 0,977                               | ~0,39x         |
| 1000     | 3,884                     | 9,634                               | ~0,40x         |
| 10 000   | 34,392                    | 210,628                             | ~0,16x         |
| 100 000  | 862,609                   | 1757,240                            | ~0,49x         |

##### Observations

- **put** : `Int2IntOpenHashMap` est **2,3 à 3,9x plus rapide**, avec un gain maximal à 1000 éléments.
- **get** : Résultats mitigés ; `HashMap` est plus rapide pour 100 éléments (~1,47x), mais `Int2IntOpenHashMap` devient **jusqu'à 2,7x plus rapide** à 100 000 éléments.
- **remove** : Résultats mitigés ; `Int2IntOpenHashMap` est **1,13 à 1,66x plus rapide** aux petites tailles, mais `HashMap` est plus rapide (~1,20x) à 10 000 éléments.
- **iterate** : `HashMap` est **nettement plus rapide** sur toutes les tailles (~2 à 6x), indiquant que `Int2IntOpenHashMap` a une itération plus lente.

### agrona

#### ArrayList vs Agrona IntArrayList

Les tableaux ci-dessous présentent les résultats du benchmark comparant `java.util.ArrayList<Integer>` et `org.agrona.collections.IntArrayList` pour les opérations `add`, `get`, `remove` et `iterate`.

##### Opération `add`

| Taille   | java.util.ArrayList (µs/op) | agrona.IntArrayList (µs/op) | Gain (rapport) |
|----------|-----------------------------|-----------------------------|----------------|
| 100      | 0,506 ± 0,031               | 0,113 ± 0,010               | ~4,48x         |
| 1000     | 5,126 ± 0,283               | 1,440 ± 0,332               | ~3,56x         |
| 10 000   | 57,441 ± 5,968              | 14,603 ± 1,973              | ~3,93x         |
| 100 000  | 584,322 ± 23,313            | 112,660 ± 5,952             | ~5,19x         |

##### Opération `get`

| Taille   | java.util.ArrayList (µs/op) | agrona.IntArrayList (µs/op) | Gain (rapport) |
|----------|-----------------------------|-----------------------------|----------------|
| 100      | 1,259 ± 0,043               | 1,361 ± 0,030               | ~0,93x         |
| 1000     | 12,540 ± 0,214              | 15,924 ± 2,070              | ~0,79x         |
| 10 000   | 127,313 ± 3,796             | 143,565 ± 8,570             | ~0,89x         |
| 100 000  | 1678,622 ± 147,345          | 1812,784 ± 69,776           | ~0,93x         |

##### Opération `remove`

| Taille   | java.util.ArrayList (µs/op) | agrona.IntArrayList (µs/op) | Gain (rapport) |
|----------|-----------------------------|-----------------------------|----------------|
| 100      | 0,260                       | 0,320                       | ~0,81x         |
| 1000     | 3,137                       | 6,427                       | ~0,49x         |
| 10 000   | 27,644                      | 64,859                      | ~0,43x         |
| 100 000  | 324,719                     | 612,336                     | ~0,53x         |

##### Opération `iterate`

| Taille   | java.util.ArrayList (µs/op) | agrona.IntArrayList (µs/op) | Gain (rapport) |
|----------|-----------------------------|-----------------------------|----------------|
| 100      | 0,081                       | 0,135                       | ~0,60x         |
| 1000     | 0,799                       | 3,142                       | ~0,25x         |
| 10 000   | 8,697                       | 34,312                      | ~0,25x         |
| 100 000  | 148,328                     | 341,120                     | ~0,43x         |

##### Observations

- **add** : `IntArrayList` est **3,56 à 5,19x plus rapide**, avec un gain maximal à 100 000 éléments.
- **get** : `ArrayList` est légèrement plus rapide (~0,79 à 0,93x), mais les différences sont faibles et dans les marges d'erreur.
- **remove** : `ArrayList` est **plus rapide** sur toutes les tailles (~1,2 à 2,3x), indiquant que l'`IntArrayList` d'Agrona a une suppression plus lente.
- **iterate** : `ArrayList` est **nettement plus rapide** (~2,3 à 4x), suggérant que l'`IntArrayList` d'Agrona a un surcoût d'itération plus élevé.

#### HashMap vs Agrona Int2IntHashMap

Les tableaux ci-dessous présentent les résultats du benchmark comparant `java.util.HashMap<Integer, Integer>` et `org.agrona.collections.Int2IntHashMap` pour les opérations `put`, `get`, `remove` et `iterate`.

##### Opération `put`

| Taille   | java.util.HashMap (µs/op) | agrona.Int2IntHashMap (µs/op) | Gain (rapport) |
|----------|---------------------------|-------------------------------|----------------|
| 100      | 1,888 ± 0,145             | 1,526 ± 0,103                 | ~1,24x         |
| 1000     | 21,514 ± 2,826            | 16,841 ± 1,456                | ~1,28x         |
| 10 000   | 192,646 ± 19,421          | 135,527 ± 12,900              | ~1,42x         |
| 100 000  | 3041,915 ± 1165,324       | 4571,294 ± 516,363            | ~0,67x         |

##### Opération `get`

| Taille   | java.util.HashMap (µs/op) | agrona.Int2IntHashMap (µs/op) | Gain (rapport) |
|----------|---------------------------|-------------------------------|----------------|
| 100      | 1,581 ± 0,115             | 2,077 ± 0,070                 | ~0,76x         |
| 1000     | 20,204 ± 1,313            | 25,864 ± 2,908                | ~0,78x         |
| 10 000   | 306,371 ± 36,816          | 611,495 ± 869,572             | ~0,50x         |
| 100 000  | 7610,090 ± 2464,821       | 4157,502 ± 644,385            | ~1,83x         |

##### Opération `remove`

| Taille   | java.util.HashMap (µs/op) | agrona.Int2IntHashMap (µs/op) | Gain (rapport) |
|----------|---------------------------|-------------------------------|----------------|
| 100      | 2,813                     | 6,944                         | ~0,41x         |
| 1000     | 29,222                    | 124,804                       | ~0,23x         |
| 10 000   | 351,066                   | 819,778                       | ~0,43x         |
| 100 000  | 5180,561                  | 8770,938                      | ~0,59x         |

##### Opération `iterate`

| Taille   | java.util.HashMap (µs/op) | agrona.Int2IntHashMap (µs/op) | Gain (rapport) |
|----------|---------------------------|-------------------------------|----------------|
| 100      | 0,378                     | 0,709                         | ~0,53x         |
| 1000     | 3,929                     | 19,063                        | ~0,21x         |
| 10 000   | 37,541                    | 279,883                       | ~0,13x         |
| 100 000  | 801,980                   | 3781,081                      | ~0,21x         |

##### Observations

- **put** : `Int2IntHashMap` est **1,24 à 1,42x plus rapide** pour les tailles 100 à 10 000, mais **~1,5x plus lent** à 100 000 éléments, avec une variabilité élevée.
- **get** : `HashMap` est plus rapide (~1,3-2x) pour 100 à 10 000 éléments, mais `Int2IntHashMap` est **~1,83x plus rapide** à 100 000 éléments.
- **remove** : `HashMap` est **nettement plus rapide** sur toutes les tailles (~1,7 à 4,3x), indiquant que `Int2IntHashMap` a des suppressions coûteuses.
- **iterate** : `HashMap` est **beaucoup plus rapide** sur toutes les tailles (~1,9 à 7,5x), avec le plus grand écart à 10 000 éléments.

#### HashSet vs Agrona IntHashSet

Les tableaux ci-dessous présentent les résultats du benchmark comparant `java.util.HashSet<Integer>` et `org.agrona.collections.IntHashSet` pour les opérations `add`, `contains`, `remove` et `iterate`.

##### Opération `add`

| Taille   | java.util.HashSet (µs/op) | agrona.IntHashSet (µs/op) | Gain (rapport) |
|----------|---------------------------|---------------------------|----------------|
| 100      | 2,218                     | 0,974                     | ~2,28x         |
| 1000     | 20,388                    | 8,534                     | ~2,39x         |
| 10 000   | 199,048                   | 116,288                   | ~1,71x         |
| 100 000  | 8676,784                  | 2678,657                  | ~3,24x         |

##### Opération `contains`

| Taille   | java.util.HashSet (µs/op) | agrona.IntHashSet (µs/op) | Gain (rapport) |
|----------|---------------------------|---------------------------|----------------|
| 100      | 0,473                     | 0,361                     | ~1,31x         |
| 1000     | 6,235                     | 3,807                     | ~1,64x         |
| 10 000   | 60,453                    | 99,472                    | ~0,61x         |
| 100 000  | 1007,752                  | 915,926                   | ~1,10x         |

##### Opération `remove`

| Taille   | java.util.HashSet (µs/op) | agrona.IntHashSet (µs/op) | Gain (rapport) |
|----------|---------------------------|---------------------------|----------------|
| 100      | 3,004                     | 1,845                     | ~1,63x         |
| 1000     | 38,006                    | 32,288                    | ~1,18x         |
| 10 000   | 416,545                   | 453,023                   | ~0,92x         |
| 100 000  | 9039,726                  | 6121,754                  | ~1,48x         |

##### Opération `iterate`

| Taille   | java.util.HashSet (µs/op) | agrona.IntHashSet (µs/op) | Gain (rapport) |
|----------|---------------------------|---------------------------|----------------|
| 100      | 0,506                     | 0,431                     | ~1,17x         |
| 1000     | 9,724                     | 7,630                     | ~1,27x         |
| 10 000   | 73,733                    | 129,823                   | ~0,57x         |
| 100 000  | 1360,261                  | 1679,892                  | ~0,81x         |

##### Observations

- **add** : `IntHashSet` est **1,71 à 3,24x plus rapide**, avec le meilleur gain à 100 000 éléments.
- **contains** : Résultats mitigés ; `IntHashSet` est plus rapide à 100 et 1 000 (~1,31-1,64x) mais plus lent à 10 000 (~0,61x) et quasi identique à 100 000 (~1,10x).
- **remove** : `IntHashSet` est **1,18 à 1,63x plus rapide** aux petites tailles, mais légèrement plus lent à 10 000 (~0,92x) et plus rapide à 100 000 (~1,48x).
- **iterate** : Résultats mitigés ; `IntHashSet` est légèrement plus rapide à 100-1 000 (~1,17-1,27x) mais plus lent à 10 000-100 000 (~0,57-0,81x).

### eclipse-collections

#### HashSet vs Eclipse IntHashSet

Les tableaux ci-dessous présentent les résultats du benchmark comparant `java.util.HashSet<Integer>` et `org.eclipse.collections.impl.set.mutable.primitive.IntHashSet` pour les opérations `add`, `contains`, `remove` et `iterate`.

##### Opération `add`

| Taille   | java.util.HashSet (µs/op) | Eclipse IntHashSet (µs/op) | Gain (rapport) |
|----------|---------------------------|----------------------------|----------------|
| 100      | 1,823 ± 0,190             | 0,494 ± 0,160              | ~3,69x         |
| 1000     | 23,480 ± 6,174            | 8,385 ± 2,312              | ~2,80x         |
| 10 000   | 231,990 ± 91,308          | 95,981 ± 4,390             | ~2,42x         |
| 100 000  | 4253,353 ± 5232,318       | 1605,101 ± 71,214          | ~2,65x         |

##### Opération `contains`

| Taille   | java.util.HashSet (µs/op) | Eclipse IntHashSet (µs/op) | Gain (rapport) |
|----------|---------------------------|----------------------------|----------------|
| 100      | 0,494 ± 0,057             | 0,346 ± 0,167              | ~1,43x         |
| 1000     | 5,620 ± 0,420             | 8,005 ± 2,673              | ~0,70x         |
| 10 000   | 66,996 ± 21,513           | 65,854 ± 5,298             | ~1,02x         |
| 100 000  | 1316,742 ± 230,694        | 1195,077 ± 44,682          | ~1,10x         |

##### Opération `remove`

| Taille   | java.util.HashSet (µs/op) | Eclipse IntHashSet (µs/op) | Gain (rapport) |
|----------|---------------------------|----------------------------|----------------|
| 100      | 3,113                     | 0,893                      | ~3,49x         |
| 1000     | 39,094                    | 13,140                     | ~2,98x         |
| 10 000   | 375,817                   | 273,286                    | ~1,38x         |
| 100 000  | 6372,883                  | 3499,655                   | ~1,82x         |

##### Opération `iterate`

| Taille   | java.util.HashSet (µs/op) | Eclipse IntHashSet (µs/op) | Gain (rapport) |
|----------|---------------------------|----------------------------|----------------|
| 100      | 0,465                     | 0,179                      | ~2,60x         |
| 1000     | 9,988                     | 1,317                      | ~7,59x         |
| 10 000   | 88,745                    | 95,370                     | ~0,93x         |
| 100 000  | 1356,300                  | 934,559                    | ~1,45x         |

##### Observations

- **add** : `IntHashSet` est **2,42 à 3,69x plus rapide**, avec un gain maximal à 100 éléments. Les performances restent solides à grande échelle malgré une variabilité élevée pour `HashSet` à 100 000.
- **contains** : Résultats mitigés ; `IntHashSet` est plus rapide (~1,43x) à 100 éléments, mais plus lent (~0,70x) à 1000. Les performances sont quasi identiques à 10 000 et 100 000 (~1,02-1,10x).
- **remove** : `IntHashSet` est **1,38 à 3,49x plus rapide**, avec le plus fort avantage aux petites tailles (~3,49x à 100 éléments).
- **iterate** : `IntHashSet` est **jusqu'à 7,59x plus rapide** à 1 000 éléments, mais quasi identique à 10 000 (~0,93x) et modérément plus rapide à 100 000 (~1,45x).

#### ArrayList vs Eclipse IntArrayList

Les tableaux ci-dessous présentent les résultats du benchmark comparant `java.util.ArrayList<Integer>` et `org.eclipse.collections.impl.list.mutable.primitive.IntArrayList` pour les opérations `add`, `get`, `remove` et `iterate`.

##### Opération `add`

| Taille   | java.util.ArrayList (µs/op) | Eclipse IntArrayList (µs/op) | Gain (rapport) |
|----------|-----------------------------|------------------------------|----------------|
| 100      | 0,501 ± 0,030               | 0,121 ± 0,012                | ~4,14x         |
| 1000     | 5,288 ± 0,448               | 1,325 ± 0,102                | ~3,99x         |
| 10 000   | 57,737 ± 4,016              | 14,139 ± 0,655               | ~4,08x         |
| 100 000  | 587,736 ± 65,289            | 181,133 ± 155,147            | ~3,24x         |

##### Opération `get`

| Taille   | java.util.ArrayList (µs/op) | Eclipse IntArrayList (µs/op) | Gain (rapport) |
|----------|-----------------------------|------------------------------|----------------|
| 100      | 1,326 ± 0,057               | 1,356 ± 0,116                | ~0,98x         |
| 1000     | 12,806 ± 0,305              | 13,208 ± 0,600               | ~0,97x         |
| 10 000   | 136,481 ± 14,400            | 139,395 ± 7,133              | ~0,98x         |
| 100 000  | 1692,195 ± 40,706           | 2055,078 ± 1042,478          | ~0,82x         |

##### Opération `remove`

| Taille   | java.util.ArrayList (µs/op) | Eclipse IntArrayList (µs/op) | Gain (rapport) |
|----------|-----------------------------|------------------------------|----------------|
| 100      | 0,270                       | 0,352                        | ~0,77x         |
| 1000     | 2,955                       | 3,858                        | ~0,77x         |
| 10 000   | 27,813                      | 40,377                       | ~0,69x         |
| 100 000  | 296,726                     | 355,973                      | ~0,83x         |

##### Opération `iterate`

| Taille   | java.util.ArrayList (µs/op) | Eclipse IntArrayList (µs/op) | Gain (rapport) |
|----------|-----------------------------|------------------------------|----------------|
| 100      | 0,082                       | 0,022                        | ~3,73x         |
| 1000     | 0,772                       | 0,177                        | ~4,36x         |
| 10 000   | 7,349                       | 2,002                        | ~3,67x         |
| 100 000  | 115,076                     | 21,628                       | ~5,32x         |

##### Observations

- **add** : `IntArrayList` est **3,24 à 4,14x plus rapide**, avec un gain constant pour les petites et moyennes tailles, mais légèrement réduit à 100 000 éléments en raison d'une variabilité élevée.
- **get** : Les performances sont **quasi identiques** (~0,97-0,98x) pour 100 à 10 000 éléments, avec `ArrayList` légèrement plus rapide (~1,22x) à 100 000.
- **remove** : `ArrayList` est **légèrement plus rapide** sur toutes les tailles (~1,2 à 1,45x), indiquant que l'`IntArrayList` d'Eclipse a une suppression plus lente.
- **iterate** : `IntArrayList` est **3,67 à 5,32x plus rapide**, avec le meilleur gain à 100 000 éléments.

#### HashMap vs MutableIntIntMap

Les tableaux ci-dessous présentent les résultats du benchmark comparant `java.util.HashMap<Integer, Integer>` et `org.eclipse.collections.impl.map.mutable.primitive.IntIntHashMap` pour les opérations `put`, `get`, `remove` et `iterate`.

##### Opération `put`

| Taille   | java.util.HashMap (µs/op) | Eclipse IntIntHashMap (µs/op) | Gain (rapport) |
|----------|---------------------------|-------------------------------|----------------|
| 100      | 2,077 ± 0,319             | 0,626 ± 0,038                 | ~3,32x         |
| 1000     | 21,543 ± 1,554            | 6,531 ± 0,574                 | ~3,30x         |
| 10 000   | 185,059 ± 13,089          | 65,336 ± 6,458                | ~2,83x         |
| 100 000  | 2657,581 ± 198,832        | 649,039 ± 100,905             | ~4,09x         |

##### Opération `get`

| Taille   | java.util.HashMap (µs/op) | Eclipse IntIntHashMap (µs/op) | Gain (rapport) |
|----------|---------------------------|-------------------------------|----------------|
| 100      | 1,768 ± 0,360             | 1,505 ± 0,140                 | ~1,17x         |
| 1000     | 20,620 ± 1,656            | 14,014 ± 0,273                | ~1,47x         |
| 10 000   | 312,758 ± 58,560          | 148,900 ± 3,901               | ~2,10x         |
| 100 000  | 7274,169 ± 1086,437       | 2318,541 ± 919,592            | ~3,14x         |

##### Opération `remove`

| Taille   | java.util.HashMap (µs/op) | Eclipse IntIntHashMap (µs/op) | Gain (rapport) |
|----------|---------------------------|-------------------------------|----------------|
| 100      | 2,574                     | 1,130                         | ~2,28x         |
| 1000     | 28,663                    | 13,196                        | ~2,17x         |
| 10 000   | 327,668                   | 119,519                       | ~2,74x         |
| 100 000  | 5547,759                  | 1237,273                      | ~4,48x         |

##### Opération `iterate`

| Taille   | java.util.HashMap (µs/op) | Eclipse IntIntHashMap (µs/op) | Gain (rapport) |
|----------|---------------------------|-------------------------------|----------------|
| 100      | 0,365                     | 0,137                         | ~2,66x         |
| 1000     | 3,382                     | 1,074                         | ~3,15x         |
| 10 000   | 37,805                    | 19,798                        | ~1,91x         |
| 100 000  | 771,414                   | 196,404                       | ~3,93x         |

##### Observations

- **put** : `IntIntHashMap` est **2,83 à 4,09x plus rapide**, avec un gain croissant à grande échelle (~4,09x à 100 000).
- **get** : `IntIntHashMap` est **1,17 à 3,14x plus rapide**, avec un avantage marqué à 100 000 éléments (~3,14x).
- **remove** : `IntIntHashMap` est **2,17 à 4,48x plus rapide**, avec des gains croissants aux grandes tailles (~4,48x à 100 000).
- **iterate** : `IntIntHashMap` est **1,91 à 3,93x plus rapide**, avec des gains constants sur toutes les tailles.

### HPPC

#### HashMap vs IntIntMap

Les tableaux ci-dessous présentent les résultats du benchmark comparant `java.util.HashMap<Integer, Integer>` et `com.carrotsearch.hppc.IntIntMap` pour les opérations `put`, `get`, `remove` et `iterate`.

##### Opération `put`

| Taille   | java.util.HashMap (µs/op) | HPPC IntIntMap (µs/op) | Gain (rapport) |
|----------|---------------------------|-------------------------|----------------|
| 100      | 1,638 ± 0,055             | 0,446 ± 0,021           | ~3,67x         |
| 1000     | 19,249 ± 3,597            | 4,283 ± 0,188           | ~4,49x         |
| 10 000   | 165,626 ± 5,211           | 81,990 ± 6,833          | ~2,02x         |
| 100 000  | 2434,032 ± 150,374        | 1129,027 ± 193,418      | ~2,16x         |

##### Opération `get`

| Taille   | java.util.HashMap (µs/op) | HPPC IntIntMap (µs/op) | Gain (rapport) |
|----------|---------------------------|-------------------------|----------------|
| 100      | 1,485 ± 0,086             | 2,142 ± 0,206           | ~0,69x         |
| 1000     | 18,945 ± 1,188            | 19,654 ± 1,181          | ~0,96x         |
| 10 000   | 261,256 ± 19,658          | 243,807 ± 48,121        | ~1,07x         |
| 100 000  | 6408,282 ± 1846,067       | 2939,504 ± 589,022      | ~2,18x         |

##### Opération `remove`

| Taille   | java.util.HashMap (µs/op) | HPPC IntIntMap (µs/op) | Gain (rapport) |
|----------|---------------------------|-------------------------|----------------|
| 100      | 2,831                     | 2,688                   | ~1,05x         |
| 1000     | 28,187                    | 39,446                  | ~0,71x         |
| 10 000   | 333,040                   | 456,858                 | ~0,73x         |
| 100 000  | 5708,995                  | 8687,697                | ~0,66x         |

##### Opération `iterate`

| Taille   | java.util.HashMap (µs/op) | HPPC IntIntMap (µs/op) | Gain (rapport) |
|----------|---------------------------|-------------------------|----------------|
| 100      | 0,417                     | 1,189                   | ~0,35x         |
| 1000     | 3,629                     | 16,995                  | ~0,21x         |
| 10 000   | 34,763                    | 176,830                 | ~0,20x         |
| 100 000  | 888,441                   | 3718,645                | ~0,24x         |

##### Observations

- **put** : `IntIntMap` est **2,02 à 4,49x plus rapide**, avec un gain maximal à 1000 éléments (~4,49x) mais plus modéré à grande échelle (~2,16x).
- **get** : Résultats mitigés ; `HashMap` est plus rapide à petite échelle (~1,45x à 100 éléments), mais `IntIntMap` prend l'avantage à 100 000 (~2,18x).
- **remove** : `HashMap` est **plus rapide** pour les tailles 1 000+ (~1,4 à 1,5x), avec des performances quasi identiques à 100 éléments.
- **iterate** : `HashMap` est **nettement plus rapide** sur toutes les tailles (~2,9 à 5,1x), indiquant que le `IntIntMap` HPPC a un surcoût d'itération élevé.

#### ArrayList vs HPPC IntArrayList

Les tableaux ci-dessous présentent les résultats du benchmark comparant `java.util.ArrayList<Integer>` et `com.carrotsearch.hppc.IntArrayList` pour les opérations `add`, `get`, `remove` et `iterate`.

##### Opération `add`

| Taille   | java.util.ArrayList (µs/op) | HPPC IntArrayList (µs/op) | Gain (rapport) |
|----------|-----------------------------|---------------------------|----------------|
| 100      | 0,508                       | 0,111                     | ~4,58x         |
| 1000     | 6,861                       | 1,333                     | ~5,15x         |
| 10 000   | 66,908                      | 13,451                    | ~4,97x         |
| 100 000  | 629,840                     | 139,298                   | ~4,52x         |

##### Opération `get`

| Taille   | java.util.ArrayList (µs/op) | HPPC IntArrayList (µs/op) | Gain (rapport) |
|----------|-----------------------------|---------------------------|----------------|
| 100      | 1,338                       | 1,349                     | ~0,99x         |
| 1000     | 13,666                      | 12,322                    | ~1,11x         |
| 10 000   | 130,178                     | 122,383                   | ~1,06x         |
| 100 000  | 1736,610                    | 1646,761                  | ~1,05x         |

##### Opération `remove`

| Taille   | java.util.ArrayList (µs/op) | HPPC IntArrayList (µs/op) | Gain (rapport) |
|----------|-----------------------------|---------------------------|----------------|
| 100      | 0,295                       | 0,371                     | ~0,80x         |
| 1000     | 3,061                       | 3,716                     | ~0,82x         |
| 10 000   | 27,431                      | 36,431                    | ~0,75x         |
| 100 000  | 305,568                     | 352,036                   | ~0,87x         |

##### Opération `iterate`

| Taille   | java.util.ArrayList (µs/op) | HPPC IntArrayList (µs/op) | Gain (rapport) |
|----------|-----------------------------|---------------------------|----------------|
| 100      | 0,089                       | 0,209                     | ~0,43x         |
| 1000     | 0,794                       | 3,832                     | ~0,21x         |
| 10 000   | 7,775                       | 40,143                    | ~0,19x         |
| 100 000  | 86,177                      | 399,791                   | ~0,22x         |

##### Observations

- **add** : `IntArrayList` est **4,52 à 5,15x plus rapide**, avec un gain très constant sur toutes les tailles.
- **get** : Les performances sont **quasi identiques** (~0,99-1,11x), avec un léger avantage pour HPPC aux grandes tailles.
- **remove** : `ArrayList` est **légèrement plus rapide** sur toutes les tailles (~1,15 à 1,33x).
- **iterate** : `ArrayList` est **nettement plus rapide** (~2,3 à 5,2x), indiquant que le `IntArrayList` HPPC a un surcoût d'itération élevé.

#### HashSet vs HPPC IntHashSet

Les tableaux ci-dessous présentent les résultats du benchmark comparant `java.util.HashSet<Integer>` et `com.carrotsearch.hppc.IntHashSet` pour les opérations `add`, `contains`, `remove` et `iterate`.

##### Opération `add`

| Taille   | java.util.HashSet (µs/op) | HPPC IntHashSet (µs/op) | Gain (rapport) |
|----------|---------------------------|--------------------------|----------------|
| 100      | 2,015                     | 0,411                    | ~4,90x         |
| 1000     | 20,087                    | 3,631                    | ~5,53x         |
| 10 000   | 167,843                   | 64,506                   | ~2,60x         |
| 100 000  | 8561,337                  | 972,934                  | ~8,80x         |

##### Opération `contains`

| Taille   | java.util.HashSet (µs/op) | HPPC IntHashSet (µs/op) | Gain (rapport) |
|----------|---------------------------|--------------------------|----------------|
| 100      | 0,475                     | 0,246                    | ~1,93x         |
| 1000     | 6,133                     | 2,781                    | ~2,21x         |
| 10 000   | 74,047                    | 76,220                   | ~0,97x         |
| 100 000  | 1011,087                  | 663,199                  | ~1,52x         |

##### Opération `remove`

| Taille   | java.util.HashSet (µs/op) | HPPC IntHashSet (µs/op) | Gain (rapport) |
|----------|---------------------------|--------------------------|----------------|
| 100      | 3,305                     | 2,350                    | ~1,41x         |
| 1000     | 37,292                    | 35,877                   | ~1,04x         |
| 10 000   | 413,642                   | 398,844                  | ~1,04x         |
| 100 000  | 6198,517                  | 5220,989                 | ~1,19x         |

##### Opération `iterate`

| Taille   | java.util.HashSet (µs/op) | HPPC IntHashSet (µs/op) | Gain (rapport) |
|----------|---------------------------|--------------------------|----------------|
| 100      | 0,538                     | 0,591                    | ~0,91x         |
| 1000     | 9,889                     | 16,928                   | ~0,58x         |
| 10 000   | 78,715                    | 139,409                  | ~0,56x         |
| 100 000  | 1347,971                  | 2306,722                 | ~0,58x         |

##### Observations

- **add** : `IntHashSet` est **2,60 à 8,80x plus rapide**, avec un gain remarquable de ~8,80x à 100 000 éléments.
- **contains** : `IntHashSet` est **1,52 à 2,21x plus rapide** sur la plupart des tailles, avec des performances quasi identiques à 10 000 (~0,97x).
- **remove** : `IntHashSet` est **légèrement plus rapide** sur toutes les tailles (~1,04 à 1,41x), avec le meilleur gain à 100 éléments.
- **iterate** : `HashSet` est **plus rapide** sur toutes les tailles (~1,1 à 1,8x), indiquant que le `IntHashSet` HPPC a un surcoût d'itération plus élevé.

### Chronicle Map

#### HashMap vs ChronicleMap

Les tableaux ci-dessous présentent les résultats du benchmark comparant `java.util.HashMap<Integer, Integer>` et `net.openhft.chronicle.map.ChronicleMap` pour les opérations `put`, `get`, `remove` et `iterate`.

> TODO - Résultats en attente
