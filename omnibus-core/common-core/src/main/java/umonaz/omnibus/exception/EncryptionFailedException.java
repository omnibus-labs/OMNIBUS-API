package umonaz.omnibus.exception;

public final class EncryptionFailedException extends BusinessException{

    public EncryptionFailedException(){
        super( BusinessErrorCode.ENCRYPTION_FAILED );
    }

}
