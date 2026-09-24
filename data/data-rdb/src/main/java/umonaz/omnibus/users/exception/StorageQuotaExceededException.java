package umonaz.omnibus.users.exception;

import umonaz.omnibus.exception.BusinessException;

/**
 * 저장 용량 한도 초과.
 *
 * <p>앱이 안내 문구에 남은 용량을 함께 보여줘야 해서, 메시지만으로는 부족하고 수치가 응답에 실려야 한다. 그래서 예외가 집계값을 들고 다닌다.
 */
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

    /** 남은 용량. 한도를 이미 넘긴 사용자는 음수 대신 0 이다. */
    public long getAvailableBytes() {
        return Math.max(0L, totalStorage - usedStorage);
    }
}
