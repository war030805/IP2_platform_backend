package be.kdg.platformbackend.chat.infrastructure.jpa;

import be.kdg.platformbackend.chat.domain.ChatType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface JpaMessageRepository extends JpaRepository<JpaMessageEntity, UUID> {
    @Query("""
            SELECT m
            FROM JpaMessageEntity m
            where m.chatId= :chatId and m.chatType= :chatType
            ORDER BY m.sendTime ASC
            """)
    List<JpaMessageEntity> findAllByChatIdAndType(UUID chatId, ChatType chatType);

    @Modifying
    @Query("""
    delete from JpaMessageEntity m
    where m.chatType = :chatType
      and m.chatId   = :chatId
""")
    int deleteByChatIdAndType(UUID chatId, ChatType chatType);
}
