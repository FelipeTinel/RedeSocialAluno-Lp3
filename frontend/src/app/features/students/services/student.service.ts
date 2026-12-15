import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import type { PageResponseDTO } from '../../../shared/dtos/page.dto';
import type { StudentSummaryDTO } from '../../../shared/dtos/student.dto';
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

  search(searchTerm: string, page = 0, size = 10) {
    const params = new HttpParams()
      .set('searchTerm', searchTerm.trim())
      .set('page', page)
      .set('size', size);

    return this.http.get<PageResponseDTO<StudentSummaryDTO>>('/api/students', { params });
  }
}