# Irrigation par capteurs et seuils

Application web en microservices qui décide automatiquement quand arroser une parcelle, à partir de l'humidité du sol mesurée par des capteurs.

**Couple (sujet, filière) : Sujet 1, Irrigation par capteurs et seuils / Olivier**

## Contrat de personnalisation

| Élément | Choix pour la filière Olivier |
|---|---|
| Parcelle | Oliveraie (exemple : « Oliveraie Nord ») |
| Mesure utilisée | Humidité du sol, en % |
| Seuils de démonstration | min 25 %, max 45 % |
| Événement propre à la filière | `StressHydriqueOlivier` |
| Déclenchement | Humidité sous 15 % pendant 3 mesures de suite |
| Effet | Irrigation enregistre une alerte pour la parcelle |

Les pourcentages sont des valeurs de démonstration. Les seuils sont réglables pour chaque parcelle.

## Services

| Projet | Port | Rôle |
|---|---|---|
| EurekaServer | 9095 | Annuaire des services |
| ConfigServer | 9999 | Configuration centralisée |
| Gateway | 9090 | Point d'entrée unique, filtre de journalisation |
| GestionCapteurs | 9091 | Capteurs et mesures (base `capteurs`) |
| GestionIrrigation | 9092 | Parcelles, décisions et arrosages (base `irrigation`) |
| irrigation-front | 4200 | Interface Angular, qui appelle uniquement la Gateway |

La configuration des services est dans un dépôt séparé : [irrigation-config](https://github.com/marwa-mejdoub11/irrigation-config).

## Mécanisme principal : l'hystérésis

| Humidité | Arrosage arrêté | Arrosage en cours |
|---|---|---|
| Sous le seuil min | DEMARRER | CONSERVER |
| Entre les deux seuils | CONSERVER | CONSERVER |
| Au seuil max ou au-dessus | CONSERVER | ARRETER |

L'écart entre les deux seuils évite les démarrages et arrêts répétés.

Deux sécurités complètent la règle :

- **Arrêt automatique** : un arrosage qui dépasse la durée maximale de la parcelle est arrêté (statut `INTERROMPUE`), même si aucune mesure n'arrive plus. Contrôle toutes les 30 secondes.
- **Délai minimal** entre deux arrosages d'une même parcelle.

La règle est couverte par 6 tests unitaires (`HysteresisTest`).

## Communication

- **Synchrone** : Irrigation appelle Capteurs avec OpenFeign, via Eureka, pour lire les dernières mesures.
- **Asynchrone** : Capteurs publie des événements dans RabbitMQ, Irrigation les reçoit et agit automatiquement.

### Événements RabbitMQ

Exchange : `capteurs.mesures` (type topic)

| Événement | Clé de routage | Queue | Effet dans Irrigation |
|---|---|---|---|
| `MesureEnregistree` | `mesure.humidite.v1` | `irrigation.mesures` | Décision d'arrosage |
| `StressHydriqueOlivier` | `stress.olivier.v1` | `irrigation.stress` | Enregistrement d'une alerte |

`MesureEnregistree`, version 1 :

```json
{
  "eventId": "526675a3-8015-46e6-a241-893b77d41872",
  "type": "MesureEnregistree",
  "version": 1,
  "dateEmission": "2026-12-30T12:03:02",
  "capteurId": 1,
  "parcelleId": 1,
  "valeur": 29.0,
  "unite": "%",
  "dateMesure": "2026-12-30T12:03:02"
}
```

`StressHydriqueOlivier`, version 1 (événement propre à la filière) :

```json
{
  "eventId": "0b9d3c1e-7a52-4f0e-9c1b-5d8e2f6a4b10",
  "type": "StressHydriqueOlivier",
  "version": 1,
  "dateEmission": "2026-12-30T22:32:19",
  "capteurId": 1,
  "parcelleId": 1,
  "humidite": 12.0,
  "seuilCritique": 15.0
}
```

### Fiabilité

- **Idempotence** : les `eventId` traités sont enregistrés. Un message reçu deux fois est ignoré.
- **Retry puis DLQ** : après 3 nouveaux essais, un message en erreur part dans `irrigation.mesures.dlq` (exchange `irrigation.dlx`).
- **Mesures en retard** : une mesure de plus de 15 minutes, ou plus ancienne que la dernière connue, ne déclenche aucune décision.

## Scénario de résilience

Quand Capteurs est indisponible :

1. Irrigation réessaie 3 fois (retry).
2. Il utilise ensuite la dernière mesure connue, valable 15 minutes (fallback).
3. Si au moins 50 % des derniers appels échouent, avec 5 appels au minimum, le circuit breaker s'ouvre pendant 30 secondes.
4. Une fois la mesure expirée, aucune décision n'est prise.

L'état du circuit est visible sur `http://localhost:9092/actuator/circuitbreakers`.

## Interface

| Page | Contenu |
|---|---|
| Tableau de bord | Humidité, seuils, arrosage en cours et dernière alerte, rafraîchis toutes les 10 secondes. Bandeau « Mode secours » si Capteurs est indisponible |
| Parcelles | Ajout, modification, suppression |
| Capteurs | Ajout, modification, suppression, simulation d'une mesure |
| Historique | Arrosages, volume total et alertes par parcelle |

## Technologies

Java 17, Spring Boot 4, Spring Cloud (Config, Eureka, Gateway, OpenFeign), Resilience4j, RabbitMQ, MySQL, Angular 21, Nginx, Docker.

## Lancer avec Docker

Prérequis : Docker, JDK 17 ou plus, Node.js 24.

1. Copier `.env.example` en `.env` et choisir les mots de passe (lettres et chiffres). `.env` n'est jamais envoyé sur GitHub.
2. Construire les projets :

```bat
construire.cmd
```

3. Lancer les 9 conteneurs :

```bash
docker compose up -d --build
```

| Adresse | Contenu |
|---|---|
| `http://localhost:4200` | Interface |
| `http://localhost:9095` | Eureka |
| `http://localhost:15672` | RabbitMQ |

Arrêter : `docker compose down`. Les données restent dans les volumes Docker.

Chaque service a sa propre base MySQL, dans son propre conteneur. Les adresses et les mots de passe sont donnés par des variables d'environnement, avec des valeurs par défaut pour le lancement local.

## Lancer en développement

Prérequis : MySQL sur le port 3306 (utilisateur `root` sans mot de passe) et RabbitMQ :

```bash
docker run -d --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:4-management
```

Démarrer dans cet ordre : EurekaServer, ConfigServer, Gateway, GestionCapteurs, GestionIrrigation. Puis l'interface :

```bash
cd irrigation-front
npm install
npm start
```

## Exemples de requêtes

| Méthode | Adresse | Rôle |
|---|---|---|
| POST | `http://localhost:9090/capteurs/capteur/` | Ajouter un capteur |
| POST | `http://localhost:9090/capteurs/mesure/` | Envoyer une mesure |
| POST | `http://localhost:9090/irrigation/parcelle/` | Ajouter une parcelle |
| POST | `http://localhost:9090/irrigation/action/evaluer/1` | Évaluer la parcelle 1 |
| GET | `http://localhost:9090/irrigation/action/parcelle/1` | Historique des arrosages |
| GET | `http://localhost:9090/irrigation/alerte/parcelle/1` | Alertes de stress hydrique |
