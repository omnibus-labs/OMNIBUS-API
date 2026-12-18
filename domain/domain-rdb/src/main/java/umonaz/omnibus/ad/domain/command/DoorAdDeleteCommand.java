package umonaz.omnibus.ad.domain.command;

import java.util.Objects;
import umonaz.omnibus.ad.domain.model.constant.DeleteSource;
import umonaz.omnibus.ad.exception.InvalidDeleteSourceException;

public record DoorAdDeleteCommand(DeleteSource deleteSource, String rewardTransactionId, Boolean rewardedAdCompleted) {

    public static DoorAdDeleteCommand empty() {
        return new DoorAdDeleteCommand(null, null, null);
    }

    public static DoorAdDeleteCommand of(
            final String deleteSource, final String rewardTransactionId, final Boolean rewardedAdCompleted) {
        if (Objects.isNull(deleteSource) || deleteSource.isBlank()) {
            return new DoorAdDeleteCommand(null, rewardTransactionId, rewardedAdCompleted);
        }
        try {
            return new DoorAdDeleteCommand(
                    DeleteSource.valueOf(deleteSource.trim().toUpperCase()), rewardTransactionId, rewardedAdCompleted);
        } catch (IllegalArgumentException e) {
            throw new InvalidDeleteSourceException(deleteSource);
        }
    }
}
