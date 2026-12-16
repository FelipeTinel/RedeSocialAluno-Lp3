import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { PageResponseDTO } from '../../../shared/dtos/page.dto';
import { StudentSummaryDTO } from '../../../shared/dtos/student.dto';
import type { ListStudentsParams, StudentProfileResponseDTO, StudentUpdateRequestDTO } from '../dtos/student-profile.dto';

@Injectable({ providedIn: 'root' })
export class StudentService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = `${environment.apiUrl}/students`;

  // busca perfil do aluno logado
  getMe(): Observable<StudentProfileResponseDTO> {
    return this.http.get<StudentProfileResponseDTO>(`${this.apiUrl}/me`);
  }

  // busca perfil por ID
  getById(id: number): Observable<StudentProfileResponseDTO> {
    return this.http.get<StudentProfileResponseDTO>(`${this.apiUrl}/${id}`);
  }

  // lista alunos com filtros
  list(options: ListStudentsParams = {}): Observable<PageResponseDTO<StudentSummaryDTO>> {
    let params = new HttpParams();

    if (options.searchTerm && options.searchTerm.trim()) {
      params = params.set('searchTerm', options.searchTerm.trim());
    }
    if (options.page !== undefined) {
      params = params.set('page', options.page);
    }
    if (options.size !== undefined) {
      params = params.set('size', options.size);
    }

    return this.http.get<PageResponseDTO<StudentSummaryDTO>>(this.apiUrl, { params });
  }

  // busca alunos por termo
  search(searchTerm: string, page = 0, size = 10): Observable<PageResponseDTO<StudentSummaryDTO>> {
    return this.list({ searchTerm, page, size });
  }

  // atualiza dados do aluno
  update(id: number, payload: StudentUpdateRequestDTO): Observable<StudentProfileResponseDTO> {
    return this.http.put<StudentProfileResponseDTO>(`${this.apiUrl}/${id}`, payload);
  }
  
  // exclui conta do aluno
  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}