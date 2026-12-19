package com.koda.kodaticket.repository;

import com.koda.kodaticket.dto.SeatStatusCount;
import com.koda.kodaticket.dto.ShowtimeSeatResponse;
import com.koda.kodaticket.entity.SeatStatus;
import com.koda.kodaticket.entity.ShowtimeSeat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ShowtimeSeatRepository extends JpaRepository<ShowtimeSeat, Long> {

    /**
     * Membuat seat inventory dengan SATU statement INSERT ... SELECT.
     * Alternatif saveAll(...) per entity akan menghasilkan satu INSERT per kursi, karena
     * Hibernate tidak bisa mem-batch insert pada kolom IDENTITY.
     */
    @Modifying
    @Query(value = """
            INSERT INTO showtime_seats (showtime_id, seat_id, status)
            SELECT CAST(:showtimeId AS BIGINT), se.id, 'AVAILABLE'
            FROM seats se
            WHERE se.studio_id = :studioId
            """, nativeQuery = true)
    int createInventory(@Param("showtimeId") Long showtimeId, @Param("studioId") Long studioId);

    @Query("""
            select new com.koda.kodaticket.dto.ShowtimeSeatResponse(
                ss.id, se.id, se.rowLabel, se.seatNumber, ss.status)
            from ShowtimeSeat ss join ss.seat se
            where ss.showtime.id = :showtimeId
            order by se.rowLabel, se.seatNumber
            """)
    List<ShowtimeSeatResponse> findSeatMap(@Param("showtimeId") Long showtimeId);

    @Query("""
            select new com.koda.kodaticket.dto.ShowtimeSeatResponse(
                ss.id, se.id, se.rowLabel, se.seatNumber, ss.status)
            from ShowtimeSeat ss join ss.seat se
            where ss.showtime.id = :showtimeId and ss.status = :status
            order by se.rowLabel, se.seatNumber
            """)
    List<ShowtimeSeatResponse> findSeatMapByStatus(@Param("showtimeId") Long showtimeId,
                                                   @Param("status") SeatStatus status);

    @Query("""
            select new com.koda.kodaticket.dto.SeatStatusCount(ss.status, count(ss))
            from ShowtimeSeat ss
            where ss.showtime.id = :showtimeId
            group by ss.status
            """)
    List<SeatStatusCount> countByStatus(@Param("showtimeId") Long showtimeId);

    boolean existsByShowtimeIdAndStatusNot(Long showtimeId, SeatStatus status);

    boolean existsBySeatId(Long seatId);
}
