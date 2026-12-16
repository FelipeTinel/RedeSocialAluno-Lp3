import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class FollowService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = `${environment.apiUrl}/students`;

  // segue um aluno
  follow(studentId: number): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}/${studentId}/followers`, {});
  }

  // deixa de seguir aluno
  unfollow(studentId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${studentId}/followers`);
  }
}