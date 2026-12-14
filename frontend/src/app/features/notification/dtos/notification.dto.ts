export type NotificationType = "LIKE" | "COMMENT";

export interface NotificationResponseDTO {
    id: number,
    type: NotificationResponseDTO,
    actorName: string,
    actorAvatarURL?: string,
    postID: number,
    postPreview?: string,
    read: boolean,
    createdAt: string
}

export interface MarkNotificationAsReadDTO {
    notificationId: number;
}