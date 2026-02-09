package umonaz.omnibus.postit.exception;

import umonaz.omnibus.exception.BusinessException;

public class PostitNotFoundException extends BusinessException{

    public PostitNotFoundException( final String message ) {
        super( PostitErrorCode.NOT_FOUND_POSTIT , message );
    }

}
