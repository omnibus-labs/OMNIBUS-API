package com.omnibus.domain.door_decoration.variant;

import java.io.Serializable;
import java.util.UUID;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Embeddable
@AllArgsConstructor(access = lombok.AccessLevel.PUBLIC)
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
@Getter
@Builder
@EqualsAndHashCode
@ToString
public class VariantId implements Serializable {

    @Id
    @Column(name = "handle_id")
    private UUID handleId;

    @Id
    @Column(name = "image_id")
    private UUID imageId;

    public static VariantId of(final UUID handleId, final UUID imageId) {
        return VariantId.builder()
                        .handleId(handleId)
                        .imageId(imageId)
                        .build();
    }
}
