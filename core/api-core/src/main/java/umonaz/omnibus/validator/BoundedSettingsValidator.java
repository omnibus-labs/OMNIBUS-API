package umonaz.omnibus.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.Map;
import java.util.Objects;

/**
 * 설정 맵을 한 번 훑어 노드 수 · 깊이 · 문자열 길이를 확인한다.
 *
 * <p>재귀 대신 스택으로 훑는다. 깊이를 재는 검사가 깊은 입력에 {@code StackOverflowError} 로 죽으면 막으려던 것을 그대로 당한다.
 *
 * <p>상한을 넘는 순간 멈춘다. 전부 세고 나서 판단하면 「너무 큰 입력」을 끝까지 읽어야 알 수 있다.
 */
public class BoundedSettingsValidator implements ConstraintValidator<BoundedSettings, Object> {

    private int maxNodes;

    private int maxDepth;

    private int maxStringLength;

    @Override
    public void initialize(final BoundedSettings constraintAnnotation) {
        this.maxNodes = constraintAnnotation.maxNodes();
        this.maxDepth = constraintAnnotation.maxDepth();
        this.maxStringLength = constraintAnnotation.maxStringLength();
    }

    @Override
    public boolean isValid(final Object value, final ConstraintValidatorContext context) {
        if (Objects.isNull(value)) {
            return true;
        }

        Deque<Node> pending = new ArrayDeque<>();
        pending.push(new Node(value, 1));

        int visited = 0;

        while (!pending.isEmpty()) {
            Node node = pending.pop();

            if (node.depth() > maxDepth || ++visited > maxNodes) {
                return false;
            }

            switch (node.value()) {
                case Map<?, ?> map -> {
                    for (Map.Entry<?, ?> entry : map.entrySet()) {
                        if (tooLong(entry.getKey())) {
                            return false;
                        }
                        pending.push(new Node(entry.getValue(), node.depth() + 1));
                    }
                }
                case Collection<?> collection ->
                    collection.forEach(item -> pending.push(new Node(item, node.depth() + 1)));
                case CharSequence text -> {
                    if (text.length() > maxStringLength) {
                        return false;
                    }
                }
                default -> {
                    /* 숫자 · 불리언 · null 은 노드 하나로만 센다. */
                }
            }
        }

        return true;
    }

    private boolean tooLong(final Object key) {
        return key instanceof CharSequence text && text.length() > maxStringLength;
    }

    private record Node(Object value, int depth) {}
}
