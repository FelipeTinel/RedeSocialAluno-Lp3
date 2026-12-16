import { AbstractControl, ValidationErrors } from '@angular/forms';

// rejeita texto apenas com espaços
export function nonBlankValidator(control: AbstractControl): ValidationErrors | null {
  const value = control.value;
  if (typeof value !== 'string') {
    return null;
  }
  return value.trim().length === 0 ? { blank: true } : null;
}
