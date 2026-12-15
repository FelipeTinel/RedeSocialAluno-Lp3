import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import type { StudentProfileResponseDTO } from '../dtos/student-profile.dto';

@Injectable({ providedIn: 'root' })
export class StudentService {
  private readonly http = inject(HttpClient);

  getMe() {
    return this.http.get<StudentProfileResponseDTO>('/api/students/me');
  }

  getById(id: number) {
    return this.http.get<StudentProfileResponseDTO>(`/api/students/${id}`);
  }
}