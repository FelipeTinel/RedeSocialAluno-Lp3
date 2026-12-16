import { Component, OnDestroy, OnInit, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Subscription, finalize } from 'rxjs';
import { AuthService } from '../../../auth/services/auth.service';
import { ConfirmDialog } from '../../../../shared/components/confirm-dialog/confirm-dialog';
import type { StudentSummaryDTO } from '../../../../shared/dtos/student.dto';
import { DateBrPipe } from '../../../../shared/pipes/date-br.pipe';
import { nonBlankValidator } from '../../../../shared/utils/form-validators.util';
import { extractApiErrorMessage } from '../../../../shared/utils/http-error.util';
import { getInitials } from '../../../../shared/utils/initials.util';
import type {
  StudyGroupChatEventDTO,
  StudyGroupMessageResponseDTO,
  StudyGroupPostResponseDTO,
  StudyGroupResponseDTO,
} from '../../dtos/study-group.dto';
import { StudyGroupChatSocketService } from '../../services/study-group-chat-socket.service';
import { StudyGroupService } from '../../services/study-group.service';

export type StudyGroupTab = 'chat' | 'posts' | 'members';

@Component({
  selector: 'app-study-group-detail',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, ConfirmDialog, DateBrPipe],
  templateUrl: './study-group-detail.html',
  styleUrl: './study-group-detail.css',
})
export class StudyGroupDetail implements OnInit, OnDestroy {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly fb = inject(FormBuilder);
  private readonly studyGroupService = inject(StudyGroupService);
  private readonly chatSocketService = inject(StudyGroupChatSocketService);
  private readonly authService = inject(AuthService);

  private chatSocketSub: Subscription | null = null;

  readonly isAuthenticated = this.authService.isAuthenticated;
  readonly currentStudent = this.authService.currentStudent;

  readonly group = signal<StudyGroupResponseDTO | null>(null);
  readonly members = signal<StudentSummaryDTO[]>([]);
  readonly messages = signal<StudyGroupMessageResponseDTO[]>([]);
  readonly posts = signal<StudyGroupPostResponseDTO[]>([]);

  readonly activeTab = signal<StudyGroupTab>('chat');
  readonly isLoading = signal(false);
  readonly isLoadingMessages = signal(false);
  readonly isLoadingPosts = signal(false);
  readonly isTogglingMembership = signal(false);
  readonly isSendingMessage = signal(false);
  readonly isCreatingPost = signal(false);
  readonly isDeletingGroup = signal(false);
  readonly isDeletingMessage = signal(false);

  readonly confirmDeleteGroupOpen = signal(false);
  readonly messageToDelete = signal<StudyGroupMessageResponseDTO | null>(null);
  readonly errorMessage = signal<string | null>(null);
  readonly feedbackMessage = signal<string | null>(null);

  // verifica se é o criador
  readonly isCreator = computed(() => {
    const g = this.group();
    const student = this.currentStudent();
    return g !== null && student !== null && g.creator.id === student.id;
  });

  // verifica se é membro
  readonly isMember = computed(() => Boolean(this.group()?.joinedByMe));

  // formulário de mensagem do chat
  readonly messageForm = this.fb.nonNullable.group({
    content: ['', [Validators.required, nonBlankValidator, Validators.maxLength(1000)]],
  });

  // formulário de postagem no grupo
  readonly postForm = this.fb.nonNullable.group({
    content: ['', [Validators.required, nonBlankValidator, Validators.maxLength(500)]],
    imageUrl: ['', [Validators.maxLength(500)]],
  });

  readonly getInitials = getInitials;

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    const groupId = Number(idParam);

    // valida ID da rota
    if (!Number.isInteger(groupId) || groupId <= 0) {
      this.errorMessage.set('Grupo de estudo inválido.');
      return;
    }

    this.loadGroup(groupId);
  }

  ngOnDestroy(): void {
    this.stopChatSocket();
  }

  // alterna aba ativa
  setTab(tab: StudyGroupTab): void {
    this.activeTab.set(tab);
  }

  // carrega detalhes do grupo
  loadGroup(groupId: number): void {
    this.isLoading.set(true);
    this.errorMessage.set(null);

    this.studyGroupService
      .findById(groupId)
      .pipe(finalize(() => this.isLoading.set(false)))
      .subscribe({
        next: (group) => {
          this.group.set(group);
          this.loadMembers(group.id);
          this.loadPosts(group.id);

          if (group.joinedByMe) {
            this.loadMessages(group.id);
            this.startChatSocket(group.id);
          } else {
            this.messages.set([]);
            this.stopChatSocket();
          }
        },
        error: (err) => {
          this.errorMessage.set(
            extractApiErrorMessage(err, 'Não foi possível carregar o grupo de estudo.')
          );
        },
      });
  }

  // carrega lista de membros
  loadMembers(groupId: number): void {
    this.studyGroupService.listMembers(groupId).subscribe({
      next: (list) => this.members.set(list),
      error: () => {},
    });
  }

  // carrega mensagens do chat
  loadMessages(groupId: number, silent = false): void {
    if (!silent) {
      this.isLoadingMessages.set(true);
    }

    this.studyGroupService
      .listMessages(groupId)
      .pipe(
        finalize(() => {
          if (!silent) {
            this.isLoadingMessages.set(false);
          }
        })
      )
      .subscribe({
        next: (list) => this.messages.set(list),
        error: (err) => {
          if (!silent) {
            this.errorMessage.set(
              extractApiErrorMessage(err, 'Não foi possível carregar o chat do grupo.')
            );
          }
        },
      });
  }

  // carrega postagens do grupo
  loadPosts(groupId: number): void {
    this.isLoadingPosts.set(true);

    this.studyGroupService
      .listPosts(groupId)
      .pipe(finalize(() => this.isLoadingPosts.set(false)))
      .subscribe({
        next: (page) => this.posts.set(page.content),
        error: (err) => {
          this.errorMessage.set(
            extractApiErrorMessage(err, 'Não foi possível carregar as postagens do grupo.')
          );
        },
      });
  }

  // entra ou sai do grupo
  toggleMembership(): void {
    const current = this.group();
    if (!current || this.isTogglingMembership()) {
      return;
    }

    // exige autenticação para participar
    if (!this.isAuthenticated()) {
      this.errorMessage.set('Faça login para participar deste grupo.');
      return;
    }

    this.errorMessage.set(null);
    this.feedbackMessage.set(null);
    this.isTogglingMembership.set(true);

    const request$ = current.joinedByMe
      ? this.studyGroupService.leave(current.id)
      : this.studyGroupService.join(current.id);

    request$
      .pipe(finalize(() => this.isTogglingMembership.set(false)))
      .subscribe({
        next: (updated) => {
          this.group.set(updated);
          this.loadMembers(updated.id);

          if (updated.joinedByMe) {
            this.loadMessages(updated.id);
            this.startChatSocket(updated.id);
            this.feedbackMessage.set('Você entrou no grupo!');
          } else {
            this.messages.set([]);
            this.stopChatSocket();
            this.feedbackMessage.set('Você saiu do grupo.');
          }
        },
        error: (err) => {
          this.errorMessage.set(
            extractApiErrorMessage(err, 'Não foi possível atualizar sua participação.')
          );
        },
      });
  }

  // valida e envia mensagem
  sendMessage(): void {
    const current = this.group();
    if (!current || !current.joinedByMe || this.messageForm.invalid || this.isSendingMessage()) {
      this.messageForm.markAllAsTouched();
      return;
    }

    this.errorMessage.set(null);
    this.isSendingMessage.set(true);

    const content = this.messageForm.getRawValue().content.trim();
    this.studyGroupService
      .sendMessage(current.id, { content })
      .pipe(finalize(() => this.isSendingMessage.set(false)))
      .subscribe({
        next: (created) => {
          this.messages.update((list) =>
            list.some((item) => item.id === created.id) ? list : [...list, created]
          );
          this.messageForm.reset({ content: '' });
        },
        error: (err) => {
          this.errorMessage.set(
            extractApiErrorMessage(err, 'Não foi possível enviar a mensagem.')
          );
        },
      });
  }

  // permissão para excluir mensagem
  canDeleteMessage(message: StudyGroupMessageResponseDTO): boolean {
    const student = this.currentStudent();
    return student !== null && (student.id === message.sender.id || this.isCreator());
  }

  // verifica se mensagem é própria
  isOwnMessage(message: StudyGroupMessageResponseDTO): boolean {
    return this.currentStudent()?.id === message.sender.id;
  }

  // abre confirmação de exclusão
  requestDeleteMessage(message: StudyGroupMessageResponseDTO): void {
    if (!this.canDeleteMessage(message)) {
      return;
    }
    this.messageToDelete.set(message);
  }

  // exclui mensagem do chat
  confirmDeleteMessage(): void {
    const current = this.group();
    const target = this.messageToDelete();
    if (!current || !target || this.isDeletingMessage()) {
      return;
    }

    this.isDeletingMessage.set(true);
    this.studyGroupService
      .deleteMessage(current.id, target.id)
      .pipe(finalize(() => this.isDeletingMessage.set(false)))
      .subscribe({
        next: () => {
          this.messages.update((list) => list.filter((item) => item.id !== target.id));
          this.messageToDelete.set(null);
        },
        error: (err) => {
          this.messageToDelete.set(null);
          this.errorMessage.set(
            extractApiErrorMessage(err, 'Não foi possível excluir a mensagem.')
          );
        },
      });
  }

  // valida e cria postagem
  createPost(): void {
    const current = this.group();
    if (!current || !current.joinedByMe || this.postForm.invalid || this.isCreatingPost()) {
      this.postForm.markAllAsTouched();
      return;
    }

    this.errorMessage.set(null);
    this.isCreatingPost.set(true);

    const raw = this.postForm.getRawValue();
    this.studyGroupService
      .createPost(current.id, {
        content: raw.content.trim(),
        imageUrl: raw.imageUrl.trim() || null,
      })
      .pipe(finalize(() => this.isCreatingPost.set(false)))
      .subscribe({
        next: (created) => {
          this.posts.update((list) => [created, ...list]);
          this.postForm.reset({ content: '', imageUrl: '' });
          this.feedbackMessage.set('Postagem publicada no grupo!');
        },
        error: (err) => {
          this.errorMessage.set(
            extractApiErrorMessage(err, 'Não foi possível publicar a postagem no grupo.')
          );
        },
      });
  }

  // solicita exclusão do grupo
  requestDeleteGroup(): void {
    if (!this.isCreator()) {
      return;
    }
    this.confirmDeleteGroupOpen.set(true);
  }

  // exclui grupo de estudo
  confirmDeleteGroup(): void {
    const current = this.group();
    if (!current || this.isDeletingGroup()) {
      return;
    }

    this.isDeletingGroup.set(true);
    this.studyGroupService
      .delete(current.id)
      .pipe(finalize(() => this.isDeletingGroup.set(false)))
      .subscribe({
        next: () => {
          this.confirmDeleteGroupOpen.set(false);
          void this.router.navigate(['/study-groups']);
        },
        error: (err) => {
          this.confirmDeleteGroupOpen.set(false);
          this.errorMessage.set(
            extractApiErrorMessage(err, 'Não foi possível excluir o grupo de estudo.')
          );
        },
      });
  }

  // conecta ao WebSocket do chat
  private startChatSocket(groupId: number): void {
    this.stopChatSocket();
    this.chatSocketService.connect();
    this.chatSocketSub = this.chatSocketService.events$.subscribe((event) => {
      this.handleChatEvent(groupId, event);
    });
  }

  // desconecta WebSocket do chat
  private stopChatSocket(): void {
    this.chatSocketSub?.unsubscribe();
    this.chatSocketSub = null;
    this.chatSocketService.disconnect();
  }

  // processa eventos do chat
  private handleChatEvent(groupId: number, event: StudyGroupChatEventDTO): void {
    if (event.groupId !== groupId) {
      return;
    }

    if (event.type === 'MESSAGE_CREATED' && event.message) {
      const created = event.message;
      this.messages.update((list) =>
        list.some((item) => item.id === created.id) ? list : [...list, created]
      );
    } else if (event.type === 'MESSAGE_DELETED') {
      this.messages.update((list) => list.filter((item) => item.id !== event.messageId));
    }
  }
}
