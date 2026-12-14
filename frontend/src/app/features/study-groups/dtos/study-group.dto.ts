import type { StudentSummaryDTO } from '../../../shared/dtos/student.dto';

export interface StudyGroupRequestDTO {
  name: string;
  subject: string;
  description?: string | null;
  imageUrl?: string | null;
}

export interface StudyGroupResponseDTO {
  id: number;
  name: string;
  subject: string;
  description: string | null;
  imageUrl: string | null;
  creator: StudentSummaryDTO;
  membersCount: number;
  joinedByMe: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface StudyGroupMembershipResponseDTO {
  groupId: number;
  membersCount: number;
  joinedByMe: boolean;
}

export interface StudyGroupMessageRequestDTO {
  content: string;
}

export type StudyGroupChatEventType = 'MESSAGE_CREATED' | 'MESSAGE_DELETED';
export interface StudyGroupChatEventDTO {
  type: StudyGroupChatEventType;
  groupId: number;
  messageId: number;
  message: StudyGroupMessageResponseDTO | null;
}

export interface StudyGroupMessageResponseDTO {
  id: number;
  studyGroupId: number;
  content: string;
  sender: StudentSummaryDTO;
  createdAt: string;
}

export interface StudyGroupPostResponseDTO {
  id: number;
  studyGroupId: number;
  studyGroupName: string;
  content: string;
  imageUrl: string | null;
  author: StudentSummaryDTO;
  likesCount: number;
  commentsCount: number;
  likedByMe: boolean;
  createdAt: string;
}
