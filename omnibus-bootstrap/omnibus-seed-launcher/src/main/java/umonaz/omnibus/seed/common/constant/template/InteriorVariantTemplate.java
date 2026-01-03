package umonaz.omnibus.seed.common.constant.template;

import java.util.List;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.interior.rdb.entity.variant.InteriorVariant;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public enum InteriorVariantTemplate {

    DESK_CHAIR_INTERIOR_VARIANT(
        InteriorVariant.builder()
                       .type("color")
                       .defaultOptionName( OptionColorName.DEFAULT.toString() )
                       .build(),
        List.of(
            OptionVariantTemplate.DESK_CHAIR_BROWN_OPTION_VARIANT,
            OptionVariantTemplate.DESK_CHAIR_BEIGE_OPTION_VARIANT,
            OptionVariantTemplate.DESK_CHAIR_DEFAULT_OPTION_VARIANT,
            OptionVariantTemplate.DESK_CHAIR_WHITE_OPTION_VARIANT
        )
    ),

    BOOK_SHELF_INTERIOR_VARIANT(
        InteriorVariant.builder()
                       .type("color")
                       .defaultOptionName( OptionColorName.DEFAULT.toString() )
                       .build(),
        List.of(
            OptionVariantTemplate.BOOK_SHELF_DEFAULT_OPTION_VARIANT,
            OptionVariantTemplate.BOOK_SHELF_BEIGE_OPTION_VARIANT,
            OptionVariantTemplate.BOOK_SHELF_BROWN_OPTION_VARIANT,
            OptionVariantTemplate.BOOK_SHELF_WHITE_OPTION_VARIANT
        )
    ),

    FLOOR_LAMP_INTERIOR_VARIANT(
        InteriorVariant.builder()
                       .type("color")
                       .defaultOptionName( OptionColorName.DEFAULT.toString() )
                       .build(),
        List.of(
            OptionVariantTemplate.FLOOR_LAMP_DEFAULT_OPTION_VARIANT,
            OptionVariantTemplate.FLOOR_LAMP_BEIGE_OPTION_VARIANT,
            OptionVariantTemplate.FLOOR_LAMP_WHITE_OPTION_VARIANT
        )
    ),

    CLOCK_INTERIOR_VARIANT(
        InteriorVariant.builder()
                       .type("color")
                       .defaultOptionName( OptionColorName.DEFAULT.toString() )
                       .build(),
        List.of(
            OptionVariantTemplate.CLOCK_DEFAULT_OPTION_VARIANT,
            OptionVariantTemplate.CLOCK_MINT_OPTION_VARIANT
        )
    ),

    RUG_INTERIOR_VARIANT(
        InteriorVariant.builder()
                       .type("color")
                       .defaultOptionName( OptionColorName.DEFAULT.toString() )
                       .build(),
        List.of(
            OptionVariantTemplate.RUG_DEFAULT_OPTION_VARIANT,
            OptionVariantTemplate.RUG_BROWN_OPTION_VARIANT
        )
    );

    private final InteriorVariant interiorVariant;

    private final List<OptionVariantTemplate> optionVariants;

}
