export interface StudentSummaryDTO {
  id: number;
  name: string;
  email: string;
  course: string;
  semester: number;
  avatarUrl: string | null;
}