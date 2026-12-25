package com.kisankhata.repository;

import com.kisankhata.entity.PayType;
import com.kisankhata.entity.WageRateFloor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WageRateFloorRepository extends JpaRepository<WageRateFloor, PayType> {
}
