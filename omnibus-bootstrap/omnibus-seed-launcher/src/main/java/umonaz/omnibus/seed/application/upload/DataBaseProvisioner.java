package umonaz.omnibus.seed.application.upload;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.door.rdb.entity.decoration.DoorDecoration;
import umonaz.omnibus.door.rdb.entity.decoration.Handle;
import umonaz.omnibus.door.rdb.entity.decoration.Paint;
import umonaz.omnibus.door.rdb.entity.variant.HandleVariant;
import umonaz.omnibus.interior.rdb.entity.Interior;
import umonaz.omnibus.seed.application.folder.command.FileCommand;
import umonaz.omnibus.seed.common.annotation.Provisioner;
import umonaz.omnibus.seed.common.constant.template.HandleTemplate;
import umonaz.omnibus.seed.common.constant.template.PaintTemplate;

@Provisioner
@RequiredArgsConstructor
public class DataBaseProvisioner {

    @Transactional( propagation = Propagation.REQUIRED )
    public void execute( Map<String, List<FileCommand>> fileCommandMap ) {
        final List<DoorDecoration> decorations = new ArrayList<DoorDecoration>();
        final List<Interior> interiors = new ArrayList<Interior>();

        final List<FileCommand> allCommands = fileCommandMap.values()
                                                            .stream()
                                                            .flatMap( fileCommands -> fileCommands.stream() )
                                                            .toList();

        for( FileCommand command : allCommands ) {
            switch( command.getResourceTemplate() ){

                case PaintTemplate paintTemplate -> {
                    Paint paint = paintTemplate.getPaint();
                    paint.assignImage( command.getAsset() );
                    decorations.add( paint );
                }

                case HandleTemplate handleTemplate -> {
                    Handle handle = handleTemplate.getHandle();
                    handle.assignImage( command.getAsset() );

                    //handleVariant 설정
                    HandleVariant handleVariant = HandleVariant.builder()
                                                                
                                                               .build();
                }

                default -> {

                }
            }
        }
    }
}
