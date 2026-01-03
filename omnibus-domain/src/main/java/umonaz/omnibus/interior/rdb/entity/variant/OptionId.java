package umonaz.omnibus.interior.rdb.entity.variant;

import java.io.Serializable;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@Embeddable
@Getter
@Builder
@EqualsAndHashCode
@ToString
public class OptionId implements Serializable{

    @Column(name = "interior_variant_id")
    private UUID variantId;

    @Column(name = "image_id")
    private UUID imageId;

    public static OptionId of(final UUID variantId, final UUID imageId){
        return OptionId.builder()
                       .variantId(variantId)
                       .imageId(imageId)
                       .build();
    }
}
