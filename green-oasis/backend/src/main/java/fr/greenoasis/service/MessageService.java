package fr.greenoasis.service;

import fr.greenoasis.controller.dto.MessageDto;
import fr.greenoasis.domain.Message;
import fr.greenoasis.repository.MessageRepository;
import fr.greenoasis.rules.MessageRules;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MessageService {

    private final MessageRepository repository;

    public MessageService(MessageRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<MessageDto> latestMessages() {
        return repository.findTop20ByOrderByCreatedAtDesc().stream()
                .map(MessageDto::from)
                .toList();
    }

    @Transactional
    public MessageDto create(String content) {
        String validContent = MessageRules.validateAndNormalize(content);
        Message saved = repository.save(new Message(validContent, OffsetDateTime.now()));
        return MessageDto.from(saved);
    }
}
