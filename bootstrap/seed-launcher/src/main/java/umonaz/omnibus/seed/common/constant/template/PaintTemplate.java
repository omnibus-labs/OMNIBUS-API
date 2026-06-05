package umonaz.omnibus.seed.common.constant.template;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import lombok.Getter;
import umonaz.omnibus.decoration.domain.model.Paint;
import umonaz.omnibus.decoration.domain.model.vo.Gradient;
import umonaz.omnibus.decoration.domain.model.vo.Position;
import umonaz.omnibus.seed.common.constant.image.ImageDescriptor;

@Getter
public enum PaintTemplate implements ResourceTemplate {
    퍼플_도어(
            ImageDescriptor.PAINT_PURPLE,
            Paint.builder()
                    .name("퍼플 도어")
                    .handleColorName("purple")
                    .gradient(Gradient.builder()
                            .begin(Position.builder().dx(-1.0).dy(-1.0).build())
                            .end(Position.builder().dx(1.0).dy(1.0).build())
                            .stops(List.of("0.0", "0.524038", "0.956731"))
                            .colors(List.of("#FFFFFFFF", "#FFE7EAFE", "#FFD9F3F2"))
                            .build())
                    .isPaid(false)
                    .price(0)
                    .createdAt(Timestamp.from(Instant.now()))
                    .updatedAt(Timestamp.from(Instant.now()))
                    .build()),

    그린_도어(
            ImageDescriptor.PAINT_GREEN,
            Paint.builder()
                    .name("그린 도어")
                    .handleColorName("green")
                    .gradient(Gradient.builder()
                            .begin(Position.builder().dx(-1.0).dy(-1.0).build())
                            .end(Position.builder().dx(1.0).dy(1.0).build())
                            .stops(List.of("0.0", "0.490385", "1.0"))
                            .colors(List.of("#FFF9FFFE", "#FFC9F7EB", "#FF7ADCC4"))
                            .build())
                    .isPaid(false)
                    .price(0)
                    .createdAt(Timestamp.from(Instant.now()))
                    .updatedAt(Timestamp.from(Instant.now()))
                    .build()),

    우드_도어(
            ImageDescriptor.PAINT_WOOD,
            Paint.builder()
                    .name("우드 도어")
                    .handleColorName("wood")
                    .gradient(Gradient.builder()
                            .begin(Position.builder().dx(-1.0).dy(-1.0).build())
                            .end(Position.builder().dx(1.0).dy(1.0).build())
                            .stops(List.of("0.0", "1.0"))
                            .colors(List.of("#FFFFC789", "#FFE9AA64"))
                            .build())
                    .isPaid(false)
                    .price(0)
                    .createdAt(Timestamp.from(Instant.now()))
                    .updatedAt(Timestamp.from(Instant.now()))
                    .build());

    private final ImageDescriptor imageDescriptor;

    private final Paint paint;

    PaintTemplate(final ImageDescriptor imageType, final Paint paint) {
        this.imageDescriptor = imageType;
        this.paint = paint;
    }

    public static PaintTemplate of(String key) {
        ImageDescriptor imageDescriptor = ImageDescriptor.of(key);

        if (Objects.isNull(imageDescriptor)) {
            return null;
        }

        return Stream.of(values())
                .filter(paintTemplate -> paintTemplate.getImageDescriptor().equals(imageDescriptor))
                .findAny()
                .orElse(null);
    }
}
