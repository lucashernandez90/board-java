package com.example.board.dto;

import java.util.UUID;

public record MoveCardRequest(UUID targetColumnId, Integer targetPosition) {}
