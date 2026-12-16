import { Component, computed, effect, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import {
  NavigationEnd,
  Router,
  RouterLink,
  RouterLinkActive,
  RouterOutlet,
} from '@angular/router';
import { filter, finalize, map, startWith } from 'rxjs';
import { AuthService } from './features/auth/services/auth.service';
import { GlobalErrorService } from './shared/services/global-error.service';
import { NotificationService } from './features/notification/services/notification.service';

@Component({
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  private readonly router = inject(Router);
  private readonly authService = inject(AuthService);
  private readonly globalErrorService = inject(GlobalErrorService);
  private readonly notificationService = inject(NotificationService);

  protected readonly globalErrorMessage = this.globalErrorService.message;
  protected readonly currentStudent = this.authService.currentStudent;
  protected readonly isAuthenticated = this.authService.isAuthenticated;
  protected readonly unreadNotificationsCount = this.notificationService.unreadCount;
  protected readonly isLoggingOut = signal(false);

  constructor() {
    effect(() => {
      // conecta notificações quando autenticado
      if (this.isAuthenticated()) {
        this.notificationService.connect();
        this.notificationService.getUnreadCount().subscribe({
          error: () => {
          },
        });
      } else {
        // desconecta notificações ao sair
        this.notificationService.disconnect();
      }
    });
  }

  private readonly currentUrl = toSignal(
    this.router.events.pipe(
      filter((event): event is NavigationEnd => event instanceof NavigationEnd),
      map((event) => event.urlAfterRedirects),
      startWith(this.router.url)
    ),
    { initialValue: this.router.url }
  );

  // oculta layout em telas de login
  protected readonly isAuthRoute = computed(() => {
    const url = this.currentUrl();
    return url.startsWith('/login') || url.startsWith('/register');
  });

  protected dismissGlobalError(): void {
    this.globalErrorService.clear();
  }

  // encerra sessão e vai ao login
  protected logout(): void {
    if (this.isLoggingOut()) {
      return;
    }

    this.isLoggingOut.set(true);
    this.authService
      .logout()
      .pipe(finalize(() => this.isLoggingOut.set(false)))
      .subscribe({
        next: () => {
          void this.router.navigate(['/login']);
        },
        error: () => {
          void this.router.navigate(['/login']);
        },
      });
  }
}
