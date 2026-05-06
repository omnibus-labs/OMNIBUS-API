package umonaz.omnibus.data.symmetricKey.reactive.repository;

import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Repository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;
import umonaz.omnibus.account.domain.exception.AccountFailedSaveException;
import umonaz.omnibus.account.domain.exception.AccountNotFoundException;
import umonaz.omnibus.account.domain.model.symmetric.NiceSymmetricContext;
import umonaz.omnibus.account.domain.model.symmetric.NiceSymmetricKey;

public interface NiceSymmetricKeyRepository {

    Mono<Void> save( NiceSymmetricKey niceSymmetricKey );

    Mono<NiceSymmetricContext> findById( final String tokenVersionId );

    @Repository
    @RequiredArgsConstructor
    @Slf4j
    class ReativeNiceSymmetricKeyRepositoryImpl implements NiceSymmetricKeyRepository {

        private final ReactiveRedisTemplate<String, Object> reactiveRedisTemplate;

        @Override
        public Mono<Void> save( NiceSymmetricKey niceSymmetricKey ) {
            return reactiveRedisTemplate.opsForValue()
                                        .set( niceSymmetricKey.getId(), niceSymmetricKey.getNiceSymmetricContext() , NiceSymmetricKey.getTtl() )
                                        .doOnNext( status -> {
                                            if( !status ){
                                                throw new AccountFailedSaveException();
                                            }
                                        } )
                                        .then();
    
        }

        @Override
        public Mono<NiceSymmetricContext> findById(String tokenVersionId) {
            return reactiveRedisTemplate.opsForValue()
                                        .get( NiceSymmetricKey.getId(tokenVersionId) )
                                        .switchIfEmpty( Mono.error(AccountNotFoundException::new) )
                                        .cast( NiceSymmetricContext.class );
        }
    }
} 
