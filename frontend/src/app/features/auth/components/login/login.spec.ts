import { HttpErrorResponse } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { vi } from 'vitest';
import type { AuthResponseDTO } from '../../dtos/auth.dto';
import { AuthService } from '../../services/auth.service';
import { Login } from './login';

describe('Login', () => {
  let authServiceMock: { login: ReturnType<typeof vi.fn> };

  const sampleResponse: AuthResponseDTO = {
    accessToken: 'jwt-token',
    student: {
      id: 1,
      registration: '202610001',
      name: 'Ana Souza',
      email: 'ana.souza@uneb.br',
      course: 'Sistemas de Informação',
      semester: 4,
      avatarUrl: null,
    },
  };

  beforeEach(async () => {
    authServiceMock = {
      login: vi.fn(),
    };

    await TestBed.configureTestingModule({
      imports: [Login],
      providers: [
        provideRouter([]),
        { provide: AuthService, useValue: authServiceMock },
      ],
    }).compileComponents();
  });

  it('should not call AuthService.login when form is invalid', () => {
    const fixture = TestBed.createComponent(Login);
    fixture.detectChanges();

    fixture.componentInstance.submit();

    expect(authServiceMock.login).not.toHaveBeenCalled();
    expect(fixture.componentInstance.form.controls.email.touched).toBe(true);
    expect(fixture.componentInstance.form.controls.password.touched).toBe(true);
  });

  it('should call AuthService.login and navigate home on success', () => {
    authServiceMock.login.mockReturnValue(of(sampleResponse));
    const router = TestBed.inject(Router);
    const navigateSpy = vi.spyOn(router, 'navigate').mockResolvedValue(true);

    const fixture = TestBed.createComponent(Login);
    fixture.detectChanges();

    fixture.componentInstance.form.setValue({
      email: 'ana.souza@uneb.br',
      password: 'secret',
    });
    fixture.componentInstance.submit();

    expect(authServiceMock.login).toHaveBeenCalledWith({
      email: 'ana.souza@uneb.br',
      password: 'secret',
    });
    expect(navigateSpy).toHaveBeenCalledWith(['/']);
    expect(fixture.componentInstance.isSubmitting()).toBe(false);
  });

  it('should display API error message on login failure', () => {
    const error = new HttpErrorResponse({
      status: 401,
      error: { message: 'Credenciais inválidas.' },
    });
    authServiceMock.login.mockReturnValue(throwError(() => error));

    const fixture = TestBed.createComponent(Login);
    fixture.detectChanges();

    fixture.componentInstance.form.setValue({
      email: 'ana.souza@uneb.br',
      password: 'wrong',
    });
    fixture.componentInstance.submit();

    expect(fixture.componentInstance.errorMessage()).toBe('Credenciais inválidas.');
    expect(fixture.componentInstance.isSubmitting()).toBe(false);
  });
});
