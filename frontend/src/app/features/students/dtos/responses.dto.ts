export interface StudentProfileResponseDTO {
  id: string;
  registration: string;
  name: string;
  email: string;
  course: string;
  semester: number;
  bio: string;
  avatarUrl: string;
  followersCount: number;
  followingCount: number;
  isFollowing: boolean;
}

export type StudentSummaryDTO = Pick<
  StudentProfileResponseDTO,
  'id' | 'registration' | 'name' | 'email' | 'course' | 'semester' | 'avatarUrl' >;

export interface AuthResponseDTO {
  accessToken: string;
  student: StudentSummaryDTO;
}