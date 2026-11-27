package fr.greenoasis.controller.dto;

import fr.greenoasis.domain.Message;

public record MessageDto(Long id, String content, String createdAt) {

    public static MessageDto from(Message message) {
        return new MessageDto(message.getId(), message.getContent(), message.getCreatedAt().toString());
    }
}
