
package com.homebite.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.homebite.backend.entity.KitchenSettings;

@Repository
public interface KitchenSettingsRepository
        extends JpaRepository<KitchenSettings, Long> {

}
