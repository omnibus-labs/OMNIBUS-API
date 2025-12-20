package umonaz.omnibus.seed.runner;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.seed.annotation.Runner;
import me.tongfei.progressbar.ProgressBar;
import me.tongfei.progressbar.ProgressBarStyle;

@Runner
@RequiredArgsConstructor
public class ImageSeederRunner implements ApplicationRunner{

    private final static ProgressBarStyle IMAGE_PROGRESS_BAR_STYLE = ProgressBarStyle.builder()
                                                                                     .refreshPrompt("\r")
                                                                                     .leftBracket("│\u001b[34m")
                                                                                     .delimitingSequence("")
                                                                                     .rightBracket("\u001b[0m│")
                                                                                     .block('█')
                                                                                     .space(' ')
                                                                                     .fractionSymbols(" ▏▎▍▌▋▊▉")
                                                                                     .rightSideFractionSymbol(' ')
                                                                                     .build();

    @Override
    public void run(ApplicationArguments args) throws Exception {
        
        Integer attempt = 50;
        
        try( ProgressBar pb = ProgressBar.builder()
                                         .setTaskName("test")
                                         .setInitialMax(attempt)
                                         .setStyle(IMAGE_PROGRESS_BAR_STYLE)
                                         .build() ){
            for ( int a = 0; a < attempt; a++) {
                pb.step();
                Thread.sleep(100);
            }
        }

    }
    
}
