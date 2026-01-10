package umonaz.omnibus.seed.util;

import me.tongfei.progressbar.ProgressBarStyle;
import umonaz.omnibus.seed.common.constant.progress.ProgressBarColorCode;

public final class ProgressBarStyleProvider {

    public static ProgressBarStyle commonStyle(
        ProgressBarColorCode colorCode
    ){
        return ProgressBarStyle.builder()
                               .refreshPrompt("\r")
                               .leftBracket("│\u001b[".concat(colorCode.getCode().toString()).concat("m"))
                               .delimitingSequence("")
                               .rightBracket("\u001b[0m│")
                               .block('█')
                               .space(' ')
                               .fractionSymbols(" ▏▎▍▌▋▊▉")
                               .rightSideFractionSymbol(' ')
                               .build();
    }
}
