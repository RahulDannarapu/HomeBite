
package com.homebite.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.homebite.backend.entity.DeliverySlot;

import jakarta.persistence.LockModeType;

@Repository
public interface DeliverySlotRepository extends JpaRepository<DeliverySlot, Long> {

    List<DeliverySlot> findByIsActiveTrue();

    boolean existsBySlotName(String slotName);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM DeliverySlot s WHERE s.id = :id")
    Optional<DeliverySlot> findByIdForUpdate(@Param("id") Long id);
}
