from datetime import datetime
from sqlalchemy import Column, Integer, String, Float, Boolean, DateTime, Text, create_engine
from sqlalchemy.orm import declarative_base, sessionmaker

DATABASE_URL = "sqlite:///./ptcare.db"

engine = create_engine(DATABASE_URL, connect_args={"check_same_thread": False})
SessionLocal = sessionmaker(autocommit=False, autoflush=False, bind=engine)
Base = declarative_base()


class Patient(Base):
    __tablename__ = "patients"
    id = Column(Integer, primary_key=True, index=True)
    patient_code = Column(String(64), unique=True, index=True, nullable=False)
    full_name = Column(String(120), nullable=False)
    password_hash = Column(String(255), nullable=False)
    attending_therapist = Column(String(120), default="Dr. Maria Santos, PTRP")
    diagnosis_title = Column(String(160), default="Knee Osteoarthritis (Grade II)")
    diagnosis_notes = Column(Text, default="Focus on quadriceps strengthening and range-of-motion exercises.")
    hospital_department = Column(String(160), default="QMMC Department of Rehabilitation Medicine")
    contact_phone = Column(String(64), default="(02) 8913-2000 loc. 214")
    contact_hours = Column(String(120), default="Mon-Fri, 8:00 AM - 4:00 PM")


class ExerciseSessionLog(Base):
    __tablename__ = "exercise_sessions"
    id = Column(Integer, primary_key=True, index=True)
    patient_code = Column(String(64), index=True, nullable=False)
    exercise_name = Column(String(120), nullable=False)
    set_number = Column(Integer, default=1)
    reps_completed = Column(Integer, nullable=False)
    duration_seconds = Column(Integer, nullable=False)
    pain_score = Column(Integer, nullable=True)
    recorded_at = Column(DateTime, default=datetime.utcnow)


class InjuryReport(Base):
    __tablename__ = "injury_reports"
    id = Column(Integer, primary_key=True, index=True)
    patient_code = Column(String(64), index=True, nullable=False)
    body_areas = Column(String(255), nullable=False)
    description = Column(Text, nullable=False)
    pain_score = Column(Integer, nullable=True)
    reported_at = Column(DateTime, default=datetime.utcnow)


def init_db():
    Base.metadata.create_all(bind=engine)
