package com.example.board.domain;

import jakarta.persistence.*;
import java.util.*;

@Entity
@Table(name = "board_column")
public class BoardColumn {
    @Id
    @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false)
    private int position;

    @OneToMany(mappedBy = "column", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position ASC")
    private List<Card> cards = new ArrayList<>();

    public BoardColumn() {
        this.id = UUID.randomUUID();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getPosition() { return position; }
    public void setPosition(int position) { this.position = position; }

    public List<Card> getCards() { return cards; }

    // helpers
    public void addCard(Card card) {
        cards.add(card);
        card.setColumn(this);
    }
}
