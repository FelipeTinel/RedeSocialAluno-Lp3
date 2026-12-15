import type { StudentSummaryDTO } from '../../../shared/dtos/student.dto';

export interface PostRequestDTO {
  content: string;
  imageUrl?: string | null;
}

export interface PostResponseDTO {
  id: number;
  content: string;
  imageUrl: string | null;
  author: StudentSummaryDTO;
  likesCount: number;
  commentsCount: number;
  likedByMe: boolean;
  createdAt: string;
  updatedAt: string | null;
}

export interface CommentRequestDTO {
  content: string;
}

export interface CommentResponseDTO {
  id: number;
  postId: number;
  content: string;
  author: StudentSummaryDTO;
  createdAt: string;
}

export interface PostLikeResponseDTO {
  postId: number;
  likesCount: number;
  likedByMe: boolean;
}

export interface PostReportRequestDTO {
  reason: string;
}

export interface PostReportResponseDTO {
  postId: number;
  reportsCount: number;
  hidden: boolean;
}
