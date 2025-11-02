package com.omnibus.infrastructure.validator;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.omnibus.application.interior.usecase.CheckInteriorUseCase;
import com.omnibus.infrastructure.annotation.ExistInterior;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ExistInteriorValidator implements ConstraintValidator<ExistInterior, Object>{
    
    private ExistInterior existInterior;

    private final CheckInteriorUseCase checkInteriorUseCase;
    
    @Override
    public boolean isValid(Object interiorId, ConstraintValidatorContext context) {
        context.disableDefaultConstraintViolation();

        context.buildConstraintViolationWithTemplate(existInterior.message())
               .addConstraintViolation();

        if(Objects.isNull(interiorId)){
            return true;
        }

        if(interiorId instanceof String convertStringInteriorId){
            try{
                return checkInteriorUseCase.execute(UUID.fromString(convertStringInteriorId));
            }
            catch(Exception exception){
                return false;
            }
        }
        else if(interiorId instanceof Collection<?> convertListInteriorIds){
            if(convertListInteriorIds.isEmpty()){
                return true;
            }

            List<String> listDoorDecorationIds = convertListInteriorIds.stream().map(Object::toString).toList();
            
            try{
                List<UUID> convertUUids = listDoorDecorationIds.stream().map(UUID::fromString).toList();
                return checkInteriorUseCase.execute(convertUUids);
            }
            catch(Exception exception){
                return false;
            }
        }

        context.buildConstraintViolationWithTemplate("지원하지 않는 타입입니다.")
               .addConstraintViolation();
               
        return false;
    }

    @Override
    public void initialize(ExistInterior constraintAnnotation) {
        ConstraintValidator.super.initialize(constraintAnnotation);
        this.existInterior = constraintAnnotation;
    }
    
}
