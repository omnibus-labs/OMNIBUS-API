package umonaz.omnibus.postit.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import umonaz.omnibus.postit.domain.model.entity.PostIt;

public interface PostItRepository extends JpaRepository<PostIt, UUID> {

    @Override
    @EntityGraph(attributePaths = {"ownerDoor", "authorUser", "ownerDoor.user", "authorUser.image", "hiddenRanges"})
    public Optional<PostIt> findById(final UUID postItId);

    @EntityGraph(attributePaths = {"ownerDoor", "authorUser", "ownerDoor.user", "authorUser.image", "hiddenRanges"})
    public List<PostIt> findByOwnerDoor_Id(final UUID doorId);

    @EntityGraph(attributePaths = {"ownerDoor", "authorUser", "ownerDoor.user", "authorUser.image", "hiddenRanges"})
    public Optional<PostIt> findByIdAndOwnerDoor_Id(final UUID postitId, final UUID doorId);

    @EntityGraph(attributePaths = {"ownerDoor", "authorUser", "ownerDoor.user", "authorUser.image", "hiddenRanges"})
    public Optional<PostIt> findByIdAndAuthorUser_Id(final UUID postitId, final UUID doorId);
}
