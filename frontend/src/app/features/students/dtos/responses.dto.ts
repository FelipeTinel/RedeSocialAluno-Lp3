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

export type StundentSummaryDTO = Pick<
  StudentProfileResponseDTO,
  'id' | 'registration' | 'name' | 'email' | 'course' | 'semester' | 'avatarUrl' >;

export interface AuthResponseDTO {
  acessToken: string;
  student: StundentSummaryDTO;
}