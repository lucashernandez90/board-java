package com.example.board.dto;

import java.util.UUID;

public record CreateCardRequest(UUID columnId, String title, String description, Integer position) {}
