import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import type { PageResponseDTO } from '../../../shared/dtos/page.dto';
import type { StudentSummaryDTO } from '../../../shared/dtos/student.dto';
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

  search(searchTerm: string, page = 0, size = 10) {
    const params = new HttpParams()
      .set('searchTerm', searchTerm.trim())
      .set('page', page)
      .set('size', size);

    return this.http.get<PageResponseDTO<StudentSummaryDTO>>('/api/students', { params });
  }
}