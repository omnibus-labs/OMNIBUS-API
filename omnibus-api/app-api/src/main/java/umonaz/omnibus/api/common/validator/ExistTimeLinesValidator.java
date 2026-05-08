package umonaz.omnibus.api.common.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.Collection;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import umonaz.omnibus.api.common.annotation.ExistTimeLines;
import umonaz.omnibus.timeline.facade.TimeLineFacade;

@Component
@RequiredArgsConstructor
public class ExistTimeLinesValidator implements ConstraintValidator<ExistTimeLines, Collection<String>> {

    private final TimeLineFacade timeLineFacade;
    private ExistTimeLines existTimeLines;

    @Override
    public void initialize(ExistTimeLines existTimeLines) {
        ConstraintValidator.super.initialize(existTimeLines);
        this.existTimeLines = existTimeLines;
    }

    @Override
    public boolean isValid(Collection<String> ids, ConstraintValidatorContext context) {

        context.buildConstraintViolationWithTemplate(existTimeLines.message()).addConstraintViolation();

        if (Objects.nonNull(ids) && ids.size() > 1) {
            if (existTimeLines.isFavorite()) {
                return timeLineFacade.existFavoriteTimeLines(
                        ids.stream().map(UUID::fromString).collect(Collectors.toList()));
            } else {
                return timeLineFacade.existTimeLines(
                        ids.stream().map(UUID::fromString).collect(Collectors.toList()));
            }
        } else {
            return false;
        }
    }
}
