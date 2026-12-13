import type { StudentSummaryDTO } from "../../../shared/dtos/student.dto";

export interface AuthResponseDTO {
  student: StudentSummaryDTO;
}

export interface RegisterRequestDTO {
    registration: string;
    name: string;
    email: string;
    password: string;
    course: string;
    semester: number;
}

export type LoginRequestDTO = Pick<RegisterRequestDTO, 'email' | 'password'>