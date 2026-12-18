package umonaz.omnibus.door.domain.projection;

import java.util.UUID;

public record DoorPosition(UUID doorId, Double dx, Double dy) {}
