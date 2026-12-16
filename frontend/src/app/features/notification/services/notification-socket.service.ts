import { Injectable, OnDestroy } from '@angular/core';
import { Subject } from 'rxjs';
import { environment } from '../../../../environments/environment';
import type { NotificationResponseDTO } from '../dtos/notification.dto';

@Injectable({ providedIn: 'root' })
export class NotificationSocketService implements OnDestroy {
  private socket: WebSocket | null = null;
  private readonly notificationsSubject = new Subject<NotificationResponseDTO>();

  readonly notifications$ = this.notificationsSubject.asObservable();

  // abre conexão WebSocket de notificações
  connect(): void {
    // evita reconexão se já ativo
    if (
      this.socket &&
      (this.socket.readyState === WebSocket.OPEN || this.socket.readyState === WebSocket.CONNECTING)
    ) {
      return;
    }

    const ws = new WebSocket(`${this.resolveWsBaseUrl()}/notifications`);

    // recebe notificação em tempo real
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

    // limpa referência ao fechar conexão
    ws.onclose = () => {
      if (this.socket === ws) {
        this.socket = null;
      }
    };

    // encerra conexão em caso de erro
    ws.onerror = () => {
      ws.close();
    };

    this.socket = ws;
  }

  // fecha conexão WebSocket
  disconnect(): void {
    if (this.socket) {
      const ws = this.socket;
      this.socket = null;
      ws.close();
    }
  }

  ngOnDestroy(): void {
    this.disconnect();
    this.notificationsSubject.complete();
  }

  // resolve URL base do WebSocket
  private resolveWsBaseUrl(): string {
    if (environment.wsUrl.startsWith('ws://') || environment.wsUrl.startsWith('wss://')) {
      return environment.wsUrl;
    }
    const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
    return `${protocol}//${window.location.host}${environment.wsUrl}`;
  }
}
