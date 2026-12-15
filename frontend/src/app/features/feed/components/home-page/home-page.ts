import { Component, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';

export type HomeNavSection =
  | 'posts'
  | 'search-user'
  | 'direct'
  | 'notifications';

interface MockPost {
  id: number;
  authorId: number;
  authorName: string;
  authorHandle: string;
  courseLabel: string;
  timeAgo: string;
  content: string;
  likes: number;
}

@Component({
  selector: 'app-home-page',
  imports: [RouterLink],
  templateUrl: './home-page.html',
})
export class HomePage {
  private readonly router = inject(Router);

  protected readonly activeSection = signal<HomeNavSection>('posts');

  protected readonly mockPosts: MockPost[] = [
    {
      id: 1,
      authorId: 1,
      authorName: 'Ana Souza',
      authorHandle: '@ana.si',
      courseLabel: 'Sistemas de Informação • 4º sem.',
      timeAgo: 'há 15 min',
      content: 'Alguém montando grupo de estudo para modelagem de dados e APIs REST nessa semana?',
      likes: 18,
    },
    {
      id: 2,
      authorId: 2,
      authorName: 'Bruno Lima',
      authorHandle: '@bruno.si',
      courseLabel: 'Sistemas de Informação • 5º sem.',
      timeAgo: 'há 1 h',
      content: 'Finalizando os componentes da interface no Angular e organizando as rotas do projeto.',
      likes: 24,
    },
  ];

  protected selectSection(section: HomeNavSection): void {
    this.activeSection.set(section);
  }

  protected goToLogin(): void {
    void this.router.navigate(['/login']);
  }

  protected goToRegister(): void {
    void this.router.navigate(['/register']);
  }

  protected goToProfile(): void {
    void this.router.navigate(['/user-profile']);
  }
}