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
import umonaz.omnibus.decoration.domain.model.DoorDecoration;
import umonaz.omnibus.decoration.domain.model.Handle;
import umonaz.omnibus.decoration.domain.model.Paint;
import umonaz.omnibus.decoration.domain.model.Sign;
import umonaz.omnibus.decoration.domain.model.vo.HandleVariant;
import umonaz.omnibus.interior.rdb.entity.Floor;
import umonaz.omnibus.interior.rdb.entity.Interior;
import umonaz.omnibus.interior.rdb.entity.Prop;
import umonaz.omnibus.interior.rdb.entity.Wall;
import umonaz.omnibus.interior.rdb.entity.variant.InteriorVariant;
import umonaz.omnibus.interior.rdb.entity.variant.Option;
import umonaz.omnibus.seed.application.folder.command.FileCommand;
import umonaz.omnibus.seed.common.annotation.Provisioner;
import umonaz.omnibus.seed.common.constant.image.ImageDescriptor;
import umonaz.omnibus.seed.common.constant.template.*;
import umonaz.omnibus.seed.repository.impl.DoorDecorationSeedRepository;
import umonaz.omnibus.seed.repository.impl.InteriorSeedRepository;

@Provisioner
@RequiredArgsConstructor
public class DataBaseProvisioner {

    //repository
    private final DoorDecorationSeedRepository decorationSeedRepository;

    private final InteriorSeedRepository interiorSeedRepository;

    @Transactional( propagation = Propagation.REQUIRED )
    public void execute( Map<RequiredBucketName, Map<ImageDescriptor,FileCommand>> fileCommandsMap ) {
        
        final List<DoorDecoration> decorations = new ArrayList<DoorDecoration>();
        final List<Interior> interiors = new ArrayList<Interior>();

        final List<FileCommand> allCommands = fileCommandsMap.values()
                                                             .stream()
                                                             .flatMap( fileMaps -> fileMaps.values().stream() )
                                                             .toList();
        
        // ImageDescriptor(이미지) -> FileCommand(리소스 템플릿 포함) 평탄화 맵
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

                    //handleVariant 생성
                    generateHandleVariants(handleTemplate, handle, fileCommandMap);

                    decorations.add( handle );
                }

                case SignTemplate signTemplate -> {

                    Sign sign = signTemplate.getSign();
                    sign.assignImage( command.getAsset() );

                    decorations.add( sign );
                }

                case WallTemplate wallTemplate -> {
                    Wall wall = wallTemplate.getWall();
                    wall.assignImage( command.getAsset() );
                    interiors.add( wall );
                }

                case FloorTemplate floorTemplate -> {
                    Floor floor = floorTemplate.getFloor();
                    floor.assignImage( command.getAsset() );
                    interiors.add( floor );
                }

                case PropTemplate propTemplate -> {

                    Prop prop = propTemplate.getProp();
                    prop.assignImage( command.getAsset() );
                    
                    InteriorVariantTemplate interiorVariantTemplate = propTemplate.getInteriorVariantTemplate();
                    if( Objects.nonNull( interiorVariantTemplate ) ){

                        InteriorVariant interiorVariant = interiorVariantTemplate.getInteriorVariant();
                        
                        interiorVariantTemplate.getOptionVariants()
                                               .forEach( optionVariantTemplate -> {
                                                    Option option = optionVariantTemplate.getOption();
                                                    option.assignImage( fileCommandMap.get( optionVariantTemplate.getImageDescriptor() ).getAsset() );

                                                    // 연관관계(X) 연결만 진행
                                                    option.attachVariant( interiorVariant );
                                                });

                        // 연관관계(X) 연결만 진행
                        prop.assignInteriorVariant( interiorVariant );
                    }
                    
                    interiors.add( prop );

                }
                default -> {}
            }
        }

        interiorSeedRepository.saveAll( interiors );
        decorationSeedRepository.saveAll( decorations ); 
    }

    private void generateHandleVariants( HandleTemplate handleTemplate, Handle handle, Map<ImageDescriptor,FileCommand> fileCommandMap ){
        handleTemplate.getVariantsDescriptors().stream()
                                               .forEach( variantDescriptor -> {
                                               HandleVariant handleVariant = HandleVariant.builder()
                                                                                          .slot( variantDescriptor.getSlot())
                                                                                          .build();

                                               handleVariant.assignImage( fileCommandMap.get( variantDescriptor.getImageDescriptor() ).getAsset() );
                                               //연결만 해줌(연관관계 설정 X)
                                               handleVariant.attachHandle( handle );
                                            });
    }
}
