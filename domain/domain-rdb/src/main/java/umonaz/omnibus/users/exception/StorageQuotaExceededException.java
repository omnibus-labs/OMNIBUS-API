package umonaz.omnibus.users.exception;

import umonaz.omnibus.exception.BusinessException;

public class StorageQuotaExceededException extends BusinessException {

    private final long usedStorage;

    private final long totalStorage;

    private final long requiredBytes;

    public StorageQuotaExceededException(final long usedStorage, final long totalStorage, final long requiredBytes) {
        super(UserErrorCode.STORAGE_QUOTA_EXCEEDED);
        this.usedStorage = usedStorage;
        this.totalStorage = totalStorage;
        this.requiredBytes = requiredBytes;
    }

    public long getUsedStorage() {
        return usedStorage;
    }

    public long getTotalStorage() {
        return totalStorage;
    }

    public long getRequiredBytes() {
        return requiredBytes;
    }

    public long getAvailableBytes() {
        return Math.max(0L, totalStorage - usedStorage);
    }
}
