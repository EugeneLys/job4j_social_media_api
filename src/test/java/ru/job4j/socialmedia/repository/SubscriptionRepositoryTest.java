package ru.job4j.socialmedia.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import ru.job4j.socialmedia.domain.SubscriptionEntity;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Testcontainers
@ActiveProfiles("test")
@DisplayName("Тесты SubscriptionRepository")
class SubscriptionRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine");

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Test
    @DisplayName("Должен разделять подписчиков и подписки пользователя с учётом направления связи")
    void whenFindFollowersAndSubscriptions_thenRespectsDirection() {
        Instant now = Instant.now();
        UUID targetUser = UUID.randomUUID();
        UUID followerUser = UUID.randomUUID();   // Кто подписан НА targetUser
        UUID followedUser = UUID.randomUUID();   // На кого подписан САМ targetUser

        // 1. followerUser -> подписывается на -> targetUser
        subscriptionRepository.save(SubscriptionEntity.builder()
                .followerId(followerUser)
                .followedId(targetUser)
                .createdAt(now)
                .build());

        // 2. targetUser -> подписывается на -> followedUser
        subscriptionRepository.save(SubscriptionEntity.builder()
                .followerId(targetUser)
                .followedId(followedUser)
                .createdAt(now.plusSeconds(5))
                .build());

        // Проверяем подписчиков targetUser (должен вернуться только followerUser)
        Slice<SubscriptionEntity> followers = subscriptionRepository
                .findByFollowedIdOrderByCreatedAtDescIdDesc(targetUser, PageRequest.of(0, 10));

        assertThat(followers.getContent())
                .hasSize(1)
                .extracting(SubscriptionEntity::getFollowerId)
                .containsExactly(followerUser);

        // Проверяем подписки самого targetUser (должен вернуться только followedUser)
        Slice<SubscriptionEntity> subscriptions = subscriptionRepository
                .findByFollowerIdOrderByCreatedAtDescIdDesc(targetUser, PageRequest.of(0, 10));

        assertThat(subscriptions.getContent())
                .hasSize(1)
                .extracting(SubscriptionEntity::getFollowedId)
                .containsExactly(followedUser);
    }
}
