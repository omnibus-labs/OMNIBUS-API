package umonaz.omnibus.api;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.Constraint;
import jakarta.validation.Valid;
import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RestController;

/**
 * 컨트롤러와 Swagger 인터페이스의 파라미터 제약 개수가 어긋나지 않는지 검사한다.
 *
 * <p>Hibernate Validator 는 하위 타입이 상위 타입 메서드의 파라미터 제약을 바꾸는 것을 금지한다(HV000151). 컨트롤러에만
 * {@code @ValidUUID} 를 달고 Swagger 인터페이스에는 빠뜨리면 {@code @Validated} 프록시가 만들어지는 순간 예외가 나고, 그
 * 컨트롤러의 모든 엔드포인트가 500 으로 죽는다. 삭제 API 하나를 고쳐도 목록 조회까지 함께 멎는다.
 *
 * <p>깨지는 조건이 「제약을 한쪽에만 단다」라 컨트롤러별 테스트로는 새로 생긴 컨트롤러를 놓친다. 패키지를 훑어 한 번에 막는다.
 */
@DisplayName("컨트롤러 파라미터 제약 — Swagger 인터페이스와 어긋나면 안 된다")
class ControllerParameterConstraintParityTest {

    private static final String CONTROLLER_PACKAGE = "umonaz.omnibus.api";

    @Test
    @DisplayName("모든 컨트롤러는 구현한 인터페이스와 파라미터 제약 개수가 같다")
    void parameterConstraintsMatchDeclaringInterface() {
        final List<String> mismatches = new ArrayList<>();

        for (final Class<?> controller : scanControllers()) {
            for (final Class<?> declaringInterface : controller.getInterfaces()) {
                for (final Method implementation : controller.getDeclaredMethods()) {
                    final Method declaration = findDeclaration(declaringInterface, implementation);
                    if (declaration == null) {
                        continue;
                    }
                    collectMismatches(controller, declaringInterface, implementation, declaration, mismatches);
                }
            }
        }

        assertThat(mismatches)
                .as("컨트롤러와 Swagger 인터페이스 양쪽에 같은 제약을 달아야 한다(HV000151)")
                .isEmpty();
    }

    private void collectMismatches(
            final Class<?> controller,
            final Class<?> declaringInterface,
            final Method implementation,
            final Method declaration,
            final List<String> mismatches) {

        final Annotation[][] implementationAnnotations = implementation.getParameterAnnotations();
        final Annotation[][] declarationAnnotations = declaration.getParameterAnnotations();

        for (int index = 0; index < implementationAnnotations.length; index++) {
            final long onImplementation = countConstraints(implementationAnnotations[index]);
            final long onDeclaration = countConstraints(declarationAnnotations[index]);

            if (onImplementation != onDeclaration) {
                mismatches.add("%s#%s 파라미터 %d: %s=%d, %s=%d"
                        .formatted(
                                controller.getSimpleName(),
                                implementation.getName(),
                                index,
                                controller.getSimpleName(),
                                onImplementation,
                                declaringInterface.getSimpleName(),
                                onDeclaration));
            }
        }
    }

    /** Bean Validation 이 세는 것만 센다. Spring 의 {@code @Validated} 는 제약이 아니라 그룹 지정이라 빠진다. */
    private long countConstraints(final Annotation[] annotations) {
        return Arrays.stream(annotations)
                .map(Annotation::annotationType)
                .filter(type -> type.equals(Valid.class) || type.isAnnotationPresent(Constraint.class))
                .count();
    }

    private Method findDeclaration(final Class<?> declaringInterface, final Method implementation) {
        try {
            return declaringInterface.getDeclaredMethod(implementation.getName(), implementation.getParameterTypes());
        } catch (final NoSuchMethodException notOverridden) {
            return null;
        }
    }

    private Set<Class<?>> scanControllers() {
        final ClassPathScanningCandidateComponentProvider scanner =
                new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AnnotationTypeFilter(RestController.class));
        scanner.addIncludeFilter(new AnnotationTypeFilter(Controller.class));

        final Set<BeanDefinition> candidates = scanner.findCandidateComponents(CONTROLLER_PACKAGE);
        assertThat(candidates).as("스캔 경로가 비어 있으면 검사 자체가 무의미하다").isNotEmpty();

        return candidates.stream()
                .map(BeanDefinition::getBeanClassName)
                .map(this::loadClass)
                .collect(Collectors.toSet());
    }

    private Class<?> loadClass(final String className) {
        try {
            return Class.forName(className);
        } catch (final ClassNotFoundException impossible) {
            throw new IllegalStateException(className, impossible);
        }
    }
}
