import { Component, DestroyRef, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Router } from '@angular/router';
import { finalize } from 'rxjs';
import { NotificationService } from '../../services/notification.service';
import type { NotificationResponseDTO } from '../../dtos/notification.dto';
import { extractApiErrorMessage } from '../../../../shared/utils/http-error.util';
import { getInitials } from '../../../../shared/utils/initials.util';
@Component({
  imports: [DatePipe],
  standalone: true,
  selector: 'app-notification-list',
  styleUrl: './notification-list.css',
  templateUrl: './notification-list.html',
})
export class NotificationList implements OnInit{
  private readonly notificationService = inject(NotificationService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly router = inject(Router);

  readonly notifications = signal<NotificationResponseDTO[]>([]);
  readonly isLoading = signal(true);
  readonly errorMessage = signal<string | null>(null);
  readonly page = signal(0);
  readonly totalPages = signal(0);

  readonly unreadCount = this.notificationService.unreadCount;
  readonly getInitials = getInitials;

  ngOnInit(): void {
    this.loadNotifications(0);

    // recebe notificações em tempo real
    this.notificationService.notifications$
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((incoming) => {
        this.notifications.update((list) => {
          const exists = list.some((item) => item.id === incoming.id);
          return exists ? list : [incoming, ...list];
        });
      });
  }

  // carrega lista paginada de notificações
  loadNotifications(targetPage = 0): void {
    this.isLoading.set(true);
    this.errorMessage.set(null);

    this.notificationService
      .list(targetPage, 20)
      .pipe(finalize(() => this.isLoading.set(false)))
      .subscribe({
        next: (response) => {
          this.notifications.set(response.content);
          this.page.set(response.number);
          this.totalPages.set(response.totalPages);
        },
        error: (err) => {
          this.errorMessage.set(
            extractApiErrorMessage(err, 'Não foi possível carregar as notificações.')
          );
        },
      });
  }

  // abre notificação e navega
  openNotification(item: NotificationResponseDTO): void {
    this.markAsRead(item);
    if (item.postID) {
      void this.router.navigate(['/posts', item.postID], {
        queryParams: item.type === 'COMMENT' ? { openComments: 'true' } : undefined,
      });
    }
  }

  // marca notificação como lida
  markAsRead(item: NotificationResponseDTO): void {
    if (item.read) {
      return;
    }

    this.notificationService.markAsRead(item.id, true).subscribe({
      next: () => {
        this.notifications.update((list) =>
          list.map((n) => (n.id === item.id ? { ...n, read: true } : n))
        );
      },
    });
  }

  // marca todas como lidas
  markAllAsRead(): void {
    if (this.unreadCount() === 0) {
      return;
    }

    this.notificationService.markAllAsRead().subscribe({
      next: () => {
        this.notifications.update((list) =>
          list.map((n) => ({ ...n, read: true }))
        );
      },
    });
  }

  // texto da ação da notificação
  actionLabel(type: NotificationResponseDTO['type']): string {
    return type === 'LIKE' ? 'curtiu sua postagem' : 'comentou na sua postagem';
  }
}

