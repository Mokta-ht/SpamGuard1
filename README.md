# SpamGuard

Détection de SMS frauduleux : modèle scikit-learn + API FastAPI + app Android
(TP Sup'Ptic, Licence 3).

## 1. Entraîner le modèle

```powershell
python -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install -r requirements.txt
python ml/train.py
```

## 2. Lancer l'API

```powershell
python -m uvicorn api.main:app --reload --host 0.0.0.0 --port 8000
```

Documentation : http://localhost:8000/docs

Les endpoints disponibles sont `GET /api/sante`, `GET /api/modele` et
`POST /api/analyser`.

## 3. Lancer l'app

Ouvrir le dossier `android/` dans Android Studio, démarrer un émulateur ou un
téléphone Android, puis lancer l'application.

Pour l'émulateur, l'API doit être accessible via `http://10.0.2.2:8000/`.

## Résultats obtenus (jeu de test)

| Modèle | Exactitude | Précision spam | Rappel spam | F1 spam |
|---|---:|---:|---:|---:|
| Naive Bayes | 98,57 % | 100,00 % | 89,26 % | 94,33 % |
| Régression logistique | 98,30 % | 94,52 % | 92,62 % | 93,56 % |

Le modèle retenu par `ml/train.py` est celui ayant le meilleur F1 sur la classe
`spam`. Les métriques actuelles sont enregistrées dans
`ml/modele/metrics.json`.

## Captures

| Analyse (arnaque) | Analyse (fiable) | Historique | Modèle |
|---|---|---|---|
| ![](captures/spam.png) | ![](captures/fiable.png) | ![](captures/historique.png) | ![](captures/modele.png) |

## Données

Almeida, T. & Hidalgo, J. (2011). SMS Spam Collection [Dataset].
UCI Machine Learning Repository.
https://doi.org/10.24432/C5CC84 - licence CC BY 4.0

## Auteurs

- MOKTAR HAMAN TCHIOUTO (étudiant B)
- DOUKNA ISRAEL SALEM (étudiant A)
