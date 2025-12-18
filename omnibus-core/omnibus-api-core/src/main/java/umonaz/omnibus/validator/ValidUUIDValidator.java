package umonaz.omnibus.validator;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import jakarta.validation.ConstraintValidator;

public class ValidUUIDValidator implements ConstraintValidator<ValidUUID, Object>{
    
    private ValidUUID ValidUUID;
    
    @Override
    public boolean isValid(Object value, jakarta.validation.ConstraintValidatorContext context) {
        
        context.disableDefaultConstraintViolation();

        context.buildConstraintViolationWithTemplate(ValidUUID.message())
               .addConstraintViolation();

        try{
            switch( value ){
                case Collection<?> collection -> collection.forEach(arg -> UUID.fromString(arg.toString()));
                case Map<?, ?> map -> map.values().forEach(arg -> UUID.fromString(arg.toString()));
                case null -> { }
                default -> { UUID.fromString(value.toString()); }
            }
            return true;
        }
        catch(Exception exception){
            return false;
        }
    }

    @Override
    public void initialize(ValidUUID constraintAnnotation) {
        this.ValidUUID = constraintAnnotation;
    }

}
