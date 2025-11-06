package com.omnibus.infrastructure.validator;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;

import com.omnibus.infrastructure.annotation.VDUD;

import jakarta.validation.ConstraintValidator;

public class VDUDValidator implements ConstraintValidator<VDUD, Object>{
    
    private VDUD vdud;
    
    @Override
    public boolean isValid(Object value, jakarta.validation.ConstraintValidatorContext context) {
        
        context.disableDefaultConstraintViolation();

        context.buildConstraintViolationWithTemplate(vdud.message())
               .addConstraintViolation();

        try{
            if(value instanceof Collection<?> collection){
                collection.forEach(arg -> UUID.fromString(arg.toString()));
            }
            else if(value instanceof Map<?, ?> map){
                map.values().forEach(arg -> UUID.fromString(arg.toString()));
            }
            else{
                UUID.fromString(value.toString());
            }
            return true;
        }
        catch(Exception exception){
            return false;
        }
    }

    @Override
    public void initialize(VDUD constraintAnnotation) {
        this.vdud = constraintAnnotation;
    }

}
