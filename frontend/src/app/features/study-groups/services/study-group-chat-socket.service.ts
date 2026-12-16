import { Injectable } from '@angular/core';
import { Subject } from 'rxjs';
import { environment } from '../../../../environments/environment';
import type { StudyGroupChatEventDTO } from '../dtos/study-group.dto';

@Injectable({ providedIn: 'root' })
export class StudyGroupChatSocketService {
  private socket: WebSocket | null = null;
  private readonly eventsSubject = new Subject<StudyGroupChatEventDTO>();

  readonly events$ = this.eventsSubject.asObservable();

  // abre conexão WebSocket do chat
  connect(): void {
    // evita reconexão se já ativo
    if (
      this.socket &&
      (this.socket.readyState === WebSocket.OPEN || this.socket.readyState === WebSocket.CONNECTING)
    ) {
      return;
    }

    const ws = new WebSocket(`${this.resolveWsBaseUrl()}/chat`);

    // recebe evento do chat
    ws.onmessage = (event: MessageEvent<string>) => {
      try {
        const parsed = JSON.parse(event.data) as Partial<StudyGroupChatEventDTO>;
        if (parsed.type === 'MESSAGE_CREATED' || parsed.type === 'MESSAGE_DELETED') {
          this.eventsSubject.next(parsed as StudyGroupChatEventDTO);
        }
      } catch {
        if (environment.enableDebugLogs) {
          console.warn('Payload WebSocket inválido:', event.data);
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

  // resolve URL base do WebSocket
  private resolveWsBaseUrl(): string {
    if (environment.wsUrl.startsWith('ws://') || environment.wsUrl.startsWith('wss://')) {
      return environment.wsUrl;
    }
    const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
    return `${protocol}//${window.location.host}${environment.wsUrl}`;
  }
}
