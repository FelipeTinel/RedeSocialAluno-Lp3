import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { AuthService } from '../../../auth/services/auth.service';
import { nonBlankValidator } from '../../../../shared/utils/form-validators.util';
import { extractApiErrorMessage } from '../../../../shared/utils/http-error.util';
import type { PostResponseDTO } from '../../../posts/dtos/post.dto';
import { PostService } from '../../../posts/services/post.service';
import { PostCard } from '../../../posts/components/post-card/post-card';

const OPTIONAL_HTTP_URL_PATTERN = /^(\s*|\s*https?:\/\/\S+\s*)$/i;

@Component({
  selector: 'app-home-page',
  imports: [ReactiveFormsModule, RouterLink, PostCard],
  templateUrl: './home-page.html',
})
export class HomePage implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly postService = inject(PostService);

  protected readonly isAuthenticated = this.authService.isAuthenticated;
  protected readonly posts = signal<PostResponseDTO[]>([]);
  protected readonly isLoading = signal(true);
  protected readonly isCreating = signal(false);
  protected readonly errorMessage = signal<string | null>(null);
  protected readonly successMessage = signal<string | null>(null);

  // validações da nova postagem
  protected readonly createForm = this.fb.nonNullable.group({
    content: ['', [Validators.required, nonBlankValidator, Validators.maxLength(500)]],
    imageUrl: ['', [Validators.maxLength(500), Validators.pattern(OPTIONAL_HTTP_URL_PATTERN)]],
  });

  ngOnInit(): void {
    this.loadPosts();
  }

  // carrega postagens do feed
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

  // publica nova postagem
  protected createPost(): void {
    // bloqueia envio com formulário inválido
    if (this.createForm.invalid || this.isCreating()) {
      this.createForm.markAllAsTouched();
      return;
    }

    const raw = this.createForm.getRawValue();
    const content = raw.content.trim();
    const trimmedImageUrl = raw.imageUrl.trim();

    this.errorMessage.set(null);
    this.successMessage.set(null);
    this.isCreating.set(true);
    this.postService
      .create({
        content,
        imageUrl: trimmedImageUrl.length > 0 ? trimmedImageUrl : null,
      })
      .pipe(finalize(() => this.isCreating.set(false)))
      .subscribe({
        next: (post) => {
          this.posts.update((posts) => [post, ...posts]);
          this.createForm.reset({ content: '', imageUrl: '' });
          this.successMessage.set('Postagem publicada com sucesso.');
        },
        error: (error) => {
          this.errorMessage.set(
            extractApiErrorMessage(error, 'Não foi possível publicar a postagem.')
          );
        },
      });
  }

  // atualiza postagem na lista
  protected onPostUpdated(updated: PostResponseDTO): void {
    this.posts.update((posts) =>
      posts.map((post) => (post.id === updated.id ? updated : post))
    );
  }

  // remove postagem da lista
  protected onPostDeleted(postId: number): void {
    this.posts.update((posts) => posts.filter((post) => post.id !== postId));
  }
}
