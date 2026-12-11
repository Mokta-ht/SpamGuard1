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

## 3. Utiliser l'API hébergée et lancer l'app

L'application Android utilise l'API publique `https://spamguard.sikapal.org/`.
Le serveur doit être accessible depuis le réseau du téléphone; aucun serveur
local sur le PC n'est nécessaire. Les appels Retrofit gardent les mêmes routes
et modèles JSON, seule l'URL de base change.

Ouvrir le dossier `android/` dans Android Studio, connecter un téléphone ou
lancer un émulateur, puis lancer l'application. Pour compiler depuis PowerShell :

```powershell
cd android
.\gradlew.bat :app:assembleDebug
```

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

### Tests sur téléphone réel — API hébergée

Testés sur un téléphone Android connecté par USB :

- **Serveur en ligne** : l'API répond et l'arnaque est détectée.
- **Mode avion** : l'état passe hors ligne et l'exception réseau est affichée.

| Serveur en ligne | Mode avion |
|---|---|
| ![Serveur en ligne et spam détecté](captures/test-api-en-ligne-moktar.jpeg) | ![Serveur hors ligne en mode avion](captures/test-api-hors-ligne-moktar.jpeg) |

## Données

Almeida, T. & Hidalgo, J. (2011). SMS Spam Collection [Dataset].
UCI Machine Learning Repository.
https://doi.org/10.24432/C5CC84 - licence CC BY 4.0

## Auteurs

- MOKTAR HAMAN TCHIOUTO (étudiant B)
- DOUKNA ISRAEL SALEM (étudiant A)

## Questions de compréhension — API hébergée

**Nom : MOKTAR HAMAN TCHIOUTO**

1. **Pourquoi une seule ligne Java a-t-elle changé ?** Retrofit encapsule
   l'adresse de l'API dans son URL de base. Les routes, les formats JSON et les
   modèles restent identiques; le Repository et le ViewModel ne dépendent pas
   de l'adresse du serveur.
2. **Pourquoi `10.0.2.2` ne fonctionne-t-il pas sur un vrai téléphone ?** Cette
   adresse spéciale est une passerelle de l'émulateur Android vers le PC hôte.
   Un téléphone réel doit joindre une adresse du réseau local, ou le serveur
   public.
3. **Quelle différence entre `onFailure` et HTTP 404/422 ?** `onFailure`
   signifie qu'aucune réponse HTTP exploitable n'a été reçue (DNS, connexion,
   TLS ou délai dépassé). Une réponse 404 ou 422 est bien une réponse du serveur
   et passe par `onResponse`; son code et son corps d'erreur sont affichés.
4. **Pourquoi `network_security_config.xml` n'est-il plus nécessaire ?** L'API
   utilise HTTPS. Android autorise HTTPS par défaut; le fichier ne servait qu'à
   autoriser le trafic HTTP local en clair.
