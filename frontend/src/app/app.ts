import { Component, computed, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { NavigationEnd, Router, RouterOutlet } from '@angular/router';
import { filter, map, startWith } from 'rxjs';
import type { StudentProfileResponseDTO } from './features/students/dtos/student-profile.dto';
import { UserProfile } from './features/students/components/user-profile/user-profile';
import { NotificationList } from './features/notification/components/notification-list/notification-list';
import { GlobalErrorService } from './shared/services/global-error.service';

@Component({
  imports: [RouterOutlet, UserProfile, NotificationList],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  private readonly router = inject(Router);
  private readonly globalErrorService = inject(GlobalErrorService);

  protected readonly globalErrorMessage = this.globalErrorService.message;

  protected dismissGlobalError(): void {
    this.globalErrorService.clear();
  }

  private readonly currentUrl = toSignal(
    this.router.events.pipe(
      filter((event): event is NavigationEnd => event instanceof NavigationEnd),
      map((event) => event.urlAfterRedirects),
      startWith(this.router.url)
    ),
    { initialValue: this.router.url }
  );

  protected readonly isAuthRoute = computed(() => {
    const url = this.currentUrl();
    return (
      url.startsWith('/login') ||
      url.startsWith('/register') ||
      url.startsWith('/study-groups')
    );
  });

  protected readonly studentProfile: StudentProfileResponseDTO = {
    id: 1,
    name: 'Alex Santos',
    email: 'alex@example.com',
    course: 'Computer Science',
    semester: 4,
    avatarUrl: null,
    bannerColor: '#4f46e5',
    bio: 'Interested in web development and collaborative projects.',
    followersCount: 128,
    followingCount: 84,
    isFollowing: false,
  };
}
