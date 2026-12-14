import { Injectable, OnDestroy, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, Subject } from 'rxjs';
import { environment } from '../../../../environments/environment';
import type { MarkNotificationAsReadDTO, NotificationResponseDTO } from '../dtos/notification.dto';

@Injectable({ providedIn: 'root' })
export class NotificationService implements OnDestroy {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = `${environment.apiUrl}/notifications`;

  private socket: WebSocket | null = null;
  private readonly notificationsSubject = new Subject<NotificationResponseDTO>();

  readonly notifications$ = this.notificationsSubject.asObservable();

  connect(): void {
    if (
      this.socket &&
      (this.socket.readyState === WebSocket.OPEN || this.socket.readyState === WebSocket.CONNECTING)
    ) {
      return;
    }

    const ws = new WebSocket(`${this.resolveWsBaseUrl()}/notifications`);

    ws.onmessage = (event: MessageEvent<string>) => {
      try {
        const notification = JSON.parse(event.data) as NotificationResponseDTO;
        this.notificationsSubject.next(notification);
      } catch {
        if (environment.enableDebugLogs) {
          console.warn('Payload WebSocket de notificação inválido:', event.data);
        }
      }
    };

    ws.onclose = () => {
      if (this.socket === ws) {
        this.socket = null;
      }
    };

    ws.onerror = () => {
      ws.close();
    };

    this.socket = ws;
  }

  disconnect(): void {
    if (this.socket) {
      const ws = this.socket;
      this.socket = null;
      ws.close();
    }
  }

  markAsRead(notificationId: number): Observable<void> {
    const payload: MarkNotificationAsReadDTO = {
      notificationId,
      readAt: new Date().toISOString(),
    };
    return this.http.patch<void>(`${this.apiUrl}/${notificationId}/read`, payload);
  }

  ngOnDestroy(): void {
    this.disconnect();
  }

  private resolveWsBaseUrl(): string {
    if (environment.wsUrl.startsWith('ws://') || environment.wsUrl.startsWith('wss://')) {
      return environment.wsUrl;
    }
    const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
    return `${protocol}//${window.location.host}${environment.wsUrl}`;
  }
}
