package com.example.board.repository;

import com.example.board.domain.BoardColumn;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface BoardColumnRepository extends JpaRepository<BoardColumn, UUID> {
    List<BoardColumn> findAllByOrderByPositionAsc();
}
