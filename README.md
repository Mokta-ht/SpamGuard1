# SpamGuard

SpamGuard classifies English SMS messages as `ham` (legitimate) or `spam`.
Its training data is the SMS Spam Collection in `ml/data/SMSSpamCollection`.

## Setup

From the repository root, create and activate a virtual environment, then install
the dependencies:

```powershell
python -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install -r requirements.txt
```

## Train the model

```powershell
python ml/train.py
```

Training compares Multinomial Naive Bayes and balanced Logistic Regression
using the spam-class F1 score. It writes the selected pipeline to
`ml/modele/spam_model.joblib` and its evaluation results to
`ml/modele/metrics.json`.

## Run the API

Train the model first, then start the FastAPI development server:

```powershell
python -m uvicorn api.main:app --reload
```

The API is available at `http://127.0.0.1:8000`:

- `GET /api/sante` reports service health.
- `GET /api/modele` returns the saved evaluation metrics.
- `POST /api/analyser` accepts `{"texte": "..."}` (1–1,000 characters).

Example request:

```json
{"texte": "Congratulations! You have won a free prize"}
```

The analysis response contains `spam`, `label` (`spam` or `ham`), and
`probabilite_spam`. The bundled dataset is English, so French messages may not
be classified as reliably.
