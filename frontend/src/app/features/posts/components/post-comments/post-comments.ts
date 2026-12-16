import { Component, OnInit, inject, input, output, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { AuthService } from '../../../auth/services/auth.service';
import { ConfirmDialog } from '../../../../shared/components/confirm-dialog/confirm-dialog';
import { DateBrPipe } from '../../../../shared/pipes/date-br.pipe';
import { nonBlankValidator } from '../../../../shared/utils/form-validators.util';
import { extractApiErrorMessage } from '../../../../shared/utils/http-error.util';
import { getInitials } from '../../../../shared/utils/initials.util';
import type { CommentResponseDTO } from '../../dtos/post.dto';
import { PostService } from '../../services/post.service';

@Component({
  selector: 'app-post-comments',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, ConfirmDialog, DateBrPipe],
  templateUrl: './post-comments.html',
})
export class PostComments implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly postService = inject(PostService);
  private readonly authService = inject(AuthService);

  readonly postId = input.required<number>();
  readonly commentsCountChange = output<number>();

  readonly isAuthenticated = this.authService.isAuthenticated;
  readonly currentStudent = this.authService.currentStudent;

  readonly comments = signal<CommentResponseDTO[]>([]);
  readonly isLoading = signal(false);
  readonly isSubmitting = signal(false);
  readonly isDeleting = signal(false);
  readonly commentToDelete = signal<CommentResponseDTO | null>(null);
  readonly errorMessage = signal<string | null>(null);

  // validações do novo comentário
  readonly form = this.fb.nonNullable.group({
    content: ['', [Validators.required, nonBlankValidator, Validators.maxLength(500)]],
  });

  readonly getInitials = getInitials;

  ngOnInit(): void {
    this.loadComments();
  }

  // verifica se é o autor
  isAuthor(comment: CommentResponseDTO): boolean {
    const student = this.currentStudent();
    return student !== null && student.id === comment.author.id;
  }

  // carrega comentários da postagem
  loadComments(): void {
    this.errorMessage.set(null);
    this.isLoading.set(true);

    this.postService
      .listComments(this.postId())
      .pipe(finalize(() => this.isLoading.set(false)))
      .subscribe({
        next: (list) => {
          this.comments.set(list);
          this.commentsCountChange.emit(list.length);
        },
        error: (err) => {
          this.errorMessage.set(
            extractApiErrorMessage(err, 'Não foi possível carregar os comentários.')
          );
        },
      });
  }

  // envia novo comentário
  submit(): void {
    // impede envio sem login
    if (!this.isAuthenticated()) {
      this.errorMessage.set('Faça login para comentar nesta postagem.');
      return;
    }

    if (this.form.invalid || this.isSubmitting()) {
      this.form.markAllAsTouched();
      return;
    }

    this.errorMessage.set(null);
    this.isSubmitting.set(true);

    const content = this.form.getRawValue().content.trim();
    this.postService
      .createComment(this.postId(), { content })
      .pipe(finalize(() => this.isSubmitting.set(false)))
      .subscribe({
        next: (created) => {
          const nextList = [...this.comments(), created];
          this.comments.set(nextList);
          this.form.reset({ content: '' });
          this.commentsCountChange.emit(nextList.length);
        },
        error: (err) => {
          this.errorMessage.set(
            extractApiErrorMessage(err, 'Não foi possível enviar o comentário.')
          );
        },
      });
  }

  // abre confirmação apenas para autor
  requestDelete(comment: CommentResponseDTO): void {
    if (!this.isAuthor(comment)) {
      return;
    }
    this.errorMessage.set(null);
    this.commentToDelete.set(comment);
  }

  // exclui comentário no backend
  confirmDelete(): void {
    const target = this.commentToDelete();
    if (!target || this.isDeleting()) {
      return;
    }

    this.isDeleting.set(true);
    this.postService
      .deleteComment(this.postId(), target.id)
      .pipe(finalize(() => this.isDeleting.set(false)))
      .subscribe({
        next: () => {
          const nextList = this.comments().filter((item) => item.id !== target.id);
          this.comments.set(nextList);
          this.commentToDelete.set(null);
          this.commentsCountChange.emit(nextList.length);
        },
        error: (err) => {
          this.commentToDelete.set(null);
          this.errorMessage.set(
            extractApiErrorMessage(err, 'Não foi possível excluir o comentário.')
          );
        },
      });
  }
}
