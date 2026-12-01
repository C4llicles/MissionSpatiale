---
---

## Mission Spatiale - Projet L3 Informatique

Ce projet est réalisé dans le cadre de nos études en licence d'informatique. Il consiste à modéliser des missions spatiales et les différents éléments qui les entourent : équipages, zones à explorer et engins d'exploration.

Développé en Java, il met l'accent sur la programmation orientée objet, notamment à travers l'utilisation de l'héritage.

## Fonctionnalités

- Simulation de missions spatiales
- Persistance des rapports de mission avec Hibernate et une base H2
- Tests automatisés avec JUnit

## Prérequis

- JDK 17 ou version ultérieure
- Apache Maven

## Lancement

Depuis la racine du dépôt, compiler le projet puis lancer la simulation :

```shell
mvn -f ./spatiale/pom.xml clean package
mvn -f ./spatiale/pom.xml exec:java -Dexec.mainClass=spatiale.app.Main
```

La classe principale est `spatiale.app.Main`. La base H2 est enregistrée dans `data/astro.mv.db` lorsque les commandes sont lancées depuis la racine du dépôt.

## Tests

Depuis la racine du dépôt, lancer les tests avec :

```shell
mvn -f ./spatiale/pom.xml test
```
