import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { AuthService } from '../../services/auth.service';
import { nonBlankValidator } from '../../../../shared/utils/form-validators.util';
import { extractApiErrorMessage } from '../../../../shared/utils/http-error.util';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './register.html',
})
export class Register {
  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  readonly isSubmitting = signal(false);
  readonly showPassword = signal(false);
  readonly errorMessage = signal<string | null>(null);

  // validações do formulário de cadastro
  readonly form = this.fb.nonNullable.group({
    name: ['', [Validators.required, nonBlankValidator]],
    registration: ['', [Validators.required, nonBlankValidator]],
    course: ['', [Validators.required, nonBlankValidator]],
    semester: [1, [Validators.required, Validators.min(1), Validators.max(20)]],
    email: ['', [Validators.required, Validators.email, nonBlankValidator]],
    password: ['', [Validators.required, nonBlankValidator, Validators.minLength(6)]],
  });

  togglePasswordVisibility(): void {
    this.showPassword.update((visible) => !visible);
  }

  // envia dados para cadastro
  submit(): void {
    // bloqueia envio com formulário inválido
    if (this.form.invalid || this.isSubmitting()) {
      this.form.markAllAsTouched();
      return;
    }

    this.errorMessage.set(null);
    this.isSubmitting.set(true);

    const raw = this.form.getRawValue();

    this.authService
      .register({
        name: raw.name.trim(),
        registration: raw.registration.trim(),
        course: raw.course.trim(),
        semester: Number(raw.semester),
        email: raw.email.trim(),
        password: raw.password,
      })
      .pipe(finalize(() => this.isSubmitting.set(false)))
      .subscribe({
        next: () => {
          // redireciona para o feed
          void this.router.navigate(['/']);
        },
        error: (err) => {
          this.errorMessage.set(
            extractApiErrorMessage(err, 'Não foi possível concluir o cadastro.')
          );
        },
      });
  }
}
