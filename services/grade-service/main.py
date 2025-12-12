import os
import time
from typing import List

from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel, Field
from sqlalchemy import Column, Integer, String, Float, create_engine, text
from sqlalchemy.orm import declarative_base, sessionmaker

DB_HOST = os.getenv("DB_HOST", "db")
DB_PORT = int(os.getenv("DB_PORT", "5432"))
DB_NAME = os.getenv("DB_NAME", "soa_db")
DB_USER = os.getenv("DB_USER", "postgres")
DB_PASSWORD = os.getenv("DB_PASSWORD", "postgres")

DATABASE_URL = f"postgresql+psycopg2://{DB_USER}:{DB_PASSWORD}@{DB_HOST}:{DB_PORT}/{DB_NAME}"

Base = declarative_base()
engine = create_engine(DATABASE_URL, pool_pre_ping=True)
SessionLocal = sessionmaker(bind=engine)

class Grade(Base):
    __tablename__ = "grades"

    id = Column(Integer, primary_key=True, autoincrement=True)
    student_id = Column(Integer, nullable=False, index=True)
    course_code = Column(String(50), nullable=False)
    value = Column(Float, nullable=False)

class GradeIn(BaseModel):
    student_id: int = Field(..., ge=1)
    course_code: str = Field(..., min_length=1)
    value: float

class GradeOut(GradeIn):
    id: int

app = FastAPI(title="Grade Service")

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

def init_db_with_retry(retries: int = 30, delay_s: float = 1.0) -> None:
    last_err = None
    for _ in range(retries):
        try:
            with engine.connect() as conn:
                conn.execute(text("SELECT 1"))
            Base.metadata.create_all(bind=engine)
            return
        except Exception as e:
            last_err = e
            time.sleep(delay_s)
    raise last_err

@app.on_event("startup")
def on_startup():
    init_db_with_retry()

@app.get("/health")
def health():
    return {"status": "ok"}

@app.post("/grades", response_model=GradeOut)
def create_grade(body: GradeIn):
    with SessionLocal() as db:
        g = Grade(student_id=body.student_id, course_code=body.course_code, value=body.value)
        db.add(g)
        db.commit()
        db.refresh(g)
        return GradeOut(id=g.id, student_id=g.student_id, course_code=g.course_code, value=g.value)

@app.get("/grades", response_model=List[GradeOut])
def list_grades():
    with SessionLocal() as db:
        rows = db.query(Grade).order_by(Grade.id.desc()).all()
        return [GradeOut(id=r.id, student_id=r.student_id, course_code=r.course_code, value=r.value) for r in rows]

@app.get("/grades/student/{student_id}", response_model=List[GradeOut])
def grades_for_student(student_id: int):
    with SessionLocal() as db:
        rows = db.query(Grade).filter(Grade.student_id == student_id).order_by(Grade.id.desc()).all()
        return [GradeOut(id=r.id, student_id=r.student_id, course_code=r.course_code, value=r.value) for r in rows]
