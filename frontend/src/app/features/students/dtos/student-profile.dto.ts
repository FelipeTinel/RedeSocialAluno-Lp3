import type { StudentSummaryDTO } from '../../../shared/dtos/student.dto';

export interface StudentProfileResponseDTO extends StudentSummaryDTO {
  bio: string | null;
  followersCount: number;
  followingCount: number;
  isFollowing: boolean;
  isMe: boolean;
}