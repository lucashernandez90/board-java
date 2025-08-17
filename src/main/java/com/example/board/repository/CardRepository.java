package com.example.board.repository;

import com.example.board.domain.Card;
import com.example.board.domain.BoardColumn;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface CardRepository extends JpaRepository<Card, UUID> {
    List<Card> findByColumnOrderByPositionAsc(BoardColumn column);
    Optional<Card> findFirstByColumnOrderByPositionDesc(BoardColumn column);
}
