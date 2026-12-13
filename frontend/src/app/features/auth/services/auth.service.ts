import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, catchError, finalize, of, tap } from 'rxjs';
import { environment } from '../../../../environments/environment';
import {
  AuthResponseDTO,
  LoginRequestDTO,
  RegisterRequestDTO,
} from '../dtos/auth.dto';
import { StudentSummaryDTO } from '../../../shared/dtos/student.dto';

const STUDENT_KEY = 'current_student';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = environment.authApiUrl;

  private readonly studentSignal = signal<StudentSummaryDTO | null>(this.readStoredStudent());

  readonly currentStudent = this.studentSignal.asReadonly();
  readonly isAuthenticated = computed(() => Boolean(this.studentSignal()));

  login(credentials: LoginRequestDTO): Observable<AuthResponseDTO> {
    return this.http
      .post<AuthResponseDTO>(`${this.baseUrl}/login`, credentials)
      .pipe(tap((response) => this.persistSession(response)));
  }

  register(payload: RegisterRequestDTO): Observable<AuthResponseDTO> {
    return this.http
      .post<AuthResponseDTO>(`${this.baseUrl}/register`, payload)
      .pipe(tap((response) => this.persistSession(response)));
  }

  checkSession(): Observable<AuthResponseDTO | null> {
    return this.http.get<AuthResponseDTO>(`${this.baseUrl}/me`).pipe(
      tap((response) => this.persistSession(response)),
      catchError(() => {
        this.clearSession();
        return of(null);
      }),
    );
  }

  logout(): Observable<void> {
    return this.http
      .post<void>(`${this.baseUrl}/logout`, {})
      .pipe(finalize(() => this.clearSession()));
  }

  clearSession(): void {
    localStorage.removeItem(STUDENT_KEY);
    this.studentSignal.set(null);
  }

  private persistSession(response: AuthResponseDTO): void {
    localStorage.setItem(STUDENT_KEY, JSON.stringify(response.student));
    this.studentSignal.set(response.student);
  }

  private readStoredStudent(): StudentSummaryDTO | null {
    const raw = localStorage.getItem(STUDENT_KEY);
    if (!raw) {
      return null;
    }

    try {
      return JSON.parse(raw) as StudentSummaryDTO;
    } catch {
      localStorage.removeItem(STUDENT_KEY);
      return null;
    }
  }
}