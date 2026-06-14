package com.example.bam.accesscontrol.repository;

import com.example.bam.accesscontrol.entity.AccessPermission;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccessPermissionRepository extends JpaRepository<AccessPermission, Long> {

    List<AccessPermission> findByUserId(Long userId);

    List<AccessPermission> findByUserIdAndBuildingIdAndLocationIdAndActiveTrue(
            Long userId,
            Long buildingId,
            Long locationId
    );
}
