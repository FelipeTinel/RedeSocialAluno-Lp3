
package com.redesocial.backend.dto.studygroup;

public record StudyGroupChatEventDTO(
    EventType type,
    Long groupId,
    Long messageId,
    StudyGroupMessageResponseDTO message
) {
    public enum EventType {
        MESSAGE_CREATED,
        MESSAGE_DELETED
    }

    public static StudyGroupChatEventDTO created(StudyGroupMessageResponseDTO message) {
        return new StudyGroupChatEventDTO(
            EventType.MESSAGE_CREATED,
            message.studyGroupId(),
            message.id(),
            message
        );
    }

    public static StudyGroupChatEventDTO deleted(Long groupId, Long messageId) {
        return new StudyGroupChatEventDTO(
            EventType.MESSAGE_DELETED,
            groupId,
            messageId,
            null
        );
    }
}