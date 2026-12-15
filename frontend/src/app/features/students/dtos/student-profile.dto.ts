import type { StudentSummaryDTO } from '../../../shared/dtos/student.dto';

export interface StudentProfileResponseDTO extends StudentSummaryDTO {
  bio: string | null;
  bannerColor: string | null;
  followersCount: number;
  followingCount: number;
  isFollowing: boolean;
  isMe: boolean;
  registration?: string;
}

export interface StudentUpdateRequestDTO {
  registration: string;
  name: string;
  email: string;
  avatarUrl: string | null;
  bio: string | null;
  semester: number;
  course: string;
  bannerColor: string | null;
}

export interface ListStudentsParams {
  searchTerm?: string;
  page?: number;
  size?: number;
}