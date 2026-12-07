import { HttpErrorResponse } from '@angular/common/http';
import type { ApiErrorResponseDTO } from '../dtos/api-error.dto';

export function extractApiErrorMessage(error: unknown, fallbackMessage: string): string {
  if (error instanceof HttpErrorResponse) {
    const apiError = error.error as Partial<ApiErrorResponseDTO> | null;

    if (apiError?.fieldErrors) {
      const firstFieldError = Object.values(apiError.fieldErrors)[0];
      if (firstFieldError) {
        return firstFieldError;
      }
    }

    if (apiError?.message) {
      return apiError.message;
    }

    if (error.status === 0) {
      return 'Não foi possível conectar ao servidor. Verifique se o backend está em execução.';
    }
  }

  return fallbackMessage;
}
