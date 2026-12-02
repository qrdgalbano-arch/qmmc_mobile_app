from typing import List, Optional
from fastapi import FastAPI, Depends, HTTPException
from fastapi.middleware.gzip import GZipMiddleware
from pydantic import BaseModel
from sqlalchemy.orm import Session

from models import SessionLocal, Patient, ExerciseSessionLog, InjuryReport, init_db
from auth import hash_password, verify_password, create_access_token, get_current_patient_code

app = FastAPI(title="QMMC PTCare Standalone Mobile Backend", version="2.1.0")
app.add_middleware(GZipMiddleware, minimum_size=500)


def get_db():
    db = SessionLocal()
    try:
        yield db
    finally:
        db.close()


@app.on_event("startup")
def startup_seed():
    init_db()
    db = SessionLocal()
    try:
        if not db.query(Patient).filter(Patient.patient_code == "QMMC-2026-001").first():
            db.add(
                Patient(
                    patient_code="QMMC-2026-001",
                    full_name="Juan Dela Cruz",
                    password_hash=hash_password("ptcare123"),
                )
            )
            db.commit()
    finally:
        db.close()


class LoginRequest(BaseModel):
    patient_code: str
    password: str


class SessionCreate(BaseModel):
    exercise_name: str
    set_number: int = 1
    reps_completed: int
    duration_seconds: int
    pain_score: Optional[int] = None


class InjuryCreate(BaseModel):
    body_areas: str
    description: str
    pain_score: Optional[int] = None


class BatchSyncRequest(BaseModel):
    sessions: List[SessionCreate] = []
    injuries: List[InjuryCreate] = []


@app.get("/health")
def health():
    return {"status": "ok", "version": "2.1.0", "mode": "standalone-sqlite"}


@app.post("/auth/login")
def login(payload: LoginRequest, db: Session = Depends(get_db)):
    patient = db.query(Patient).filter(Patient.patient_code == payload.patient_code).first()
    if not patient or not verify_password(payload.password, patient.password_hash):
        raise HTTPException(status_code=401, detail="Invalid patient code or password")
    return {
        "access_token": create_access_token(patient.patient_code),
        "token_type": "bearer",
        "patient_code": patient.patient_code,
        "full_name": patient.full_name,
    }


@app.get("/patient/me")
def get_profile(
    patient_code: str = Depends(get_current_patient_code),
    db: Session = Depends(get_db),
):
    patient = db.query(Patient).filter(Patient.patient_code == patient_code).first()
    if not patient:
        raise HTTPException(status_code=404, detail="Patient not found")
    return {
        "patient_code": patient.patient_code,
        "full_name": patient.full_name,
        "attending_therapist": patient.attending_therapist,
        "diagnosis_title": patient.diagnosis_title,
        "diagnosis_notes": patient.diagnosis_notes,
        "hospital_department": patient.hospital_department,
        "contact_phone": patient.contact_phone,
        "contact_hours": patient.contact_hours,
    }


@app.post("/sessions")
def log_session(
    payload: SessionCreate,
    patient_code: str = Depends(get_current_patient_code),
    db: Session = Depends(get_db),
):
    entry = ExerciseSessionLog(patient_code=patient_code, **payload.model_dump())
    db.add(entry)
    db.commit()
    db.refresh(entry)
    return {"id": entry.id, "status": "saved"}


@app.post("/injuries")
def report_injury(
    payload: InjuryCreate,
    patient_code: str = Depends(get_current_patient_code),
    db: Session = Depends(get_db),
):
    entry = InjuryReport(patient_code=patient_code, **payload.model_dump())
    db.add(entry)
    db.commit()
    db.refresh(entry)
    return {"id": entry.id, "status": "saved"}


@app.post("/sync/batch")
def sync_batch(
    payload: BatchSyncRequest,
    patient_code: str = Depends(get_current_patient_code),
    db: Session = Depends(get_db),
):
    for s in payload.sessions:
        db.add(ExerciseSessionLog(patient_code=patient_code, **s.model_dump()))
    for inj in payload.injuries:
        db.add(InjuryReport(patient_code=patient_code, **inj.model_dump()))
    db.commit()
    return {
        "synced_sessions": len(payload.sessions),
        "synced_injuries": len(payload.injuries),
    }
