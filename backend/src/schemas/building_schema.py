from pydantic import BaseModel, ConfigDict

class BuildingResponse(BaseModel):
    id: int
    name: str
    address: str
    latitude: float | None = None
    longitude: float | None = None
    description: str | None = None

    model_config = ConfigDict(from_attributes=True)
