import { Component, OnInit, inject, signal } from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { AuthService } from '../../../auth/services/auth.service';
import { extractApiErrorMessage } from '../../../../shared/utils/http-error.util';
import { getInitials } from '../../../../shared/utils/initials.util';
import type { StudyGroupResponseDTO } from '../../dtos/study-group.dto';
import { StudyGroupService } from '../../services/study-group.service';

@Component({
  selector: 'app-study-group-list',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './study-group-list.html',
  styleUrl: './study-group-list.css',
})
export class StudyGroupList implements OnInit {
  private readonly studyGroupService = inject(StudyGroupService);
  private readonly authService = inject(AuthService);

  readonly isAuthenticated = this.authService.isAuthenticated;
  readonly currentStudent = this.authService.currentStudent;

  readonly groups = signal<StudyGroupResponseDTO[]>([]);
  readonly isLoading = signal(false);
  readonly busyGroupId = signal<number | null>(null);
  readonly errorMessage = signal<string | null>(null);
  readonly feedbackMessage = signal<string | null>(null);

  readonly subjectControl = new FormControl('', { nonNullable: true });
  readonly getInitials = getInitials;

  ngOnInit(): void {
    this.loadGroups();
  }

  // carrega grupos com filtro
  loadGroups(): void {
    this.errorMessage.set(null);
    this.isLoading.set(true);

    this.studyGroupService
      .list({ subject: this.subjectControl.value })
      .pipe(finalize(() => this.isLoading.set(false)))
      .subscribe({
        next: (page) => this.groups.set(page.content),
        error: (err) => {
          this.errorMessage.set(
            extractApiErrorMessage(err, 'Não foi possível carregar os grupos de estudo.')
          );
        },
      });
  }

  // limpa filtro de disciplina
  clearFilter(): void {
    this.subjectControl.setValue('');
    this.loadGroups();
  }

  // verifica se é o criador
  isCreator(group: StudyGroupResponseDTO): boolean {
    return this.currentStudent()?.id === group.creator.id;
  }

  // entra ou sai do grupo
  toggleMembership(group: StudyGroupResponseDTO): void {
    // exige autenticação para participar
    if (!this.isAuthenticated()) {
      this.errorMessage.set('Faça login para participar de um grupo de estudo.');
      return;
    }

    if (this.busyGroupId() !== null) {
      return;
    }

    this.errorMessage.set(null);
    this.feedbackMessage.set(null);
    this.busyGroupId.set(group.id);

    const request$ = group.joinedByMe
      ? this.studyGroupService.leave(group.id)
      : this.studyGroupService.join(group.id);

    request$
      .pipe(finalize(() => this.busyGroupId.set(null)))
      .subscribe({
        next: (updated) => {
          this.groups.update((list) =>
            list.map((item) => (item.id === updated.id ? updated : item))
          );
          this.feedbackMessage.set(
            updated.joinedByMe
              ? `Você entrou no grupo "${updated.name}".`
              : `Você saiu do grupo "${updated.name}".`
          );
        },
        error: (err) => {
          this.errorMessage.set(
            extractApiErrorMessage(err, 'Não foi possível atualizar sua participação no grupo.')
          );
        },
      });
  }
}
