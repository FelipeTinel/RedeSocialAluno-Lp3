export interface StudentResumeDTO {
  id: number;
  name: number;
}

export interface AuthResponseDTO {
  acessToken: string;
  student: StudentResumeDTO;
}