package umonaz.omnibus.postit.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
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

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM PostIt p WHERE p.authorUser.id = :authorUserId")
    void deleteAllByAuthorUserId(UUID authorUserId);
}
