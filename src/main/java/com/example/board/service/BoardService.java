package com.example.board.service;

import com.example.board.domain.BoardColumn;
import com.example.board.domain.Card;
import com.example.board.dto.CreateCardRequest;
import com.example.board.dto.CreateColumnRequest;
import com.example.board.dto.MoveCardRequest;
import com.example.board.dto.UpdateCardRequest;
import com.example.board.repository.BoardColumnRepository;
import com.example.board.repository.CardRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class BoardService {
    private final BoardColumnRepository columnRepo;
    private final CardRepository cardRepo;

    public BoardService(BoardColumnRepository columnRepo, CardRepository cardRepo) {
        this.columnRepo = columnRepo;
        this.cardRepo = cardRepo;
    }

    public List<BoardColumn> listBoard() {
        return columnRepo.findAllByOrderByPositionAsc();
    }

    @Transactional
    public BoardColumn createColumn(CreateColumnRequest req) {
        BoardColumn c = new BoardColumn();
        c.setName(Objects.requireNonNull(req.name()));
        Integer pos = req.position();
        if (pos == null) {
            int max = columnRepo.findAll().stream().mapToInt(BoardColumn::getPosition).max().orElse(0);
            c.setPosition(max + 1);
        } else {
            c.setPosition(pos);
        }
        return columnRepo.save(c);
    }

    @Transactional
    public Card createCard(CreateCardRequest req) {
        BoardColumn col = columnRepo.findById(Objects.requireNonNull(req.columnId()))
                .orElseThrow(() -> new NoSuchElementException("Column not found"));

        Card card = new Card();
        card.setTitle(Objects.requireNonNull(req.title()));
        card.setDescription(req.description());
        card.setColumn(col);

        Integer pos = req.position();
        int newPos;
        if (pos == null) {
            int max = cardRepo.findFirstByColumnOrderByPositionDesc(col).map(Card::getPosition).orElse(0);
            newPos = max + 1;
        } else {
            newPos = Math.max(1, pos);
            // shift cards at or after newPos
            List<Card> cards = cardRepo.findByColumnOrderByPositionAsc(col);
            for (Card c : cards) {
                if (c.getPosition() >= newPos) c.setPosition(c.getPosition() + 1);
            }
            cardRepo.saveAll(cards);
        }
        card.setPosition(newPos);
        return cardRepo.save(card);
    }

    @Transactional
    public Card updateCard(UUID cardId, UpdateCardRequest req) {
        Card card = cardRepo.findById(cardId).orElseThrow(() -> new NoSuchElementException("Card not found"));
        if (req.title() != null) card.setTitle(req.title());
        if (req.description() != null) card.setDescription(req.description());
        return card;
    }

    @Transactional
    public void deleteCard(UUID cardId) {
        Card card = cardRepo.findById(cardId).orElseThrow(() -> new NoSuchElementException("Card not found"));
        BoardColumn col = card.getColumn();
        int oldPos = card.getPosition();
        cardRepo.delete(card);

        // compact positions
        List<Card> cards = cardRepo.findByColumnOrderByPositionAsc(col);
        for (Card c : cards) {
            if (c.getPosition() > oldPos) c.setPosition(c.getPosition() - 1);
        }
        cardRepo.saveAll(cards);
    }

    @Transactional
    public Card moveCard(UUID cardId, MoveCardRequest req) {
        Card card = cardRepo.findById(cardId).orElseThrow(() -> new NoSuchElementException("Card not found"));
        BoardColumn source = card.getColumn();
        BoardColumn target = columnRepo.findById(Objects.requireNonNull(req.targetColumnId()))
                .orElseThrow(() -> new NoSuchElementException("Target column not found"));

        int targetPos = Optional.ofNullable(req.targetPosition()).orElse(Integer.MAX_VALUE);

        if (source.getId().equals(target.getId())) {
            // moving within the same column
            int oldPos = card.getPosition();
            List<Card> cards = cardRepo.findByColumnOrderByPositionAsc(source);
            int size = cards.size();
            targetPos = Math.max(1, Math.min(targetPos, size));
            for (Card c : cards) {
                if (c.getId().equals(card.getId())) continue;
                int p = c.getPosition();
                if (oldPos < targetPos && p > oldPos && p <= targetPos) {
                    c.setPosition(p - 1);
                } else if (oldPos > targetPos && p >= targetPos && p < oldPos) {
                    c.setPosition(p + 1);
                }
            }
            card.setPosition(targetPos);
            cardRepo.saveAll(cards);
            return card;
        } else {
            // remove from source (compact)
            int oldPos = card.getPosition();
            List<Card> sourceCards = cardRepo.findByColumnOrderByPositionAsc(source);
            for (Card c : sourceCards) {
                if (!c.getId().equals(card.getId()) && c.getPosition() > oldPos) {
                    c.setPosition(c.getPosition() - 1);
                }
            }
            cardRepo.saveAll(sourceCards);

            // insert into target
            List<Card> targetCards = cardRepo.findByColumnOrderByPositionAsc(target);
            int size = targetCards.size();
            int insertPos = targetPos == Integer.MAX_VALUE ? size + 1 : Math.max(1, Math.min(targetPos, size + 1));
            for (Card c : targetCards) {
                if (c.getPosition() >= insertPos) c.setPosition(c.getPosition() + 1);
            }
            card.setColumn(target);
            card.setPosition(insertPos);
            cardRepo.saveAll(targetCards);
            return card;
        }
    }
}
