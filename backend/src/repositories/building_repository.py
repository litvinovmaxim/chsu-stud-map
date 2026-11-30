from sqlalchemy.orm import Session
from src.models.building_model import Building

def get_all_buildings(db: Session):
    return db.query(Building).all()

def get_building_by_id(db: Session, building_id: int):
    return db.query(Building).filter(Building.id == building_id).first()
