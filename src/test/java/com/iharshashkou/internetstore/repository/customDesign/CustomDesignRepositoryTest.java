package com.iharshashkou.internetstore.repository.customDesign;

import com.iharshashkou.internetstore.DTO.user.Role;
import com.iharshashkou.internetstore.entity.Category;
import com.iharshashkou.internetstore.entity.User;
import com.iharshashkou.internetstore.entity.customDesignEntity.*;
import com.iharshashkou.internetstore.repository.BaseRepositoryTest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class CustomDesignRepositoryTest extends BaseRepositoryTest {

    @Test
    void findByIdAndUser_Id_shouldReturnDesignOnlyForCorrectUser() {
        User user1 = userRepository.save(
                createUser("Design Owner", "design-owner@example.com")
        );

        User user2 = userRepository.save(
                createUser("Other User", "design-other@example.com")
        );

        Category category = categoryRepository.save(
                Category.builder()
                        .name("Тестовые столы")
                        .build()
        );

        CustomDesign design = customDesignRepository.save(
                createDesign(user1, category)
        );

        Optional<CustomDesign> result =
                customDesignRepository.findByIdAndUser_Id(
                        design.getId(),
                        user1.getId()
                );

        assertTrue(result.isPresent());
        assertEquals(design.getId(), result.get().getId());
        assertEquals(user1.getId(), result.get().getUser().getId());

        assertTrue(customDesignRepository.findByIdAndUser_Id(
                design.getId(),
                user2.getId()
        ).isEmpty());
    }

    @Test
    void findAllByUser_IdOrderByCreatedAtDesc_shouldReturnUserDesignsNewestFirst() {
        User user1 = userRepository.save(
                createUser("Design User 1", "design-user1@example.com")
        );

        User user2 = userRepository.save(
                createUser("Design User 2", "design-user2@example.com")
        );

        Category category = categoryRepository.save(
                Category.builder()
                        .name("Тестовые столы 2")
                        .build()
        );

        CustomDesign oldDesign = customDesignRepository.save(
                createDesign(user1, category,
                        java.time.Instant.parse("2026-01-01T10:00:00Z"))
        );

        CustomDesign newDesign = customDesignRepository.save(
                createDesign(user1, category,
                        java.time.Instant.parse("2026-01-03T10:00:00Z"))
        );

        customDesignRepository.save(createDesign(
                user2, category,
                java.time.Instant.parse("2026-01-02T10:00:00Z")
        ));

        var result = customDesignRepository.findAllByUser_IdOrderByCreatedAtDesc(
                user1.getId()
        );

        assertEquals(2, result.size());
        assertEquals(newDesign.getId(), result.get(0).getId());
        assertEquals(oldDesign.getId(), result.get(1).getId());

        assertTrue(result.stream()
                .allMatch(design -> design.getUser().getId().equals(user1.getId())));
    }

    @Test
    void findAllByOrderByCreatedAtDesc_shouldReturnAllDesignsNewestFirst() {
        User user1 = userRepository.save(
                createUser("Admin Test User 1", "admin-design1@example.com")
        );

        User user2 = userRepository.save(
                createUser("Admin Test User 2", "admin-design2@example.com")
        );

        Category category = categoryRepository.save(
                Category.builder()
                        .name("Тестовые столы 3")
                        .build()
        );

        CustomDesign oldDesign = customDesignRepository.save(
                createDesign(user1, category,
                        java.time.Instant.parse("2026-02-01T10:00:00Z"))
        );

        CustomDesign newDesign = customDesignRepository.save(
                createDesign(user2, category,
                        java.time.Instant.parse("2026-02-03T10:00:00Z"))
        );

        CustomDesign middleDesign = customDesignRepository.save(
                createDesign(user1, category,
                        java.time.Instant.parse("2026-02-02T10:00:00Z"))
        );

        var result = customDesignRepository.findAllByOrderByCreatedAtDesc();

        assertEquals(3, result.size());
        assertEquals(newDesign.getId(), result.get(0).getId());
        assertEquals(middleDesign.getId(), result.get(1).getId());
        assertEquals(oldDesign.getId(), result.get(2).getId());
    }

    @Test
    void findByGuestTokenHash_shouldReturnDesignWithMatchingTokenHash() {
        Category category = categoryRepository.save(
                Category.builder()
                        .name("Гостевые проекты")
                        .build()
        );

        CustomDesign design = createDesign(null, category);
        design.setGuestTokenHash("guest-token-hash-123");

        design = customDesignRepository.save(design);

        var result = customDesignRepository.findByGuestTokenHash(
                "guest-token-hash-123"
        );

        assertTrue(result.isPresent());
        assertEquals(design.getId(), result.get().getId());

        assertTrue(customDesignRepository.findByGuestTokenHash(
                "another-token-hash"
        ).isEmpty());
    }

    @Test
    void findByIdAndGuestTokenHash_shouldReturnDesignOnlyWithMatchingIdAndToken() {
        Category category = categoryRepository.save(
                Category.builder()
                        .name("Гостевые проекты 2")
                        .build()
        );

        CustomDesign design = createDesign(null, category);
        design.setGuestTokenHash("guest-token-hash-456");

        design = customDesignRepository.save(design);

        var result = customDesignRepository.findByIdAndGuestTokenHash(
                design.getId(),
                "guest-token-hash-456"
        );

        assertTrue(result.isPresent());
        assertEquals(design.getId(), result.get().getId());

        assertTrue(customDesignRepository.findByIdAndGuestTokenHash(
                design.getId(),
                "wrong-token"
        ).isEmpty());

        assertTrue(customDesignRepository.findByIdAndGuestTokenHash(
                design.getId() + 100,
                "guest-token-hash-456"
        ).isEmpty());
    }

    @Test
    void findByIdAndUserIsNullAndGuestTokenHash_shouldReturnOnlyGuestDesign() {
        Category category = categoryRepository.save(
                Category.builder()
                        .name("Гостевые проекты 3")
                        .build()
        );

        User user = userRepository.save(
                createUser("Registered User", "registered-design@example.com")
        );

        CustomDesign guestDesign = createDesign(null, category);
        guestDesign.setGuestTokenHash("guest-token-hash-789");
        guestDesign = customDesignRepository.save(guestDesign);

        CustomDesign userDesign = createDesign(user, category);
        userDesign.setGuestTokenHash("user-token-hash-789");
        userDesign = customDesignRepository.save(userDesign);

        var result = customDesignRepository.findByIdAndUserIsNullAndGuestTokenHash(
                guestDesign.getId(),
                "guest-token-hash-789"
        );

        assertTrue(result.isPresent());
        assertEquals(guestDesign.getId(), result.get().getId());

        assertTrue(customDesignRepository.findByIdAndUserIsNullAndGuestTokenHash(
                userDesign.getId(),
                "user-token-hash-789"
        ).isEmpty());
    }

    @Test
    void findByIdAndUser_IdForUpdate_shouldReturnDesignOnlyForCorrectUser() {
        User user1 = userRepository.save(
                createUser("Lock Owner", "lock-owner@example.com")
        );

        User user2 = userRepository.save(
                createUser("Other Lock User", "other-lock@example.com")
        );

        Category category = categoryRepository.save(
                Category.builder()
                        .name("Проекты для блокировки")
                        .build()
        );

        CustomDesign design = customDesignRepository.save(
                createDesign(user1, category)
        );

        var result = customDesignRepository.findByIdAndUser_IdForUpdate(
                design.getId(),
                user1.getId()
        );

        assertTrue(result.isPresent());
        assertEquals(design.getId(), result.get().getId());

        assertTrue(customDesignRepository.findByIdAndUser_IdForUpdate(
                design.getId(),
                user2.getId()
        ).isEmpty());
    }

    @Test
    void findByIdAndUser_IdForCatalog_shouldReturnDesignOnlyForCorrectUser() {
        User user1 = userRepository.save(
                createUser("Catalog Owner", "catalog-owner@example.com")
        );

        User user2 = userRepository.save(
                createUser("Other Catalog User", "other-catalog@example.com")
        );

        Category category = categoryRepository.save(
                Category.builder()
                        .name("Проекты для каталога")
                        .build()
        );

        CustomDesign design = customDesignRepository.save(
                createDesign(user1, category)
        );

        var result = customDesignRepository.findByIdAndUser_IdForCatalog(
                design.getId(),
                user1.getId()
        );

        assertTrue(result.isPresent());
        assertEquals(design.getId(), result.get().getId());

        assertTrue(customDesignRepository.findByIdAndUser_IdForCatalog(
                design.getId(),
                user2.getId()
        ).isEmpty());
    }

    private User createUser(String name, String email) {
        return User.builder()
                .name(name)
                .email(email)
                .password("encodedPassword")
                .role(Role.USER)
                .build();
    }

    private CustomDesign createDesign(User user, Category category) {
        return CustomDesign.builder()
                .user(user)
                .category(category)
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(false)
                .background(DesignBackground.INTERIOR)
                .lengthCm(120)
                .widthCm(70)
                .heightCm(4)
                .estimatedPrice(new BigDecimal("5000.00"))
                .build();
    }

    private CustomDesign createDesign(
            User user,
            Category category,
            java.time.Instant createdAt
    ) {
        return CustomDesign.builder()
                .user(user)
                .category(category)
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(false)
                .background(DesignBackground.INTERIOR)
                .lengthCm(120)
                .widthCm(70)
                .heightCm(4)
                .estimatedPrice(new BigDecimal("5000.00"))
                .createdAt(createdAt)
                .build();
    }
}
