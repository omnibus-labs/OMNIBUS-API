package umonaz.omnibus.seed.resource;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import umonaz.omnibus.constant.required.RequiredBucketName;

/**
 * 버킷에 올라가는 오브젝트 키가 어떻게 정해지는지 못 박는다.
 *
 * <p>키는 파일 이름 하나에서만 나온다. 그래서 같은 이름으로 이미지를 갈아끼우면 그 자리에 덮이고, 실행할 때마다 사본이 쌓이지 않는다. 예전 시드는 실행마다 임의의 키를 만들어 같은
 * 그림이 버킷에 수백 개씩 남았다.
 */
class SeedResourceTest {

    private static final String URL_PREFIX = "http://localhost:8808/api/asset/";

    @Test
    @DisplayName("내용이 달라져도 파일 이름이 같으면 같은 자리에 올라간다 — 리소스 교체")
    void of_sameFileNameDifferentBytes_keepsTheSameObjectKey() {
        SeedResource before = seedResource("wall_0.png", "옛 그림".getBytes());
        SeedResource after = seedResource("wall_0.png", "새로 그린 그림".getBytes());

        assertThat(after.asset().getId()).isEqualTo(before.asset().getId());
        assertThat(after.asset().getFileName()).isEqualTo(before.asset().getFileName());
        assertThat(after.asset().getFullURI()).isEqualTo(before.asset().getFullURI());

        assertThat(after.bytes()).isNotEqualTo(before.bytes());
    }

    @Test
    @DisplayName("파일 이름이 다르면 다른 자리에 올라간다")
    void of_differentFileName_getsItsOwnObjectKey() {
        SeedResource wall = seedResource("wall_0.png", "그림".getBytes());
        SeedResource sign = seedResource("sign_0.png", "그림".getBytes());

        assertThat(sign.asset().getId()).isNotEqualTo(wall.asset().getId());
        assertThat(sign.asset().getFileName()).isNotEqualTo(wall.asset().getFileName());
    }

    @Test
    @DisplayName("여러 번 만들어도 같은 키가 나온다 — 재실행 안정성")
    void of_calledRepeatedly_isDeterministic() {
        assertThat(seedResource("floor_0.png", "그림".getBytes()).asset().getFileName())
                .isEqualTo(seedResource("floor_0.png", "그림".getBytes()).asset().getFileName());
    }

    private static SeedResource seedResource(final String fileName, final byte[] bytes) {
        Resource resource = new ByteArrayResource(bytes) {
            @Override
            public String getFilename() {
                return fileName;
            }
        };

        return SeedResource.of(RequiredBucketName.ROOM_WALL, resource, URL_PREFIX);
    }
}
