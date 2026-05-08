package umonaz.omnibus.seed.common.constant.template;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Objects;
import java.util.stream.Stream;
import lombok.Getter;
import umonaz.omnibus.decoration.domain.model.Sign;
import umonaz.omnibus.decoration.domain.model.vo.Position;
import umonaz.omnibus.seed.common.constant.image.ImageDescriptor;

@Getter
public enum SignTemplate implements ResourceTemplate {
    SIGN_0(
            ImageDescriptor.SIGN_0,
            Sign.builder()
                    .name("표지판 A")
                    .width(0.2685)
                    .aspectRatio(2.3149032419703443)
                    .isPaid(false)
                    .price(0)
                    .position(Position.builder().dx(0.15).dy(0.36).build())
                    .createdAt(Timestamp.from(Instant.now()))
                    .updatedAt(Timestamp.from(Instant.now()))
                    .build()),

    SIGN_1(
            ImageDescriptor.SIGN_1,
            Sign.builder()
                    .name("표지판 B")
                    .width(0.1043)
                    .aspectRatio(0.7154)
                    .isPaid(false)
                    .price(0)
                    .position(Position.builder().dx(0.15).dy(0.36).build())
                    .createdAt(Timestamp.from(Instant.now()))
                    .updatedAt(Timestamp.from(Instant.now()))
                    .build()),
    SIGN_2(
            ImageDescriptor.SIGN_2,
            Sign.builder()
                    .name("표지판 C")
                    .width(0.3425)
                    .aspectRatio(0.6710243407672205)
                    .isPaid(false)
                    .price(0)
                    .position(Position.builder().dx(0.15).dy(0.36).build())
                    .createdAt(Timestamp.from(Instant.now()))
                    .updatedAt(Timestamp.from(Instant.now()))
                    .build());

    private final ImageDescriptor imageDescriptor;
    private final Sign sign;

    SignTemplate(final ImageDescriptor imageDescriptor, final Sign sign) {
        this.imageDescriptor = imageDescriptor;
        this.sign = sign;
    }

    public static SignTemplate of(String key) {
        ImageDescriptor imageDescriptor = ImageDescriptor.of(key);

        if (Objects.isNull(imageDescriptor)) {
            return null;
        }

        return Stream.of(values())
                .filter(signTemplate -> signTemplate.getImageDescriptor().equals(imageDescriptor))
                .findAny()
                .orElse(null);
    }
}
