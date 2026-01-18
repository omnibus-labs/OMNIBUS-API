package umonaz.omnibus.data.symmetricKey.reactive.repository;

import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Repository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;
import umonaz.omnibus.account.domain.model.NiceSymmetricKey;

public interface ReativeNiceSymmetricKeyRepository {

    Mono<Void> save( NiceSymmetricKey niceSymmetricKey );

    @Repository
    @RequiredArgsConstructor
    class ReativeNiceSymmetricKeyRepositoryImpl implements ReativeNiceSymmetricKeyRepository {

        private final ReactiveRedisTemplate<String, Object> reactiveRedisTemplate;

        @Override
        public Mono<Void> save( NiceSymmetricKey niceSymmetricKey ) {
            return reactiveRedisTemplate.opsForValue()
                                        .set( niceSymmetricKey.getId(), niceSymmetricKey.getNiceSymmetricSalt() , NiceSymmetricKey.getTtl() )
                                        .doOnNext( status -> {
                                            if( !status ){
                                                throw new RuntimeException( "Failed to save NiceSymmetricKey to Redis" );
                                            }
                                        } )
                                        .then();
    
        }
    }
} 
