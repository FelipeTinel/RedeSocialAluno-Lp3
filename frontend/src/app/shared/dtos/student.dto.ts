export interface StudentSummaryDTO {
  id: number;
  registration: string;
  name: string;
  email: string;
  course: string;
  semester: number;
  avatarUrl: string | null;
}