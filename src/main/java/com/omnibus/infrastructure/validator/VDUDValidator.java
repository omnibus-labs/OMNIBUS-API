package com.omnibus.infrastructure.validator;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import javax.sound.midi.Patch;

import com.omnibus.core.annotation.VDUD;

import jakarta.validation.ConstraintValidator;

public class VDUDValidator implements ConstraintValidator<VDUD, Object>{
    
    private VDUD vdud;
    
    @Override
    public boolean isValid(Object value, jakarta.validation.ConstraintValidatorContext context) {
        
        context.disableDefaultConstraintViolation();

        context.buildConstraintViolationWithTemplate(vdud.message())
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
    public void initialize(VDUD constraintAnnotation) {
        this.vdud = constraintAnnotation;
    }

}
