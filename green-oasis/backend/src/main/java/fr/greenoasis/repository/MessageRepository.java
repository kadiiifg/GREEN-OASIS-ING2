package fr.greenoasis.repository;

import fr.greenoasis.domain.Message;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findTop20ByOrderByCreatedAtDesc();
}
