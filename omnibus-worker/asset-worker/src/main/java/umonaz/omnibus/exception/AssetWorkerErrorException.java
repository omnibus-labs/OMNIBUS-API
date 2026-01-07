package umonaz.omnibus.exception;

public final class AssetWorkerErrorException extends BusinessException {

    public AssetWorkerErrorException( final String message ) {
        super( umonaz.omnibus.error.AssetWorkerErrorCode.ASSET_WORKER_ERROR , message);
    }

}
