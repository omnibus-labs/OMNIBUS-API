package umonaz.omnibus.seed.repository.impl;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSourceUtils;
import org.springframework.stereotype.Repository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.door.rdb.entity.decoration.DoorDecoration;
import umonaz.omnibus.door.rdb.entity.decoration.Handle;
import umonaz.omnibus.door.rdb.entity.decoration.Paint;
import umonaz.omnibus.door.rdb.entity.decoration.Sign;
import umonaz.omnibus.door.rdb.entity.variant.HandleVariant;
import umonaz.omnibus.seed.common.constant.progress.ProgressBarColorCode;
import umonaz.omnibus.seed.common.constant.query.DoorDecorationInsertQuery;
import umonaz.omnibus.seed.repository.ResourceSeedRepository;
import umonaz.omnibus.seed.repository.impl.mapper.AbstractInsertRowMapper;
import umonaz.omnibus.seed.repository.impl.mapper.decoration.HandleInsertRowMapper;
import umonaz.omnibus.seed.repository.impl.mapper.decoration.PaintInsertRowMapper;
import umonaz.omnibus.seed.repository.impl.mapper.decoration.SignInsertRowMapper;
import umonaz.omnibus.seed.repository.impl.mapper.variant.HandleVariantInsertRowMapper;
import umonaz.omnibus.seed.util.ProgressBarProvider;
import umonaz.omnibus.seed.util.ProgressBarStyleProvider;

@Repository
@RequiredArgsConstructor
public class DoorDecorationSeedRepository implements ResourceSeedRepository<DoorDecoration>{

    private final NamedParameterJdbcTemplate jdbcTemplate;

    private final ObjectMapper objectMapper;

    @Getter
    @RequiredArgsConstructor( access = AccessLevel.PACKAGE )
    private enum DecorationType{
        
        PAINT( Paint.class.getSimpleName(), Paint.class ),
        HANDLE( Handle.class.getSimpleName(), Handle.class ),
        SIGN( Sign.class.getSimpleName() , Sign.class ),
        HANDLE_VARIANT( HandleVariant.class.getSimpleName(), HandleVariant.class );

        private final String typeName;
        private final Class<?> typeClass;

        static DecorationType of( Class<?> clazz ){
            return Stream.of( values() )
                         .filter( decorationType -> decorationType.getTypeClass().equals( clazz ) )
                         .findAny()
                         .orElse( null );                
        }
    }

    @Override
    public boolean saveAll( Iterable<DoorDecoration> entities ) {
        
        Map<DecorationType, List<AbstractInsertRowMapper>> map = new LinkedHashMap<DecorationType, List<AbstractInsertRowMapper>>(){
            {
                put( DecorationType.PAINT, new ArrayList<AbstractInsertRowMapper>() );
                put( DecorationType.HANDLE, new ArrayList<AbstractInsertRowMapper>() );
                put( DecorationType.HANDLE_VARIANT, new ArrayList<AbstractInsertRowMapper>() );
                put( DecorationType.SIGN, new ArrayList<AbstractInsertRowMapper>() );
            }
        };

        for( DoorDecoration decoration : entities ) {
            switch( decoration ){
                case Paint paint -> 
                {
                    try {
                        map.get( DecorationType.of( Paint.class ) ).add( PaintInsertRowMapper.convert( paint, objectMapper ) );
                    }
                    catch (JsonProcessingException e){
                        e.printStackTrace();
                    }
                }

                case Handle handle -> {
                    try{
                        HandleInsertRowMapper handleInsertRowMapper = HandleInsertRowMapper.convert( handle, objectMapper );
                        map.get( DecorationType.of( Handle.class ) ).add( handleInsertRowMapper );

                        // HandleVariant 도 함께 저장
                        map.get( DecorationType.of( HandleVariant.class) ).addAll(
                            HandleVariantInsertRowMapper.convert( handleInsertRowMapper.getId() , handle.getVariants() )
                        );
                    }
                    catch ( JsonProcessingException e ){
                        e.printStackTrace();
                    }
                }

                case Sign sign -> map.get( DecorationType.of( Sign.class ) ).add( SignInsertRowMapper.convert( sign ) );
            
                default -> {}
            }
        }

        bulkInsert( map );

        return true;

    }

    private void bulkInsert(  Map<DecorationType, List<AbstractInsertRowMapper>> map ){
        ProgressBarProvider progressBarProvider = ProgressBarProvider.of("데이터베이스 반영 (DECORATION DOMAIN)", ProgressBarStyleProvider.commonStyle(ProgressBarColorCode.CYAN));
        
        progressBarProvider.execute( map.entrySet() , ( entry ) -> {

            final String query = switch( entry.getKey() ){
                    case HANDLE:
                        yield DoorDecorationInsertQuery.HANDLE_QUERY.getQuery();

                    case HANDLE_VARIANT:
                        yield DoorDecorationInsertQuery.HANDLE_VARIANT_QUERY.getQuery();

                    case PAINT:
                        yield DoorDecorationInsertQuery.PAINT_QUERY.getQuery();

                    case SIGN:
                        yield DoorDecorationInsertQuery.SIGN_QUERY.getQuery();

                    default: 
                        yield null;
                };

            if( Objects.nonNull( query )){
                SqlParameterSource[] sqlParameters = SqlParameterSourceUtils.createBatch( entry.getValue() );
                jdbcTemplate.batchUpdate( query , sqlParameters);   
            }

        });
        

    }

}
