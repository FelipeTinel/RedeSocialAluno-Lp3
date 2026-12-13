export interface NotificationDTO {
    id: number,
    type: "LIKE" | "COMMENT",
    actorName: string,
    actorAvatarURL?: string,
    postID: number,
    postPreview?: string,
    read: boolean,
    createdAt: string
}