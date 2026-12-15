import { Component, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../auth/services/auth.service';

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
  likedByMe?: boolean;
}

@Component({
  selector: 'app-home-page',
  imports: [RouterLink],
  templateUrl: './home-page.html',
})
export class HomePage {
  private readonly router = inject(Router);
  private readonly authService = inject(AuthService);

  protected readonly currentStudent = this.authService.currentStudent;
  protected readonly activeSection = signal<HomeNavSection>('posts');
  protected readonly newPostContent = signal('');

  protected readonly mockPosts = signal<MockPost[]>([
    {
      id: 1,
      authorId: 1,
      authorName: 'Ana Souza',
      authorHandle: '@ana.si',
      courseLabel: 'Sistemas de Informação • 4º sem.',
      timeAgo: 'há 15 min',
      content:
        'Alguém montando grupo de estudo para modelagem de dados e APIs REST nessa semana?',
      likes: 18,
      likedByMe: false,
    },
    {
      id: 2,
      authorId: 2,
      authorName: 'Bruno Lima',
      authorHandle: '@bruno.si',
      courseLabel: 'Sistemas de Informação • 5º sem.',
      timeAgo: 'há 1 h',
      content:
        'Finalizando os componentes da interface no Angular e organizando as rotas do projeto.',
      likes: 24,
      likedByMe: false,
    },
  ]);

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

  protected toggleLike(postId: number): void {
    this.mockPosts.update((list) =>
      list.map((post) => {
        if (post.id !== postId) {
          return post;
        }

        const nextLiked = !post.likedByMe;
        return {
          ...post,
          likedByMe: nextLiked,
          likes: Math.max(0, post.likes + (nextLiked ? 1 : -1)),
        };
      }),
    );
  }

  protected onNewPostInput(event: Event): void {
    const value = (event.target as HTMLTextAreaElement).value;
    this.newPostContent.set(value);
  }

  protected createPost(): void {
    const text = this.newPostContent().trim();
    if (!text) {
      return;
    }

    const author = this.currentStudent();
    const authorName = author?.name ?? 'Aluno convidado';

    const newPost: MockPost = {
      id: Date.now(),
      authorId: author?.id ?? 1,
      authorName,
      authorHandle: '@aluno.rede',
      courseLabel: author?.course ?? 'Rede do Aluno',
      timeAgo: 'agora',
      content: text,
      likes: 0,
      likedByMe: false,
    };

    this.mockPosts.update((list) => [newPost, ...list]);
    this.newPostContent.set('');
  }
}
