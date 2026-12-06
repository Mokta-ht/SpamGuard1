# Réponses aux questions de cours

## Étape 1 — Évaluation du modèle

1. Un modèle qui répond toujours `ham` aurait une exactitude de `4 825 / 5 572`, soit environ **86,6 %**, car 4 825 messages du dataset sont légitimes. Cette exactitude est trompeuse : le modèle ne détecterait aucun spam et son rappel pour la classe `spam` serait de 0 %.

2. Pour un filtre anti-arnaque, un faux négatif est généralement le plus grave : une arnaque classée comme message légitime peut atteindre l’utilisateur. Il faut donc surveiller en priorité le rappel de la classe `spam`, tout en suivant aussi la précision et le F1 pour mesurer les fausses alertes.

## Étape 5 — Historique

Lorsque l’application est complètement fermée, l’historique conservé uniquement dans le repository singleton est perdu. Le singleton ne vit que tant que le processus Android reste en mémoire; il ne sauvegarde pas les données sur le stockage de l’appareil.

Pour conserver l’historique après fermeture ou redémarrage, il faut enregistrer les analyses dans un stockage persistant. Une base locale Room/SQLite convient à une liste d’analyses structurées; le repository peut charger les entrées au démarrage et répercuter les ajouts et suppressions dans cette base.
