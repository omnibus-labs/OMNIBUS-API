package umonaz.omnibus.ad.domain.command;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Objects;
import java.util.UUID;
import umonaz.omnibus.ad.domain.model.constant.DeleteSource;
import umonaz.omnibus.ad.domain.model.constant.RewardPurchaseType;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RewardedAdCustomData(
        RewardPurchaseType purchaseType, UUID doorAdId, DeleteSource deleteSource, UUID targetUserId) {

    private static final ObjectMapper OBJECT_MAPPER =
            new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private static final RewardedAdCustomData EMPTY = new RewardedAdCustomData(null, null, null, null);

    public static RewardedAdCustomData empty() {
        return EMPTY;
    }

    public static RewardedAdCustomData parse(final String json) {
        if (Objects.isNull(json) || json.isBlank()) {
            return EMPTY;
        }
        try {
            final Raw raw = OBJECT_MAPPER.readValue(json, Raw.class);
            final UUID doorAdId = toUuid(raw.doorAdId());
            return new RewardedAdCustomData(
                    toPurchaseType(raw.purchaseType(), doorAdId),
                    doorAdId,
                    toDeleteSource(raw.deleteSource()),
                    toUuid(raw.targetUserId()));
        } catch (final Exception e) {
            return EMPTY;
        }
    }

    private static RewardPurchaseType toPurchaseType(final String value, final UUID doorAdId) {
        if (Objects.isNull(value) || value.isBlank()) {
            return Objects.isNull(doorAdId) ? null : RewardPurchaseType.DOOR_AD_DELETE;
        }
        try {
            return RewardPurchaseType.valueOf(value.trim().toUpperCase());
        } catch (final IllegalArgumentException e) {
            return null;
        }
    }

    private static UUID toUuid(final String value) {
        if (Objects.isNull(value) || value.isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(value.trim());
        } catch (final IllegalArgumentException e) {
            return null;
        }
    }

    private static DeleteSource toDeleteSource(final String value) {
        if (Objects.isNull(value) || value.isBlank()) {
            return null;
        }
        try {
            return DeleteSource.valueOf(value.trim().toUpperCase());
        } catch (final IllegalArgumentException e) {
            return null;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record Raw(String purchaseType, String doorAdId, String deleteSource, String targetUserId) {}
}
