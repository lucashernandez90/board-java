package com.example.board.controller;

import com.example.board.domain.BoardColumn;
import com.example.board.domain.Card;
import com.example.board.dto.CreateCardRequest;
import com.example.board.dto.CreateColumnRequest;
import com.example.board.dto.MoveCardRequest;
import com.example.board.dto.UpdateCardRequest;
import com.example.board.service.BoardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
public class BoardController {

    private final BoardService service;

    public BoardController(BoardService service) {
        this.service = service;
    }

    @GetMapping("/columns")
    public List<BoardColumn> listBoard() {
        return service.listBoard();
    }

    @PostMapping("/columns")
    public ResponseEntity<BoardColumn> createColumn(@RequestBody CreateColumnRequest req) {
        BoardColumn c = service.createColumn(req);
        return ResponseEntity.ok(c);
    }

    @PostMapping("/cards")
    public ResponseEntity<Card> createCard(@RequestBody CreateCardRequest req) {
        Card c = service.createCard(req);
        return ResponseEntity.ok(c);
    }

    @PatchMapping("/cards/{id}")
    public ResponseEntity<Card> updateCard(@PathVariable UUID id, @RequestBody UpdateCardRequest req) {
        Card c = service.updateCard(id, req);
        return ResponseEntity.ok(c);
    }

    @PatchMapping("/cards/{id}/move")
    public ResponseEntity<Card> moveCard(@PathVariable UUID id, @RequestBody MoveCardRequest req) {
        Card c = service.moveCard(id, req);
        return ResponseEntity.ok(c);
    }

    @DeleteMapping("/cards/{id}")
    public ResponseEntity<Void> deleteCard(@PathVariable UUID id) {
        service.deleteCard(id);
        return ResponseEntity.noContent().build();
    }
}
