package umonaz.omnibus.postit.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import umonaz.omnibus.door.domain.projection.DoorPosition;
import umonaz.omnibus.postit.domain.model.entity.PostIt;

public interface PostItRepository extends JpaRepository<PostIt, UUID> {

    @Override
    @EntityGraph(attributePaths = {"ownerDoor", "authorUser", "ownerDoor.user", "authorUser.image", "hiddenRanges"})
    public Optional<PostIt> findById(final UUID postItId);

    @EntityGraph(attributePaths = {"ownerDoor", "authorUser", "ownerDoor.user", "authorUser.image", "hiddenRanges"})
    @Query(
            """
        select postIt
        from PostIt postIt
        where postIt.id = :postItId
          and (postIt.visibleToPublic = true
                or postIt.authorUser.id = :viewerUserId
                or exists (select 1 from Users doorOwner
                            where doorOwner.door.id = postIt.ownerDoor.id
                              and doorOwner.id = :viewerUserId))
        """)
    public Optional<PostIt> findVisibleById(final UUID postItId, final UUID viewerUserId);

    @EntityGraph(attributePaths = {"ownerDoor", "authorUser", "ownerDoor.user", "authorUser.image", "hiddenRanges"})
    public List<PostIt> findByOwnerDoor_Id(final UUID doorId);

    @EntityGraph(attributePaths = {"ownerDoor", "authorUser", "ownerDoor.user", "authorUser.image", "hiddenRanges"})
    @Query(
            """
        select postIt
        from PostIt postIt
        where postIt.ownerDoor.id = :doorId
          and (postIt.visibleToPublic = true
                or postIt.authorUser.id = :viewerUserId
                or exists (select 1 from Users doorOwner
                            where doorOwner.door.id = postIt.ownerDoor.id
                              and doorOwner.id = :viewerUserId))
        """)
    public List<PostIt> findVisibleByOwnerDoorId(final UUID doorId, final UUID viewerUserId);

    @EntityGraph(attributePaths = {"ownerDoor", "authorUser", "ownerDoor.user", "authorUser.image", "hiddenRanges"})
    public Optional<PostIt> findByIdAndOwnerDoor_Id(final UUID postitId, final UUID doorId);

    void deleteAllByAuthorUser_Id(final UUID authorUserId);

    @EntityGraph(attributePaths = {"hiddenRanges"})
    @Query(
            """
        select postIt
        from PostIt postIt
        where postIt.id = :postItId
          and (postIt.authorUser.id = :requesterUserId
                or exists (select 1 from Users doorOwner
                            where doorOwner.door.id = postIt.ownerDoor.id
                              and doorOwner.id = :requesterUserId))
        """)
    public Optional<PostIt> findDeletableById(final UUID postItId, final UUID requesterUserId);

    @EntityGraph(attributePaths = {"ownerDoor", "authorUser", "ownerDoor.user", "authorUser.image", "hiddenRanges"})
    @Query(
            """
        select postIt
        from PostIt postIt
        where postIt.id = :postItId
          and (postIt.authorUser.id = :requesterUserId
                or exists (select 1 from Users doorOwner
                            where doorOwner.door.id = postIt.ownerDoor.id
                              and doorOwner.id = :requesterUserId))
        """)
    public Optional<PostIt> findEditableById(final UUID postItId, final UUID requesterUserId);

    @Query(
            """
        select new umonaz.omnibus.door.domain.projection.DoorPosition(
            postIt.ownerDoor.id, postIt.position.dx, postIt.position.dy)
        from PostIt postIt
        where postIt.ownerDoor.id in :doorIds
          and postIt.position.dx is not null
          and postIt.position.dy is not null
        """)
    public List<DoorPosition> findPositionsByDoorIds(final Collection<UUID> doorIds);
}
