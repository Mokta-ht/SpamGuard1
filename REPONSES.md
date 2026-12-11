# Réponses aux questions de cours

**Nom de l'étudiant : MOKTAR HAMAN TCHIOUTO**

## Étape 1 — Évaluation du modèle

1. Un modèle qui répond toujours `ham` aurait une exactitude de `4 825 / 5 572`, soit environ **86,6 %**, car 4 825 messages du dataset sont légitimes. Cette exactitude est trompeuse : le modèle ne détecterait aucun spam et son rappel pour la classe `spam` serait de 0 %.

2. Pour un filtre anti-arnaque, un faux négatif est généralement le plus grave : une arnaque classée comme message légitime peut atteindre l’utilisateur. Il faut donc surveiller en priorité le rappel de la classe `spam`, tout en suivant aussi la précision et le F1 pour mesurer les fausses alertes.

## Étape 5 — Historique

Lorsque l’application est complètement fermée, l’historique conservé uniquement dans le repository singleton est perdu. Le singleton ne vit que tant que le processus Android reste en mémoire; il ne sauvegarde pas les données sur le stockage de l’appareil.

Pour conserver l’historique après fermeture ou redémarrage, il faut enregistrer les analyses dans un stockage persistant. Une base locale Room/SQLite convient à une liste d’analyses structurées; le repository peut charger les entrées au démarrage et répercuter les ajouts et suppressions dans cette base.

## Étape 4 — Test d'un SMS d'arnaque en français

J'ai testé l'application avec des SMS d'arnaque formulés en français. Le modèle
utilise le dataset SMS Spam Collection, principalement composé de messages
anglais, donc il ne garantit pas une traduction ou une localisation fiable du
vocabulaire français. Les termes français spécifiques à une arnaque peuvent
être inconnus du vocabulaire TF-IDF, ce qui peut produire une probabilité plus
faible ou une mauvaise classification. Pour améliorer ce cas, il faudrait
ajouter des données SMS françaises étiquetées, puis réentraîner le modèle.

## Partie finale — Intégration de l'API hébergée

### A — Routes de l'API

Réponses vérifiées sur `https://spamguard.sikapal.org` le 9 décembre 2026.

| Méthode | URL | Corps envoyé (JSON) | HTTP | Réponse (JSON) |
|---|---|---|---:|---|
| GET | `/api/sante` | Aucun | 200 | `{"statut":"ok"}` |
| GET | `/api/modele` | Aucun | 200 | `{"algorithme":"Naive Bayes","exactitude":0.9874,"precision_spam":0.9927,"rappel_spam":0.9128,"f1_spam":0.951,"nb_entrainement":4459,"nb_test":1115,"date_entrainement":"2026-11-11 19:17"}` |
| POST | `/api/analyser` | `{"texte":"Congratulations! You have won a free prize. Click here to claim your reward now."}` | 200 | `{"spam":true,"label":"spam","probabilite_spam":0.9998}` |
| POST | `/api/analyser` (texte vide) | `{"texte":""}` | 422 | `{"status":422,"message":"Le texte doit contenir entre 1 et 1000 caractères."}` |

L'interface Retrofit est `ApiService.java`; la réponse d'analyse est la classe
`ReponseAnalyse.java`.

### D — Comprendre les erreurs réseau

Les erreurs DNS et TLS dépendent de la version Android, du réseau et de l'état
de la résolution DNS. Les messages ci-dessous sont les causes/types attendus;
le message précis est désormais celui fourni par l'exception et visible dans
l'application et Logcat.

| Situation | Méthode | Message ou exception attendue | Explication |
|---|---|---|---|
| Téléphone en mode avion | `onFailure` | `UnknownHostException : Unable to resolve host "spamguard.sikapal.org": No address associated with hostname` (observé sur le téléphone) | Le mode avion coupe l'accès réseau et le nom du serveur ne peut pas être résolu. |
| Faute de frappe dans le domaine | `onFailure` | `UnknownHostException` | Le nom d'hôte ne peut pas être résolu par DNS. |
| URL `http://` au lieu de `https://` | `onFailure` | `UnknownServiceException` (trafic HTTP en clair refusé) | Android bloque par défaut le trafic HTTP non chiffré. |
| Route `api/sant` | `onResponse` | `Erreur HTTP 404 : {"detail":"Not Found"}` | Le serveur est joint, mais la route n'existe pas. |
| Texte composé uniquement d'espaces, sans validation côté app | `onResponse` | `Erreur HTTP 422 : {"status":422,"message":"Le texte doit contenir entre 1 et 1000 caractères."}` | L'API supprime les espaces, puis refuse le texte devenu vide. |

La valeur correcte de l'URL de base se termine par `/`. Sans ce caractère,
Retrofit refuse de construire le client avec `IllegalArgumentException` :
`baseUrl must end in /`.

Captures prises sur le téléphone réel :

- Serveur en ligne et détection du spam : [captures/test-api-en-ligne-moktar.jpeg](captures/test-api-en-ligne-moktar.jpeg)
- Mode avion et serveur hors ligne : [captures/test-api-hors-ligne-moktar.jpeg](captures/test-api-hors-ligne-moktar.jpeg)
