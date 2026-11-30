from sqlalchemy.orm import Session
from src.repositories import building_repository

def get_all_buildings(db: Session):
    return building_repository.get_all_buildings(db)

def get_building_by_id(db: Session, building_id: int):
    return building_repository.get_building_by_id(db, building_id)
