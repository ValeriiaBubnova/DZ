package com.example.dz_milena.repository;

import com.example.dz_milena.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long>{

    @Modifying()
    @Query(value = """
        UPDATE booking
           SET status = 'CANCELLED'
         WHERE status = 'RESERVED'
           AND paid = FALSE
           AND reserved_at < NOW() - (:minutes || ' minutes')::interval
        """, nativeQuery = true)
    int cancelOlderThanMinutes(@Param("minutes") int minutes);
}
