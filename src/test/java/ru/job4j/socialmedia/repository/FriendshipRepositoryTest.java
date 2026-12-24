package ru.job4j.socialmedia.repository;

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
import ru.job4j.socialmedia.domain.FriendshipEntity;
import ru.job4j.socialmedia.domain.OfferFriendshipEntity;
import ru.job4j.socialmedia.domain.OfferFriendshipStatus;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Testcontainers
@ActiveProfiles("test")
class FriendshipRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine");

    @Autowired
    private FriendshipRepository friendshipRepository;

    @Autowired
    private OfferFriendshipRepository offerFriendshipRepository;

    @Test
    void whenFindFriendships_thenReturnsRegardlessOfCanonicalPosition() {
        Instant now = Instant.now();

        // Фиксированные UUID со строгим порядком: userA < userB < userC
        UUID userA = UUID.fromString("00000000-0000-0000-0000-000000000001");
        UUID userB = UUID.fromString("00000000-0000-0000-0000-000000000002");
        UUID userC = UUID.fromString("00000000-0000-0000-0000-000000000003");

        // Создаём заявки в друзья, так как в БД есть внешний ключ fk_friendships_offer
        OfferFriendshipEntity offerAB = offerFriendshipRepository.save(
                new OfferFriendshipEntity(null, userA, userB, OfferFriendshipStatus.ACCEPTED, now, now)
        );
        OfferFriendshipEntity offerBC = offerFriendshipRepository.save(
                new OfferFriendshipEntity(null, userB, userC, OfferFriendshipStatus.ACCEPTED, now, now)
        );

        // В первой паре (userA, userB) userB стоит вторым (secondUserId)
        FriendshipEntity friendshipAB = friendshipRepository.save(
                new FriendshipEntity(null, userA, userB, offerAB.getId(), now)
        );
        // Во второй паре (userB, userC) userB стоит первым (firstUserId)
        FriendshipEntity friendshipBC = friendshipRepository.save(
                new FriendshipEntity(null, userB, userC, offerBC.getId(), now.plusSeconds(10))
        );

        // Проверяем, что для userB находятся обе записи (независимо от стороны)
        Slice<FriendshipEntity> result = friendshipRepository.findFriendships(
                userB, PageRequest.of(0, 10)
        );

        assertThat(result.getContent())
                .hasSize(2)
                .extracting(FriendshipEntity::getId)
                .containsExactly(friendshipBC.getId(), friendshipAB.getId()); // с учётом сортировки DESC
    }
}
