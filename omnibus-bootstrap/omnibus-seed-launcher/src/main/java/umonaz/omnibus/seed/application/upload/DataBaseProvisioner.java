package umonaz.omnibus.seed.application.upload;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.constant.required.RequiredBucketName;
import umonaz.omnibus.door.rdb.entity.decoration.DoorDecoration;
import umonaz.omnibus.door.rdb.entity.decoration.Handle;
import umonaz.omnibus.door.rdb.entity.decoration.Paint;
import umonaz.omnibus.door.rdb.entity.decoration.Sign;
import umonaz.omnibus.door.rdb.entity.variant.HandleVariant;
import umonaz.omnibus.seed.application.folder.command.FileCommand;
import umonaz.omnibus.seed.common.annotation.Provisioner;
import umonaz.omnibus.seed.common.constant.image.ImageDescriptor;
import umonaz.omnibus.seed.common.constant.template.HandleTemplate;
import umonaz.omnibus.seed.common.constant.template.PaintTemplate;
import umonaz.omnibus.seed.common.constant.template.ResourceTemplate;
import umonaz.omnibus.seed.common.constant.template.SignTemplate;
import umonaz.omnibus.seed.repository.impl.DoorDecorationSeedRepository;

@Provisioner
@RequiredArgsConstructor
public class DataBaseProvisioner {

    private final DoorDecorationSeedRepository decorationSeedRepository;

    @Transactional( propagation = Propagation.REQUIRED )
    public void execute( Map<RequiredBucketName, Map<ImageDescriptor,FileCommand>> fileCommandsMap ) {
        
        final List<DoorDecoration> decorations = new ArrayList<DoorDecoration>();


        final List<FileCommand> allCommands = fileCommandsMap.values()
                                                             .stream()
                                                             .flatMap( fileMaps -> fileMaps.values().stream() )
                                                             .toList();
        
        final Map<ImageDescriptor,FileCommand> fileCommandMap = fileCommandsMap.values()
                                                                               .stream()
                                                                               .flatMap( fileCommandElement -> fileCommandElement.entrySet().stream() )
                                                                               .collect( Collectors.toMap(
                                                                                    Map.Entry::getKey,
                                                                                    Map.Entry::getValue,
                                                                                    ( existing, replacement ) -> existing
                                                                               ));

        for( FileCommand command : allCommands ) {

            ResourceTemplate resourceTemplate = command.getResourceTemplate();
            if( Objects.isNull( resourceTemplate ) ){
                continue;
            }
            
            switch( resourceTemplate ){

                case PaintTemplate paintTemplate -> {

                    Paint paint = paintTemplate.getPaint();
                    paint.assignImage( command.getAsset() );

                    decorations.add( paint );
                }

                case HandleTemplate handleTemplate -> {

                    Handle handle = handleTemplate.getHandle();
                    handle.assignImage( command.getAsset() );

                    //handleVariant 설정
                    handleTemplate.getVariantsDescriptors().stream()
                                                           .forEach( variantDescriptor -> {

                                                              HandleVariant handleVariant = HandleVariant.builder()
                                                                                                         .slot( variantDescriptor.getSlot())
                                                                                                         .build();

                                                              handleVariant.assignImage( fileCommandMap.get( variantDescriptor.getImageDescriptor() ).getAsset() );
                                                              //연결만 해줌(연관관계 설정 X)
                                                              handleVariant.attachHandle( handle );
                                                           });

                    decorations.add( handle );
                }

                case SignTemplate signTemplate -> {

                    Sign sign = signTemplate.getSign();
                    sign.assignImage( command.getAsset() );

                    decorations.add( sign );
                }

                default -> {}
            }
        }

        decorationSeedRepository.saveAll( decorations ); 
    }
}
