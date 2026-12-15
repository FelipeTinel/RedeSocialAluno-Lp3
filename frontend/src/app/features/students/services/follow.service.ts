import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class FollowService {
  private readonly http = inject(HttpClient);

  follow(studentId: number) {
    return this.http.post<void>(`/api/students/${studentId}/follow`, {});
  }

  unfollow(studentId: number) {
    return this.http.delete<void>(`/api/students/${studentId}/follow`);
  }
}