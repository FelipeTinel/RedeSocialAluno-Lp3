export interface ApiErrorResponseDTO {
  status: number;
  error: string;
  message: string;
  fieldErrors: Record<string, string> | null;
  timestamp: string;
}
