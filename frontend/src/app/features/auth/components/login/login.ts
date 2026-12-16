import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { AuthService } from '../../services/auth.service';
import { nonBlankValidator } from '../../../../shared/utils/form-validators.util';
import { extractApiErrorMessage } from '../../../../shared/utils/http-error.util';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './login.html',
})
export class Login {
  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  readonly isSubmitting = signal(false);
  readonly showPassword = signal(false);
  readonly errorMessage = signal<string | null>(null);

  // validações do formulário de login
  readonly form = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email, nonBlankValidator]],
    password: ['', [Validators.required, nonBlankValidator]],
  });

  togglePasswordVisibility(): void {
    this.showPassword.update((visible) => !visible);
  }

  // envia credenciais para autenticação
  submit(): void {
    // bloqueia envio com formulário inválido
    if (this.form.invalid || this.isSubmitting()) {
      this.form.markAllAsTouched();
      return;
    }

    this.errorMessage.set(null);
    this.isSubmitting.set(true);

    const { email, password } = this.form.getRawValue();

    this.authService
      .login({ email: email.trim(), password })
      .pipe(finalize(() => this.isSubmitting.set(false)))
      .subscribe({
        next: () => {
          // redireciona para o feed
          void this.router.navigate(['/']);
        },
        error: (err) => {
          this.errorMessage.set(
            extractApiErrorMessage(err, 'E-mail ou senha inválidos.')
          );
        },
      });
  }
}
