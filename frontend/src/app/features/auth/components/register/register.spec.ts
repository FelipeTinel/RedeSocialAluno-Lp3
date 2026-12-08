import { HttpErrorResponse } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { vi } from 'vitest';
import type { AuthResponseDTO } from '../../dtos/auth.dto';
import { AuthService } from '../../services/auth.service';
import { Register } from './register';

describe('Register', () => {
  let authServiceMock: { register: ReturnType<typeof vi.fn> };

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
      register: vi.fn(),
    };

    await TestBed.configureTestingModule({
      imports: [Register],
      providers: [
        provideRouter([]),
        { provide: AuthService, useValue: authServiceMock },
      ],
    }).compileComponents();
  });

  it('should not call AuthService.register when form is invalid', () => {
    const fixture = TestBed.createComponent(Register);
    fixture.detectChanges();

    fixture.componentInstance.submit();

    expect(authServiceMock.register).not.toHaveBeenCalled();
    expect(fixture.componentInstance.form.controls.name.touched).toBe(true);
    expect(fixture.componentInstance.form.controls.email.touched).toBe(true);
  });

  it('should call AuthService.register and navigate home on success', () => {
    authServiceMock.register.mockReturnValue(of(sampleResponse));
    const router = TestBed.inject(Router);
    const navigateSpy = vi.spyOn(router, 'navigate').mockResolvedValue(true);

    const fixture = TestBed.createComponent(Register);
    fixture.detectChanges();

    fixture.componentInstance.form.setValue({
      name: '  Ana Souza  ',
      registration: ' 202610001 ',
      course: ' Sistemas de Informação ',
      semester: 4,
      email: 'ana.souza@uneb.br',
      password: 'secret123',
    });
    fixture.componentInstance.submit();

    expect(authServiceMock.register).toHaveBeenCalledWith({
      name: 'Ana Souza',
      registration: '202610001',
      course: 'Sistemas de Informação',
      semester: 4,
      email: 'ana.souza@uneb.br',
      password: 'secret123',
    });
    expect(navigateSpy).toHaveBeenCalledWith(['/']);
    expect(fixture.componentInstance.isSubmitting()).toBe(false);
  });

  it('should display API error message on register failure', () => {
    const error = new HttpErrorResponse({
      status: 409,
      error: { message: 'Email já cadastrado' },
    });
    authServiceMock.register.mockReturnValue(throwError(() => error));

    const fixture = TestBed.createComponent(Register);
    fixture.detectChanges();

    fixture.componentInstance.form.setValue({
      name: 'Ana Souza',
      registration: '202610001',
      course: 'Sistemas de Informação',
      semester: 4,
      email: 'ana.souza@uneb.br',
      password: 'secret123',
    });
    fixture.componentInstance.submit();

    expect(fixture.componentInstance.errorMessage()).toBe('Email já cadastrado');
    expect(fixture.componentInstance.isSubmitting()).toBe(false);
  });
});
