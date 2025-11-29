package com.hft.portfolio.controller;

import com.hft.portfolio.entity.Position;
import com.hft.portfolio.repository.PositionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/positions")
public class PositionController {

    @Autowired
    private PositionRepository positionRepository;

    @GetMapping("/{userId}")
    public ResponseEntity<List<Position>> getUserPositions(@PathVariable String userId) {
        List<Position> positions = positionRepository.findByUserId(userId);
        return ResponseEntity.ok(positions);
    }

    @GetMapping("/{userId}/{symbol}")
    public ResponseEntity<Position> getUserPosition(
            @PathVariable String userId,
            @PathVariable String symbol) {
        return positionRepository.findByUserIdAndSymbol(userId, symbol)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
