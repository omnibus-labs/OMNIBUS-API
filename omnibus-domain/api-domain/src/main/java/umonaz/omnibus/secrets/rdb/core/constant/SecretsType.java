package umonaz.omnibus.secrets.rdb.core.constant;

import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.stream.Stream;
import lombok.Getter;
import umonaz.omnibus.secrets.exception.SecretNotSupportedTypeException;

@Getter
public enum SecretsType {
    TEXT("text", "텍스트"),
    IMAGE("image", "이미지"),
    AUDIO("audio", "오디오"),
    VIDEO("video", "비디오");

    private final String type;

    private final String description;

    SecretsType(final String type, final String description) {
        this.type = type;
        this.description = description;
    }

    public static SecretsType of(final String type) {
        return Stream.of(values())
                .filter(secretsType -> secretsType.getType().equalsIgnoreCase(type))
                .findAny()
                .orElseThrow(SecretNotSupportedTypeException::new);
    }

    @JsonCreator
    public static SecretsType execute(final String type) {
        return SecretsType.of(type);
    }
}
