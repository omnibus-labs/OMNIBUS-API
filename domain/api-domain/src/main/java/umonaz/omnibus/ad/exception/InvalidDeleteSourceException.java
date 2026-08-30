package umonaz.omnibus.ad.exception;

import umonaz.omnibus.exception.BusinessException;

public class InvalidDeleteSourceException extends BusinessException {

    public InvalidDeleteSourceException(final String deleteSource) {
        super(AdErrorCode.INVALID_DELETE_SOURCE, "지원하지 않는 삭제 경로입니다. deleteSource=" + deleteSource);
    }
}
