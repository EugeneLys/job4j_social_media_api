package ru.job4j.socialmedia.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.job4j.socialmedia.domain.FriendshipEntity;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FriendshipRepository
        extends JpaRepository<FriendshipEntity, UUID> {

    // Поиск конкретной записи (в сервисном слое передаём firstUserId < secondUserId)
    Optional<FriendshipEntity> findByFirstUserIdAndSecondUserId(
            UUID firstUserId, UUID secondUserId
    );

    // Проверка дружбы независимо от того, в каком порядке передали ID
    @Query("""
            SELECT COUNT(f) > 0 FROM FriendshipEntity f
            WHERE (f.firstUserId = :userA AND f.secondUserId = :userB)
               OR (f.firstUserId = :userB AND f.secondUserId = :userA)
            """)
    boolean existsBetween(@Param("userA") UUID userA, @Param("userB") UUID userB);

    // Получить все записи о дружбе пользователя (он может быть как первым, так и вторым)
    @Query("SELECT f FROM FriendshipEntity f WHERE f.firstUserId = :userId OR f.secondUserId = :userId")
    List<FriendshipEntity> findFriendships(@Param("userId") UUID userId);

    // Список друзей пользователя (от новых к старым)
    @Query("""
        SELECT f FROM FriendshipEntity f
        WHERE f.firstUserId = :userId OR f.secondUserId = :userId
        ORDER BY f.createdAt DESC, f.id DESC
        """)
    Slice<FriendshipEntity> findFriendships(
            @Param("userId") UUID userId,
            Pageable pageable
    );

    // Идемпотентная вставка (в сервисе важно отсортировать: firstUserId < secondUserId)
    @Modifying
    @Query(value = """
            INSERT INTO friendships (
                id, first_user_id, second_user_id, offer_friendship_id, created_at
            )
            VALUES (:id, :firstUserId, :secondUserId, :offerFriendshipId, :now)
            ON CONFLICT (first_user_id, second_user_id) DO NOTHING
            """, nativeQuery = true)
    int create(
            @Param("id") UUID id,
            @Param("firstUserId") UUID firstUserId,
            @Param("secondUserId") UUID secondUserId,
            @Param("offerFriendshipId") UUID offerFriendshipId,
            @Param("now") Instant now
    );

    // Удаление дружбы независимо от порядка ID
    @Modifying
    @Query(value = """
            DELETE FROM friendships
            WHERE (first_user_id = :userA AND second_user_id = :userB)
               OR (first_user_id = :userB AND second_user_id = :userA)
            """, nativeQuery = true)
    int deleteBetween(@Param("userA") UUID userA, @Param("userB") UUID userB);
}
