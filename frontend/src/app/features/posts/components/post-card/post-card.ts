import { Component, computed, inject, input, linkedSignal, output, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { AuthService } from '../../../auth/services/auth.service';
import { ConfirmDialog } from '../../../../shared/components/confirm-dialog/confirm-dialog';
import { DateBrPipe } from '../../../../shared/pipes/date-br.pipe';
import { nonBlankValidator } from '../../../../shared/utils/form-validators.util';
import { extractApiErrorMessage } from '../../../../shared/utils/http-error.util';
import { getInitials } from '../../../../shared/utils/initials.util';
import type { PostResponseDTO } from '../../dtos/post.dto';
import { PostService } from '../../services/post.service';
import { PostComments } from '../post-comments/post-comments';

@Component({
  selector: 'app-post-card',
  standalone: true,
  imports: [ReactiveFormsModule, ConfirmDialog, DateBrPipe, PostComments, RouterLink],
  templateUrl: './post-card.html',
})
export class PostCard {
  private readonly fb = inject(FormBuilder);
  private readonly postService = inject(PostService);
  private readonly authService = inject(AuthService);

  readonly post = input.required<PostResponseDTO>();
  readonly initiallyOpenComments = input(false);
  readonly postUpdated = output<PostResponseDTO>();
  readonly postDeleted = output<number>();

  readonly currentPost = linkedSignal(() => this.post());
  readonly imageLoadFailed = linkedSignal({
    source: () => this.currentPost().imageUrl,
    computation: () => false,
  });

  readonly isAuthenticated = this.authService.isAuthenticated;

  // verifica se é o autor
  readonly isAuthor = computed(() => {
    const student = this.authService.currentStudent();
    return student !== null && student.id === this.currentPost().author.id;
  });

  readonly isEdited = computed(() => {
    const post = this.currentPost();
    return Boolean(post.updatedAt && post.createdAt && post.updatedAt !== post.createdAt);
  });

  readonly authorInitials = computed(() => getInitials(this.currentPost().author.name));

  readonly errorMessage = signal<string | null>(null);
  readonly successMessage = signal<string | null>(null);
  readonly isTogglingLike = signal(false);
  readonly isEditing = signal(false);
  readonly isSavingEdit = signal(false);
  readonly showDeleteDialog = signal(false);
  readonly isDeleting = signal(false);
  readonly showComments = linkedSignal(() => this.initiallyOpenComments());
  readonly isReporting = signal(false);
  readonly isSubmittingReport = signal(false);
  readonly hasReported = signal(false);

  // validações da edição da postagem
  readonly editForm = this.fb.nonNullable.group({
    content: ['', [Validators.required, nonBlankValidator, Validators.maxLength(500)]],
    imageUrl: ['', [Validators.maxLength(500)]],
  });

  // validações do formulário de denúncia
  readonly reportForm = this.fb.nonNullable.group({
    reason: [
      '',
      [Validators.required, nonBlankValidator, Validators.minLength(5), Validators.maxLength(300)],
    ],
  });

  dismissFeedback(): void {
    this.errorMessage.set(null);
    this.successMessage.set(null);
  }

  // alterna curtida da postagem
  toggleLike(): void {
    if (this.isTogglingLike()) {
      return;
    }

    // exige login para curtir
    if (!this.isAuthenticated()) {
      this.errorMessage.set('Faça login para curtir ou descurtir postagens.');
      return;
    }

    this.dismissFeedback();
    this.isTogglingLike.set(true);

    const post = this.currentPost();
    const request$ = post.likedByMe
      ? this.postService.unlike(post.id)
      : this.postService.like(post.id);

    request$
      .pipe(finalize(() => this.isTogglingLike.set(false)))
      .subscribe({
        next: (response) => {
          const updated: PostResponseDTO = {
            ...this.currentPost(),
            likesCount: response.likesCount,
            likedByMe: response.likedByMe,
          };
          this.currentPost.set(updated);
          this.postUpdated.emit(updated);
        },
        error: (err) => {
          this.errorMessage.set(
            extractApiErrorMessage(err, 'Não foi possível atualizar a curtida.')
          );
        },
      });
  }

  // abre edição apenas para autor
  startEdit(): void {
    if (!this.isAuthor()) {
      return;
    }

    this.dismissFeedback();
    const post = this.currentPost();
    this.editForm.reset({
      content: post.content,
      imageUrl: post.imageUrl ?? '',
    });
    this.isEditing.set(true);
  }

  cancelEdit(): void {
    if (this.isSavingEdit()) {
      return;
    }
    this.isEditing.set(false);
    this.editForm.reset();
  }

  // salva alterações da postagem
  submitEdit(): void {
    if (this.editForm.invalid || this.isSavingEdit()) {
      this.editForm.markAllAsTouched();
      return;
    }

    this.dismissFeedback();
    this.isSavingEdit.set(true);

    const raw = this.editForm.getRawValue();
    const normalizedImageUrl = raw.imageUrl.trim();

    this.postService
      .update(this.currentPost().id, {
        content: raw.content.trim(),
        imageUrl: normalizedImageUrl.length > 0 ? normalizedImageUrl : null,
      })
      .pipe(finalize(() => this.isSavingEdit.set(false)))
      .subscribe({
        next: (updated) => {
          this.currentPost.set(updated);
          this.isEditing.set(false);
          this.successMessage.set('Postagem atualizada com sucesso.');
          this.postUpdated.emit(updated);
        },
        error: (err) => {
          this.errorMessage.set(
            extractApiErrorMessage(err, 'Não foi possível atualizar a postagem.')
          );
        },
      });
  }

  // abre confirmação apenas para autor
  requestDelete(): void {
    if (!this.isAuthor()) {
      return;
    }
    this.dismissFeedback();
    this.showDeleteDialog.set(true);
  }

  // exclui postagem no backend
  confirmDelete(): void {
    if (this.isDeleting()) {
      return;
    }

    this.isDeleting.set(true);
    const postId = this.currentPost().id;

    this.postService
      .delete(postId)
      .pipe(finalize(() => this.isDeleting.set(false)))
      .subscribe({
        next: () => {
          this.showDeleteDialog.set(false);
          this.postDeleted.emit(postId);
        },
        error: (err) => {
          this.showDeleteDialog.set(false);
          this.errorMessage.set(
            extractApiErrorMessage(err, 'Não foi possível excluir a postagem.')
          );
        },
      });
  }

  toggleComments(): void {
    this.showComments.update((open) => !open);
  }

  // permite denúncia apenas por terceiros
  startReport(): void {
    if (!this.isAuthenticated() || this.isAuthor() || this.hasReported()) {
      return;
    }

    this.dismissFeedback();
    this.reportForm.reset({ reason: '' });
    this.isReporting.set(true);
  }

  cancelReport(): void {
    if (this.isSubmittingReport()) {
      return;
    }

    this.isReporting.set(false);
    this.reportForm.reset({ reason: '' });
  }

  // envia denúncia da postagem
  submitReport(): void {
    if (this.reportForm.invalid || this.isSubmittingReport()) {
      this.reportForm.markAllAsTouched();
      return;
    }

    this.dismissFeedback();
    this.isSubmittingReport.set(true);

    const postId = this.currentPost().id;
    const reason = this.reportForm.getRawValue().reason.trim();

    this.postService
      .report(postId, { reason })
      .pipe(finalize(() => this.isSubmittingReport.set(false)))
      .subscribe({
        next: (response) => {
          this.isReporting.set(false);
          this.hasReported.set(true);
          this.reportForm.reset({ reason: '' });

          // remove postagem ocultada por denúncias
          if (response.hidden) {
            this.postDeleted.emit(postId);
          } else {
            this.successMessage.set('Denúncia registrada com sucesso.');
          }
        },
        error: (err) => {
          this.errorMessage.set(
            extractApiErrorMessage(err, 'Não foi possível registrar a denúncia.')
          );
        },
      });
  }

  onCommentsCountChange(count: number): void {
    if (count === this.currentPost().commentsCount) {
      return;
    }

    const updated: PostResponseDTO = {
      ...this.currentPost(),
      commentsCount: count,
    };
    this.currentPost.set(updated);
    this.postUpdated.emit(updated);
  }
}
