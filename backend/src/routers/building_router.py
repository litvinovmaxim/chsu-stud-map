from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session
from src.db.database import get_db
from src.schemas.building_schema import BuildingResponse
from src.services import building_service


router = APIRouter(prefix="/buildings", tags=["Buildings"])


@router.get("/", response_model=list[BuildingResponse])
def get_all_buildings(db: Session = Depends(get_db)):
    return building_service.get_all_buildings(db)


@router.get("/{id}", response_model=BuildingResponse)
def get_building_by_id(building_id: int, db: Session = Depends(get_db)):
    building = building_service.get_building_by_id(db, building_id)

    if building is None:
        raise HTTPException(
            status_code=404,
            detail="Здание не найдено"
        )

    return building
