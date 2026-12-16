import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import type { PageResponseDTO } from '../../../shared/dtos/page.dto';
import type { StudentSummaryDTO } from '../../../shared/dtos/student.dto';
import type { PostRequestDTO } from '../../posts/dtos/post.dto';
import type {
  StudyGroupMembershipResponseDTO,
  StudyGroupMessageRequestDTO,
  StudyGroupMessageResponseDTO,
  StudyGroupPostResponseDTO,
  StudyGroupRequestDTO,
  StudyGroupResponseDTO,
} from '../dtos/study-group.dto';

export interface ListStudyGroupsParams {
  subject?: string;
  memberId?: number;
  page?: number;
  size?: number;
}

@Injectable({ providedIn: 'root' })
export class StudyGroupService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = `${environment.apiUrl}/study-groups`;

  // lista grupos com filtros
  list(options: ListStudyGroupsParams = {}): Observable<PageResponseDTO<StudyGroupResponseDTO>> {
    let params = new HttpParams();

    if (options.subject && options.subject.trim()) {
      params = params.set('subject', options.subject.trim());
    }
    if (options.memberId !== undefined) {
      params = params.set('memberId', options.memberId);
    }
    if (options.page !== undefined) {
      params = params.set('page', options.page);
    }
    if (options.size !== undefined) {
      params = params.set('size', options.size);
    }

    return this.http.get<PageResponseDTO<StudyGroupResponseDTO>>(this.apiUrl, { params });
  }

  // busca grupo por ID
  findById(id: number): Observable<StudyGroupResponseDTO> {
    return this.http.get<StudyGroupResponseDTO>(`${this.apiUrl}/${id}`);
  }

  // cria grupo de estudo
  create(payload: StudyGroupRequestDTO): Observable<StudyGroupResponseDTO> {
    return this.http.post<StudyGroupResponseDTO>(this.apiUrl, payload);
  }

  // atualiza grupo de estudo
  update(id: number, payload: StudyGroupRequestDTO): Observable<StudyGroupResponseDTO> {
    return this.http.put<StudyGroupResponseDTO>(`${this.apiUrl}/${id}`, payload);
  }

  // exclui grupo de estudo
  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  // lista membros do grupo
  listMembers(groupId: number): Observable<StudentSummaryDTO[]> {
    return this.http.get<StudentSummaryDTO[]>(`${this.apiUrl}/${groupId}/members`);
  }

  // consulta participação no grupo
  getMembership(groupId: number): Observable<StudyGroupMembershipResponseDTO> {
    return this.http.get<StudyGroupMembershipResponseDTO>(`${this.apiUrl}/${groupId}/membership`);
  }

  // entra no grupo
  join(groupId: number): Observable<StudyGroupResponseDTO> {
    return this.http.post<StudyGroupResponseDTO>(`${this.apiUrl}/${groupId}/members`, {});
  }

  // sai do grupo
  leave(groupId: number): Observable<StudyGroupResponseDTO> {
    return this.http.delete<StudyGroupResponseDTO>(`${this.apiUrl}/${groupId}/members`);
  }

  // lista mensagens do chat
  listMessages(groupId: number): Observable<StudyGroupMessageResponseDTO[]> {
    return this.http.get<StudyGroupMessageResponseDTO[]>(`${this.apiUrl}/${groupId}/messages`);
  }

  // envia mensagem no chat
  sendMessage(
    groupId: number,
    payload: StudyGroupMessageRequestDTO
  ): Observable<StudyGroupMessageResponseDTO> {
    return this.http.post<StudyGroupMessageResponseDTO>(
      `${this.apiUrl}/${groupId}/messages`,
      payload
    );
  }

  // exclui mensagem do chat
  deleteMessage(groupId: number, messageId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${groupId}/messages/${messageId}`);
  }

  // lista postagens do grupo
  listPosts(
    groupId: number,
    page = 0,
    size = 10
  ): Observable<PageResponseDTO<StudyGroupPostResponseDTO>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<PageResponseDTO<StudyGroupPostResponseDTO>>(
      `${this.apiUrl}/${groupId}/posts`,
      { params }
    );
  }

  // cria postagem no grupo
  createPost(groupId: number, payload: PostRequestDTO): Observable<StudyGroupPostResponseDTO> {
    return this.http.post<StudyGroupPostResponseDTO>(`${this.apiUrl}/${groupId}/posts`, payload);
  }
}
