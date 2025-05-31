"""
main.py
───────
FastAPI microservice that loads the trained Logistic Regression model
and exposes a /score-riders endpoint.

Spring Boot calls this with a list of available rider candidates.
The model returns a probability score for each rider + recommends the best one.

Start with:
    uvicorn main:app --port 8000 --reload
"""

import os
import numpy as np
import joblib
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field
from typing import List

app = FastAPI(
    title="Smart Rider Assignment Microservice",
    description=(
        "Scores available delivery partners for a given order using a "
        "Logistic Regression model trained on historical assignment outcomes. "
        "Returns a probability score (0-1) per rider: higher = better assignment."
    ),
    version="1.0.0",
)

MODEL_PATH = "model.pkl"
if not os.path.exists(MODEL_PATH):
    raise RuntimeError(
        "model.pkl not found. Run: python generate_data.py && python train.py"
    )

model = joblib.load(MODEL_PATH)
print("✅ Assignment model loaded successfully.")


class RiderCandidate(BaseModel):
    delivery_id: int = Field(..., description="Primary key of the delivery_partner row")

    proximity_score: float = Field(
        ..., ge=0.0, le=1.0,
        description="1 = closest to restaurant, 0 = farthest. Normalize across candidates."
    )
    acceptance_rate: float = Field(
        ..., ge=0.0, le=1.0,
        description="Fraction of orders this rider historically accepted (0–1)."
    )
    speed_score: float = Field(
        ..., ge=0.0, le=1.0,
        description="Normalized avg delivery speed. 1 = fastest among all riders."
    )
    freshness_score: float = Field(
        ..., ge=0.0, le=1.0,
        description="Inverse of workload. 1 = 0 deliveries today, 0 = max deliveries today."
    )


class ScoreRequest(BaseModel):
    order_id: int = Field(..., description="The order being assigned")
    candidates: List[RiderCandidate] = Field(
        ..., min_length=1, description="All available, non-rejected riders"
    )


class ScoredRider(BaseModel):
    delivery_id: int
    assignment_score: float = Field(..., description="Probability of good assignment (0–1)")
    recommended: bool = Field(..., description="True for the single best-scoring rider")


class ScoreResponse(BaseModel):
    order_id: int
    best_delivery_id: int
    scores: List[ScoredRider]


@app.post("/score-riders", response_model=ScoreResponse)
def score_riders(request: ScoreRequest):
    """
    Accepts a list of available rider candidates for a given order.
    Returns a score for each and flags the recommended assignment.
    Spring Boot picks up best_delivery_id and assigns it.
    """
    feature_matrix = [
        [
            c.proximity_score,
            c.acceptance_rate,
            c.speed_score,
            c.freshness_score,
        ]
        for c in request.candidates
    ]

    probabilities = model.predict_proba(feature_matrix)[:, 1]

    best_idx = int(np.argmax(probabilities))
    best_id  = request.candidates[best_idx].delivery_id

    scored = [
        ScoredRider(
            delivery_id=c.delivery_id,
            assignment_score=round(float(prob), 4),
            recommended=(c.delivery_id == best_id),
        )
        for c, prob in zip(request.candidates, probabilities)
    ]

    scored.sort(key=lambda r: r.assignment_score, reverse=True)

    return ScoreResponse(
        order_id=request.order_id,
        best_delivery_id=best_id,
        scores=scored,
    )


@app.get("/health")
def health():
    return {
        "status": "ok",
        "model":  "LogisticRegression v1",
        "data":   "synthetic (1000 samples)",
        "note":   "Will be retrained on real data after 100+ orders",
    }


@app.get("/")
def root():
    return {
        "service": "Smart Rider Assignment",
        "docs":    "/docs",
        "health":  "/health",
    }
