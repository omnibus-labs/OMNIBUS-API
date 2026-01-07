package umonaz.omnibus.seed.util;

import java.util.Collection;
import java.util.Map;
import java.util.function.Consumer;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import me.tongfei.progressbar.ProgressBar;
import me.tongfei.progressbar.ProgressBarStyle;

/**
 * 진행률 표시줄을 쉽게 생성하고 실행할 수 있는 유틸리티 클래스
 */
@Builder
@RequiredArgsConstructor
public final class ProgressBarProvider {

    private final ProgressBarStyle progressBarStyle;
    private final String taskName;

    public final static ProgressBarProvider of( final String taskName, final ProgressBarStyle progressBarStyle ){
        return ProgressBarProvider.builder()
                                  .taskName( taskName )
                                  .progressBarStyle( progressBarStyle )
                                  .build();
    }


    public final void execute( Object obj, Runnable runner ){
        try( ProgressBar pb = ProgressBar.builder()
                                    .setTaskName( taskName )
                                    .setInitialMax( 1 )
                                    .setStyle( progressBarStyle )
                                    .build() ){
            
            runner.run();
            pb.step();
        }
        catch( Exception e ){
            e.printStackTrace();
            assert 1 == -1: "Progress Bar 실행 중 오류가 발생했습니다.";
        }                    
    }

    public final <T> void execute(T[] objs, Consumer<T> consumer){

        final Integer length = objs.length;

        try( ProgressBar pb = ProgressBar.builder()
                                    .setTaskName( taskName )
                                    .setInitialMax( length )
                                    .setStyle( progressBarStyle )
                                    .build() ){
            
            for( T obj : objs ){
                consumer.accept( obj );
                pb.step();
            }
        }
        catch( Exception e ){
            e.printStackTrace();
            assert 1 == -1: "Progress Bar 실행 중 오류가 발생했습니다.";
        }                    
    }

    public final <ID,V> void execute( Map<ID, V> map, Consumer<V> consumer ){
        final Integer length = map.size();

        try( ProgressBar pb = ProgressBar.builder()
                                         .setTaskName( taskName )
                                         .setInitialMax( length )
                                         .setStyle( progressBarStyle )
                                         .build()){
             
            for( ID key: map.keySet() ){
                consumer.accept(map.get( key ));
                pb.step();
            }
        }
        catch( Exception e ){
            e.printStackTrace();
            assert 1 == -1: "Progress Bar 실행 중 오류가 발생했습니다.";
        }     
    }

    public final <T> void execute(Collection<T> objs, Consumer<T> consumer){

        final Integer length = objs.size();

        try( ProgressBar pb = ProgressBar.builder()
                                    .setTaskName( taskName )
                                    .setInitialMax( length )
                                    .setStyle( progressBarStyle )
                                    .build() ){
            
            for( T obj : objs ){
                consumer.accept( obj );
                pb.step();
            }
        }
        catch( Exception e ){
            e.printStackTrace();
            assert 1 == -1: "Progress Bar 실행 중 오류가 발생했습니다.";
        }      
    }
}
