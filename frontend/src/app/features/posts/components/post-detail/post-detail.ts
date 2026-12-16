import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { extractApiErrorMessage } from '../../../../shared/utils/http-error.util';
import type { PostResponseDTO } from '../../dtos/post.dto';
import { PostService } from '../../services/post.service';
import { PostCard } from '../post-card/post-card';

@Component({
  selector: 'app-post-detail',
  standalone: true,
  imports: [RouterLink, PostCard],
  templateUrl: './post-detail.html',
})
export class PostDetail implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly postService = inject(PostService);

  protected readonly post = signal<PostResponseDTO | null>(null);
  protected readonly openComments = signal(false);
  protected readonly isLoading = signal(true);
  protected readonly errorMessage = signal<string | null>(null);

  ngOnInit(): void {
    this.openComments.set(this.route.snapshot.queryParamMap.get('openComments') === 'true');
    const id = Number(this.route.snapshot.paramMap.get('id'));
    // valida id da postagem
    if (!Number.isInteger(id) || id <= 0) {
      this.errorMessage.set('Postagem inválida.');
      this.isLoading.set(false);
      return;
    }

    // carrega detalhes da postagem
    this.postService
      .findById(id)
      .pipe(finalize(() => this.isLoading.set(false)))
      .subscribe({
        next: (data) => this.post.set(data),
        error: (err) =>
          this.errorMessage.set(
            extractApiErrorMessage(err, 'Postagem não encontrada.')
          ),
      });
  }

  protected onPostUpdated(updated: PostResponseDTO): void {
    this.post.set(updated);
  }

  // redireciona para o feed
  protected onPostDeleted(): void {
    void this.router.navigate(['/']);
  }
}
