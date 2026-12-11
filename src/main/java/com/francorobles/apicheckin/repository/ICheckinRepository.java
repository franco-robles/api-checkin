package com.francorobles.apicheckin.repository;

import com.francorobles.apicheckin.entity.CheckInEntity;
import org.hibernate.annotations.processing.SQL;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ICheckinRepository extends JpaRepository<CheckInEntity, Long> {
    List<CheckInEntity> findAllByOrderByFechaCreacionDesc();
    List<CheckInEntity> findByCargadoOrderByFechaCreacionDesc(boolean cargado);

}
