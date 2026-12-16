import { Location } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, output, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ActivatedRoute, Router } from '@angular/router';
import { catchError, finalize, of, switchMap, tap } from 'rxjs';
import { extractApiErrorMessage } from '../../../../shared/utils/http-error.util';
import type { StudentProfileResponseDTO } from '../../dtos/student-profile.dto';
import { FollowService } from '../../services/follow.service';
import { StudentService } from '../../services/student.service';
import { UserInteraction } from '../user-interaction/user-interaction';

@Component({
  selector: 'app-user-profile',
  imports: [UserInteraction],
  templateUrl: './user-profile.html',
})
export class UserProfile {
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  private readonly location = inject(Location);
  private readonly studentService = inject(StudentService);
  private readonly followService = inject(FollowService);

  protected readonly profile = signal<StudentProfileResponseDTO | undefined>(undefined);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly feedbackMessage = signal<string | null>(null);
  protected readonly pending = signal(false);

  editProfile = output<void>();
  dismissError = output<void>();

  constructor() {
    // carrega perfil pela rota
    this.route.paramMap
      .pipe(
        tap(() => {
          this.loading.set(true);
          this.error.set(null);
          this.feedbackMessage.set(null);
        }),
        switchMap((params) => {
          const id = params.get('id');
          const request$ = id
            ? this.studentService.getById(Number(id))
            : this.studentService.getMe();

          return request$.pipe(
            catchError((err: HttpErrorResponse) => {
              this.error.set(this.messageFor(err.status));
              return of(undefined);
            }),
          );
        }),
        takeUntilDestroyed(),
      )
      .subscribe((p) => {
        this.profile.set(p);
        this.loading.set(false);
      });
  }

  // mapeia erro HTTP de perfil
  private messageFor(status: number): string {
    if (status === 401) return 'Faça login para ver este perfil.';
    if (status === 404) return 'Aluno não encontrado.';
    return 'Não foi possível carregar o perfil.';
  }

  // navega para edição de perfil
  protected onEditClick(): void {
    this.editProfile.emit();
    void this.router.navigate(['/edit-profile']);
  }

  protected onDismissError(): void {
    this.error.set(null);
    this.dismissError.emit();
  }

  protected onDismissFeedback(): void {
    this.feedbackMessage.set(null);
  }

  // volta para página anterior
  protected goBack(): void {
    if (window.history.length > 1) {
      this.location.back();
    } else {
      void this.router.navigate(['/']);
    }
  }

  // alterna seguir ou deixar seguir
  protected onFollowToggle(wantsToFollow: boolean): void {
    const current = this.profile();
    if (!current || this.pending()) return;

    this.pending.set(true);
    this.error.set(null);
    this.feedbackMessage.set(null);
    const request$ = wantsToFollow
      ? this.followService.follow(current.id)
      : this.followService.unfollow(current.id);

    request$
      .pipe(finalize(() => this.pending.set(false)))
      .subscribe({
        next: () => {
          this.profile.set({
            ...current,
            isFollowing: wantsToFollow,
            followersCount: Math.max(0, current.followersCount + (wantsToFollow ? 1 : -1)),
          });
          this.feedbackMessage.set(
            wantsToFollow
              ? `Você começou a seguir ${current.name}.`
              : `Você deixou de seguir ${current.name}.`
          );
        },
        error: (err) => {
          this.error.set(
            extractApiErrorMessage(
              err,
              wantsToFollow
                ? 'Não foi possível seguir este aluno.'
                : 'Não foi possível deixar de seguir este aluno.'
            )
          );
        },
      });
  }
}