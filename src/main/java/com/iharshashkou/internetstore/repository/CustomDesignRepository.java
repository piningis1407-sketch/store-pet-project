package com.iharshashkou.internetstore.repository;

import com.iharshashkou.internetstore.entity.customDesignEntity.CustomDesign;
import com.iharshashkou.internetstore.entity.customDesignEntity.CustomDesignStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CustomDesignRepository extends JpaRepository<CustomDesign, Long> {

    // Проекты конкретного пользователя
    List<CustomDesign> findAllByUser_IdOrderByCreatedAtDesc(Long userId);

    // Поиск проекта с проверкой владельца
    Optional<CustomDesign> findByIdAndUser_Id(Long designId, Long userId);

    // Все проекты для администратора
    List<CustomDesign> findAllByOrderByCreatedAtDesc();

    // Поиск гостевого проекта по хешу токена
    Optional<CustomDesign> findByGuestTokenHash(String guestTokenHash);

    //Проверка ID проекта и секретного токена для отсутствия возможности отправить на рассмотрение чужой проект, зная только его ID
    Optional<CustomDesign> findByIdAndGuestTokenHash(
            Long designId,
            String guestTokenHash
    );

    Optional<CustomDesign> findByIdAndUserIsNullAndGuestTokenHash(
            Long designId,
            String guestTokenHash
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT d
        FROM CustomDesign d
        WHERE d.id = :designId
          AND d.user.id = :userId
        """)
    Optional<CustomDesign> findByIdAndUser_IdForUpdate(
            @Param("designId") Long designId,
            @Param("userId") Long userId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT d
    FROM CustomDesign d
    WHERE d.id = :designId
      AND d.user.id = :userId
    """)
    Optional<CustomDesign> findByIdAndUser_IdForCatalog(
            @Param("designId") Long designId,
            @Param("userId") Long userId
    );

    Optional<CustomDesign> findByIdAndStatus(
            Long designId,
            CustomDesignStatus status
    );

}