package umonaz.omnibus.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.Map;
import java.util.Objects;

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
                default -> {}
            }
        }

        return true;
    }

    private boolean tooLong(final Object key) {
        return key instanceof CharSequence text && text.length() > maxStringLength;
    }

    private record Node(Object value, int depth) {}
}
