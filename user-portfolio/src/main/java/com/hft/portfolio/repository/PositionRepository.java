package com.hft.portfolio.repository;

import com.hft.portfolio.entity.Position;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PositionRepository extends JpaRepository<Position, Long> {
    List<Position> findByUserId(String userId);

    Optional<Position> findByUserIdAndSymbol(String userId, String symbol);
}
