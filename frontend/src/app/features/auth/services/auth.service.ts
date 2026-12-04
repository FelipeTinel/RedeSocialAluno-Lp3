import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../../environments/environment.development';
import {
  AuthResponseDTO,
  LoginRequestDTO,
  RegisterRequestDTO,
} from '../dtos/auth.dto';
import { StudentSummaryDTO } from '../../../shared/dtos/student.dto';

const TOKEN_KEY = 'access_token';
const STUDENT_KEY = 'current_student';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/auth`;

  private readonly tokenSignal = signal<string | null>(localStorage.getItem(TOKEN_KEY));
  private readonly studentSignal = signal<StudentSummaryDTO | null>(this.readStoredStudent());

  readonly token = this.tokenSignal.asReadonly();
  readonly currentStudent = this.studentSignal.asReadonly();
  readonly isAuthenticated = computed(() => Boolean(this.tokenSignal()));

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

  private persistSession(response: AuthResponseDTO): void {
    localStorage.setItem(TOKEN_KEY, response.accessToken);
    localStorage.setItem(STUDENT_KEY, JSON.stringify(response.student));
    this.tokenSignal.set(response.accessToken);
    this.studentSignal.set(response.student);
  }

  logout(): void {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(STUDENT_KEY);
    this.tokenSignal.set(null);
    this.studentSignal.set(null);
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