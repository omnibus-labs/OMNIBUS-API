package com.omnibus.infrastructure.validator;

import java.util.Collection;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.omnibus.application.timeline.facade.TimeLineFacade;
import com.omnibus.infrastructure.annotation.ExistTimeLines;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ExistTimeLinesValidator implements ConstraintValidator<ExistTimeLines, Collection<String>>{
    
    private final TimeLineFacade timeLineFacade;
    private ExistTimeLines existTimeLines;

    @Override
    public void initialize(ExistTimeLines existTimeLines) {
        ConstraintValidator.super.initialize(existTimeLines);
        this.existTimeLines = existTimeLines;
    }
    
    @Override
    public boolean isValid(Collection<String> ids, ConstraintValidatorContext context) {
        
        context.buildConstraintViolationWithTemplate(existTimeLines.message())
               .addConstraintViolation();

        if(Objects.nonNull(ids) && ids.size() > 1){
            if(existTimeLines.isFavorite()){
                return timeLineFacade.existFavoriteTimeLines(ids.stream().map(UUID::fromString).collect(Collectors.toList()));
            }
            else{
                return timeLineFacade.existTimeLines(ids.stream().map(UUID::fromString).collect(Collectors.toList()));
            }
        }
        else{
            return false;
        }
    }

}
