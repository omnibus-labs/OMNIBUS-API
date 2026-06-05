package umonaz.omnibus.seed.common.constant.template;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.interior.rdb.entity.variant.Option;
import umonaz.omnibus.seed.common.constant.image.ImageDescriptor;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public enum OptionVariantTemplate {
    DESK_CHAIR_BROWN_OPTION_VARIANT(
            ImageDescriptor.DESK_CHAIR_BROWN,
            Option.builder()
                    .name(OptionColorName.BROWN.toString())
                    .isPaid(false)
                    .price(0)
                    .build()),
    DESK_CHAIR_BEIGE_OPTION_VARIANT(
            ImageDescriptor.DESK_CHAIR_BEIGE,
            Option.builder()
                    .name(OptionColorName.BEIGE.toString())
                    .isPaid(false)
                    .price(0)
                    .build()),
    DESK_CHAIR_DEFAULT_OPTION_VARIANT(
            ImageDescriptor.DESK_CHAIR_0,
            Option.builder()
                    .name(OptionColorName.DEFAULT.toString())
                    .isPaid(false)
                    .price(0)
                    .build()),
    DESK_CHAIR_WHITE_OPTION_VARIANT(
            ImageDescriptor.DESK_CHAIR_WHITE,
            Option.builder()
                    .name(OptionColorName.WHITE.toString())
                    .isPaid(false)
                    .price(0)
                    .build()),

    BOOK_SHELF_DEFAULT_OPTION_VARIANT(
            ImageDescriptor.BOOK_SHELF_0,
            Option.builder()
                    .name(OptionColorName.DEFAULT.toString())
                    .isPaid(false)
                    .price(0)
                    .build()),
    BOOK_SHELF_BEIGE_OPTION_VARIANT(
            ImageDescriptor.BOOK_SHELF_BEIGE,
            Option.builder()
                    .name(OptionColorName.BEIGE.toString())
                    .isPaid(false)
                    .price(0)
                    .build()),
    BOOK_SHELF_BROWN_OPTION_VARIANT(
            ImageDescriptor.BOOK_SHELF_BROWN,
            Option.builder()
                    .name(OptionColorName.BROWN.toString())
                    .isPaid(false)
                    .price(0)
                    .build()),
    BOOK_SHELF_WHITE_OPTION_VARIANT(
            ImageDescriptor.BOOK_SHELF_WHITE,
            Option.builder()
                    .name(OptionColorName.WHITE.toString())
                    .isPaid(false)
                    .price(0)
                    .build()),

    CLOCK_DEFAULT_OPTION_VARIANT(
            ImageDescriptor.CLOCK_0,
            Option.builder()
                    .name(OptionColorName.DEFAULT.toString())
                    .isPaid(false)
                    .price(0)
                    .build()),
    CLOCK_MINT_OPTION_VARIANT(
            ImageDescriptor.CLOCK_MINT,
            Option.builder()
                    .name(OptionColorName.MINT.toString())
                    .isPaid(false)
                    .price(0)
                    .build()),

    FLOOR_LAMP_DEFAULT_OPTION_VARIANT(
            ImageDescriptor.FLOOR_LAMP_0,
            Option.builder()
                    .name(OptionColorName.DEFAULT.toString())
                    .isPaid(false)
                    .price(0)
                    .build()),
    FLOOR_LAMP_BEIGE_OPTION_VARIANT(
            ImageDescriptor.FLOOR_LAMP_BEIGE,
            Option.builder()
                    .name(OptionColorName.BEIGE.toString())
                    .isPaid(false)
                    .price(0)
                    .build()),
    FLOOR_LAMP_WHITE_OPTION_VARIANT(
            ImageDescriptor.FLOOR_LAMP_WHITE,
            Option.builder()
                    .name(OptionColorName.WHITE.toString())
                    .isPaid(false)
                    .price(0)
                    .build()),

    RUG_DEFAULT_OPTION_VARIANT(
            ImageDescriptor.RUG_0,
            Option.builder()
                    .name(OptionColorName.DEFAULT.toString())
                    .isPaid(false)
                    .price(0)
                    .build()),
    RUG_BROWN_OPTION_VARIANT(
            ImageDescriptor.RUG_BROWN,
            Option.builder()
                    .name(OptionColorName.BROWN.toString())
                    .isPaid(false)
                    .price(0)
                    .build());

    private final ImageDescriptor imageDescriptor;

    private final Option option;
}
