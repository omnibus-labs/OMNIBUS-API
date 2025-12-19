package umonaz.omnibus.seed.runner;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.seed.annotation.Runner;
import me.tongfei.progressbar.ProgressBar;

@Runner
@RequiredArgsConstructor
public class ImageSeederRunner implements ApplicationRunner{

    @Override
    public void run(ApplicationArguments args) throws Exception {
        
        Integer attempt = 100;
        
        try( ProgressBar pb = new ProgressBar("test", 0); ){
            for ( int a = 0; a < attempt; a++) {
                pb.step();
            }
        }

    }
    
}
