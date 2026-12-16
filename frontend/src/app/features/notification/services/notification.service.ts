import { Injectable, inject, signal } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../../environments/environment';
import type { PageResponseDTO } from '../../../shared/dtos/page.dto';
import type { NotificationResponseDTO } from '../dtos/notification.dto';
import { NotificationSocketService } from './notification-socket.service';

@Injectable({ providedIn: 'root' })
export class NotificationService {
  private readonly http = inject(HttpClient);
  private readonly socket = inject(NotificationSocketService);
  private readonly apiUrl = `${environment.apiUrl}/notifications`;

  private readonly unreadCountSignal = signal(0);

  readonly unreadCount = this.unreadCountSignal.asReadonly();
  readonly notifications$ = this.socket.notifications$;

  constructor() {
    // incrementa contador de não lidas
    this.socket.notifications$
      .pipe(takeUntilDestroyed())
      .subscribe((notification) => {
        if (!notification.read) {
          this.unreadCountSignal.update((count) => count + 1);
        }
      });
  }

  // conecta ao WebSocket de notificações
  connect(): void {
    this.socket.connect();
  }

  // desconecta WebSocket e zera contador
  disconnect(): void {
    this.socket.disconnect();
    this.unreadCountSignal.set(0);
  }

  // lista notificações paginadas
  list(page = 0, size = 20): Observable<PageResponseDTO<NotificationResponseDTO>> {
    const params = new HttpParams()
      .set('page', page)
      .set('size', size);

    return this.http.get<PageResponseDTO<NotificationResponseDTO>>(this.apiUrl, { params });
  }

  // busca total de não lidas
  getUnreadCount(): Observable<number> {
    return this.http.get<number>(`${this.apiUrl}/unread-count`).pipe(
      tap((count) => this.unreadCountSignal.set(count))
    );
  }

  // marca notificação como lida
  markAsRead(notificationId: number, wasUnread = true): Observable<void> {
    return this.http.patch<void>(`${this.apiUrl}/${notificationId}/read`, {}).pipe(
      tap(() => {
        if (wasUnread) {
          this.unreadCountSignal.update((count) => Math.max(0, count - 1));
        }
      })
    );
  }

  // marca todas como lidas
  markAllAsRead(): Observable<void> {
    return this.http.patch<void>(`${this.apiUrl}/read-all`, {}).pipe(
      tap(() => this.unreadCountSignal.set(0))
    );
  }
}
