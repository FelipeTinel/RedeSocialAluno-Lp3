import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { AuthService } from '../../../auth/services/auth.service';
import { extractApiErrorMessage } from '../../../../shared/utils/http-error.util';
import type { PostResponseDTO } from '../../../posts/dtos/post.dto';
import { PostService } from '../../../posts/services/post.service';
import { PostCard } from '../../../posts/components/post-card/post-card';

@Component({
  selector: 'app-home-page',
  imports: [RouterLink, PostCard],
  templateUrl: './home-page.html',
})
export class HomePage implements OnInit {
  private readonly authService = inject(AuthService);
  private readonly postService = inject(PostService);

  protected readonly isAuthenticated = this.authService.isAuthenticated;
  protected readonly posts = signal<PostResponseDTO[]>([]);
  protected readonly isLoading = signal(true);
  protected readonly isCreating = signal(false);
  protected readonly errorMessage = signal<string | null>(null);
  protected readonly newPostContent = signal('');

  ngOnInit(): void {
    this.loadPosts();
  }

  protected loadPosts(): void {
    this.errorMessage.set(null);
    this.isLoading.set(true);

    this.postService
      .list({ page: 0, size: 20 })
      .pipe(finalize(() => this.isLoading.set(false)))
      .subscribe({
        next: (page) => this.posts.set(page.content),
        error: (error) => {
          this.errorMessage.set(
            extractApiErrorMessage(error, 'Não foi possível carregar as postagens.')
          );
        },
      });
  }

  protected onNewPostInput(event: Event): void {
    this.newPostContent.set((event.target as HTMLTextAreaElement).value);
  }

  protected createPost(): void {
    const content = this.newPostContent().trim();
    if (!content || this.isCreating()) {
      return;
    }

    this.errorMessage.set(null);
    this.isCreating.set(true);
    this.postService
      .create({ content })
      .pipe(finalize(() => this.isCreating.set(false)))
      .subscribe({
        next: (post) => {
          this.posts.update((posts) => [post, ...posts]);
          this.newPostContent.set('');
        },
        error: (error) => {
          this.errorMessage.set(
            extractApiErrorMessage(error, 'Não foi possível publicar a postagem.')
          );
        },
      });
  }

  protected onPostUpdated(updated: PostResponseDTO): void {
    this.posts.update((posts) =>
      posts.map((post) => (post.id === updated.id ? updated : post))
    );
  }

  protected onPostDeleted(postId: number): void {
    this.posts.update((posts) => posts.filter((post) => post.id !== postId));
  }
}
