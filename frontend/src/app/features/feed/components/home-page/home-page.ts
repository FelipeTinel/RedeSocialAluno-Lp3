import { Component, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../../auth/services/auth.service';

export type HomeNavSection =
  | 'posts'
  | 'search-user'
  | 'direct'
  | 'notifications';

interface MockPost {
  id: number;
  authorName: string;
  authorHandle: string;
  courseLabel: string;
  timeAgo: string;
  content: string;
  likes: number;
}

@Component({
  selector: 'app-home-page',
  templateUrl: './home-page.html',
})
export class HomePage {
  private readonly router = inject(Router);
  private readonly authService = inject(AuthService);

  protected readonly isAuthenticated = this.authService.isAuthenticated;
  protected readonly currentStudent = this.authService.currentStudent;
  protected readonly activeSection = signal<HomeNavSection>('posts');

  protected readonly mockPosts: MockPost[] = [
    {
      id: 1,
      authorName: 'Marina Souza',
      authorHandle: '@marina.si',
      courseLabel: 'Sistemas de Informação • 5º sem.',
      timeAgo: 'há 15 min',
      content:
        'Alguém montando grupo de estudo para modelagem de dados e APIs REST nessa semana?',
      likes: 18,
    },
    {
      id: 2,
      authorName: 'Lucas Almeida',
      authorHandle: '@lucas.eng',
      courseLabel: 'Engenharia de Computação • 3º sem.',
      timeAgo: 'há 1 h',
      content:
        'Finalizando os componentes da interface no Angular e organizando as rotas do projeto.',
      likes: 24,
    },
  ];

  protected selectSection(section: HomeNavSection): void {
    this.activeSection.set(section);
  }

  protected logout(): void {
    this.authService.logout().subscribe({
      next: () => {
        void this.router.navigate(['/login']);
      },
      error: () => {
        void this.router.navigate(['/login']);
      },
    });
  }

  protected goToLogin(): void {
    void this.router.navigate(['/login']);
  }

  protected goToRegister(): void {
    void this.router.navigate(['/register']);
  }

/*  protected goToProfile(): void {
    if (!this.isAuthenticated()) {
      void this.router.navigate(['/login']);
      return;
    }
    void this.router.navigate(['/user-profile']);
  }*/

  protected goToProfile(): void {
    void this.router.navigate(['/user-profile']);
  }
}