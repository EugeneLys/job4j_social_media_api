package ru.job4j.socialmedia.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.job4j.socialmedia.domain.SubscriptionEntity;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SubscriptionRepository
        extends JpaRepository<SubscriptionEntity, UUID> {

    // Найти конкретную подписку (подписан ли followerId на followedId)
    Optional<SubscriptionEntity> findByFollowerIdAndFollowedId(
            UUID followerId, UUID followedId
    );

    // Быстрая проверка наличия подписки
    boolean existsByFollowerIdAndFollowedId(
            UUID followerId, UUID followedId
    );

    // Найти всех подписчиков пользователя (тех, кто подписался на userId)
    @Query("SELECT s FROM SubscriptionEntity s WHERE s.followedId = :userId")
    List<SubscriptionEntity> findFollowers(@Param("userId") UUID userId);

    // Получить страницу подписчиков (от новых к старым)
    Slice<SubscriptionEntity> findByFollowedIdOrderByCreatedAtDescIdDesc(
            UUID followedId, Pageable pageable
    );

    // Найти все подписки пользователя (тех, на кого подписан сам userId)
    @Query("SELECT s FROM SubscriptionEntity s WHERE s.followerId = :userId")
    List<SubscriptionEntity> findSubscriptions(@Param("userId") UUID userId);

    // Получить страницу подписок (от новых к старым)
    Slice<SubscriptionEntity> findByFollowerIdOrderByCreatedAtDescIdDesc(
            UUID followerId, Pageable pageable
    );

    // Идемпотентное создание подписки (использует ограничение uq_subscriptions_followers)
    @Modifying
    @Query(value = """
            INSERT INTO subscriptions (
                id, follower_id, followed_id, created_at
            )
            VALUES (:id, :followerId, :followedId, :now)
            ON CONFLICT (follower_id, followed_id) DO NOTHING
            """, nativeQuery = true)
    int create(
            @Param("id") UUID id,
            @Param("followerId") UUID followerId,
            @Param("followedId") UUID followedId,
            @Param("now") Instant now
    );
}
