package umonaz.omnibus.asset.domain.policy;

import java.util.List;
import java.util.UUID;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.exception.AssetNotImageException;
import umonaz.omnibus.asset.exception.AssetNotOwnedException;

/**
 * 사용자가 올린 자산을 자기 글에 붙일 수 있는지 판정한다.
 *
 * <p>{@link AssetImagePolicy} 가 들어오는 문이라면 여기는 붙이는 자리다. 업로드는 통로 하나지만, 통과한 자산은 자산 id 만으로 어디에나 붙일 수
 * 있다. id 를 알아내는 것과 그 자산을 쓸 권리가 있는 것은 다른 얘기라, 붙이는 자리마다 소유자를 다시 본다.
 *
 * <p>이 판정을 붙이는 쪽에서 각자 구현하면 한 곳만 빠져도 그곳이 통째로 열린다 — 실제로 비밀({@code SecretService})에는 있고 이야기
 * ({@code TimeLineService})에는 없었다. 자산 id 만 알면 남이 올린 사진을 자기 이야기에 매달아 조회 응답으로 받아 볼 수 있었다. 그래서 규칙을 한
 * 곳에 둔다.
 */
public final class AssetAttachPolicy {

    private AssetAttachPolicy() {}

    /**
     * 본인이 올린 이미지만 통과시킨다. 하나라도 어긋나면 통째로 거절한다.
     *
     * <p>부분 성공을 두지 않는 것은 「일부는 붙고 일부는 빠진 저장」이 사용자에게 성공으로 보이기 때문이다.
     *
     * <p>조회되지 않은 id 는 따로 세지 않는다. 존재하지 않는 id 와 남의 id 를 응답으로 구분해 주면 그 자체가 자산 존재 여부를 알려 주는 통로가 된다.
     * 그래서 인자는 「요청한 id 목록」이 아니라 「조회된 자산 목록」이다.
     */
    public static List<Asset> validateOwnedImages(final List<Asset> assets, final UUID userId) {
        for (Asset asset : assets) {
            if (!asset.isUploadedBy(userId)) {
                throw new AssetNotOwnedException();
            }
            if (!asset.isImage()) {
                throw new AssetNotImageException();
            }
        }

        return assets;
    }
}
