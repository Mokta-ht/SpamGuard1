import json
from contextlib import asynccontextmanager
from pathlib import Path
from typing import Annotated, Any

import joblib
from fastapi import FastAPI, Request
from pydantic import BaseModel, Field, field_validator


ROOT_DIR = Path(__file__).resolve().parents[1]
MODEL_PATH = ROOT_DIR / "ml" / "modele" / "spam_model.joblib"
METRICS_PATH = ROOT_DIR / "ml" / "modele" / "metrics.json"


@asynccontextmanager
async def lifespan(app: FastAPI):
    if not MODEL_PATH.is_file() or not METRICS_PATH.is_file():
        raise RuntimeError(
            "Model artifacts are missing. Run `python ml/train.py` before starting the API."
        )
    app.state.model = joblib.load(MODEL_PATH)
    app.state.metrics = json.loads(METRICS_PATH.read_text(encoding="utf-8"))
    yield


app = FastAPI(title="SpamGuard API", version="1.0.0", lifespan=lifespan)


class AnalysisRequest(BaseModel):
    texte: Annotated[str, Field(min_length=1, max_length=1000)]

    @field_validator("texte", mode="before")
    @classmethod
    def strip_text(cls, value: Any) -> Any:
        return value.strip() if isinstance(value, str) else value


@app.get("/api/sante")
def health() -> dict[str, str]:
    return {"statut": "ok"}


@app.get("/api/modele")
def model_info(request: Request) -> dict[str, Any]:
    return request.app.state.metrics


@app.post("/api/analyser")
def analyze(payload: AnalysisRequest, request: Request) -> dict[str, Any]:
    model = request.app.state.model
    prediction = str(model.predict([payload.texte])[0])
    spam_index = list(model.classes_).index("spam")
    probability_spam = float(model.predict_proba([payload.texte])[0][spam_index])
    return {
        "spam": prediction == "spam",
        "label": prediction,
        "probabilite_spam": probability_spam,
    }


if __name__ == "__main__":
    import uvicorn

    uvicorn.run("api.main:app", host="0.0.0.0", port=8000, reload=True)