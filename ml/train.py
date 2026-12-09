import json
from datetime import datetime, timezone
from pathlib import Path

import joblib
import pandas as pd
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.linear_model import LogisticRegression
from sklearn.metrics import (
    classification_report,
    confusion_matrix,
    f1_score,
)
from sklearn.model_selection import train_test_split
from sklearn.naive_bayes import MultinomialNB
from sklearn.pipeline import Pipeline


ROOT_DIR = Path(__file__).resolve().parents[1]
DATA_PATH = ROOT_DIR / "ml" / "data" / "SMSSpamCollection"
MODEL_DIR = ROOT_DIR / "ml" / "modele"
MODEL_PATH = MODEL_DIR / "spam_model.joblib"
METRICS_PATH = MODEL_DIR / "metrics.json"


def load_dataset() -> pd.DataFrame:
    if not DATA_PATH.is_file():
        raise FileNotFoundError(f"Dataset not found: {DATA_PATH}")

    data = pd.read_csv(
        DATA_PATH,
        sep="\t",
        header=None,
        names=["label", "text"],
        encoding="utf-8",
    )
    if data.empty or data[["label", "text"]].isna().any().any():
        raise ValueError(f"Dataset contains missing labels or messages: {DATA_PATH}")

    unexpected_labels = set(data["label"].unique()) - {"ham", "spam"}
    if unexpected_labels:
        raise ValueError(f"Unexpected dataset labels: {sorted(unexpected_labels)}")
    return data


def build_pipeline(classifier: object) -> Pipeline:
    return Pipeline(
        [
            (
                "tfidf",
                TfidfVectorizer(
                    lowercase=True,
                    ngram_range=(1, 2),
                    min_df=2,
                ),
            ),
            ("classifier", classifier),
        ]
    )


def main() -> None:
    data = load_dataset()
    X_train, X_test, y_train, y_test = train_test_split(
        data["text"],
        data["label"],
        test_size=0.2,
        random_state=42,
        stratify=data["label"],
    )

    candidates = {
        "MultinomialNB": build_pipeline(MultinomialNB(alpha=0.1)),
        "LogisticRegression": build_pipeline(
            LogisticRegression(
                max_iter=1000,
                class_weight="balanced",
                random_state=42,
            )
        ),
    }

    results = {}
    for name, pipeline in candidates.items():
        pipeline.fit(X_train, y_train)
        predictions = pipeline.predict(X_test)
        results[name] = {
            "pipeline": pipeline,
            "predictions": predictions,
            "f1_spam": float(f1_score(y_test, predictions, pos_label="spam")),
        }

    best_name = max(results, key=lambda name: results[name]["f1_spam"])
    best = results[best_name]
    predictions = best["predictions"]
    report = classification_report(
        y_test,
        predictions,
        labels=["ham", "spam"],
        output_dict=True,
        zero_division=0,
    )
    matrix = confusion_matrix(y_test, predictions, labels=["ham", "spam"])

    MODEL_DIR.mkdir(parents=True, exist_ok=True)
    joblib.dump(best["pipeline"], MODEL_PATH)

    metrics = {
        "model": best_name,
        "date_entrainement": datetime.now(timezone.utc).isoformat(timespec="seconds"),
        "f1_spam": best["f1_spam"],
        "dataset_size": int(len(data)),
        "nb_entrainement": int(len(X_train)),
        "nb_test": int(len(X_test)),
        "class_distribution": {
            label: int(count) for label, count in data["label"].value_counts().items()
        },
        "classification_report": report,
        "confusion_matrix": {
            "labels": ["ham", "spam"],
            "values": matrix.tolist(),
        },
    }
    METRICS_PATH.write_text(
        json.dumps(metrics, ensure_ascii=False, indent=2),
        encoding="utf-8",
    )

    print(f"Dataset: {len(data)} messages")
    print(f"Selected model: {best_name} (spam F1={best['f1_spam']:.4f})")
    print("Classification report:")
    print(
        classification_report(
            y_test,
            predictions,
            labels=["ham", "spam"],
            zero_division=0,
        )
    )
    print("Confusion matrix (rows=true, columns=predicted; labels=ham, spam):")
    print(matrix)
    print(f"Saved model: {MODEL_PATH}")
    print(f"Saved metrics: {METRICS_PATH}")


if __name__ == "__main__":
    main()
