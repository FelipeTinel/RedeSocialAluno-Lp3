import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import type { StudentProfileResponseDTO } from '../dtos/student-profile.dto';

@Injectable({ providedIn: 'root' })
export class StudentService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = `${environment.apiUrl}/students`;

  getMe(): Observable<StudentProfileResponseDTO> {
    return this.http.get<StudentProfileResponseDTO>(`${this.apiUrl}/me`);
  }

  getById(id: number): Observable<StudentProfileResponseDTO> {
    return this.http.get<StudentProfileResponseDTO>(`${this.apiUrl}/${id}`);
  }
}