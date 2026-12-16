import { signal } from '@angular/core';
import { provideRouter } from '@angular/router';
import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { vi } from 'vitest';
import { AuthService } from '../../../auth/services/auth.service';
import type { StudentSummaryDTO } from '../../../../shared/dtos/student.dto';
import type { CommentResponseDTO, PostResponseDTO } from '../../dtos/post.dto';
import { PostService } from '../../services/post.service';
import { PostCard } from './post-card';

describe('PostCard', () => {
  const author: StudentSummaryDTO = {
    id: 1,
    name: 'Ana Souza',
    email: 'ana.souza@uneb.br',
    course: 'Sistemas de Informação',
    semester: 4,
    avatarUrl: null,
  };

  const otherStudent: StudentSummaryDTO = {
    id: 2,
    name: 'Bruno Lima',
    email: 'bruno.lima@uneb.br',
    course: 'Sistemas de Informação',
    semester: 5,
    avatarUrl: null,
  };

  const samplePost: PostResponseDTO = {
    id: 10,
    content: 'Alguém tem o resumo da aula de LP3?',
    imageUrl: null,
    author,
    likesCount: 2,
    commentsCount: 1,
    likedByMe: false,
    createdAt: '2026-12-06T20:00:00',
    updatedAt: '2026-12-06T20:00:00',
  };

  const sampleComment: CommentResponseDTO = {
    id: 100,
    postId: 10,
    content: 'Tenho sim, já subo no grupo!',
    author: otherStudent,
    createdAt: '2026-12-06T20:15:00',
  };

  let currentStudentSignal = signal<StudentSummaryDTO | null>(author);
  let isAuthenticatedSignal = signal(true);
  let postServiceMock: {
    like: ReturnType<typeof vi.fn>;
    unlike: ReturnType<typeof vi.fn>;
    update: ReturnType<typeof vi.fn>;
    delete: ReturnType<typeof vi.fn>;
    listComments: ReturnType<typeof vi.fn>;
    createComment: ReturnType<typeof vi.fn>;
    deleteComment: ReturnType<typeof vi.fn>;
    report: ReturnType<typeof vi.fn>;
  };

  beforeEach(async () => {
    currentStudentSignal = signal<StudentSummaryDTO | null>(author);
    isAuthenticatedSignal = signal(true);

    postServiceMock = {
      like: vi.fn().mockReturnValue(of({ postId: 10, likesCount: 3, likedByMe: true })),
      unlike: vi.fn().mockReturnValue(of({ postId: 10, likesCount: 1, likedByMe: false })),
      update: vi.fn().mockReturnValue(
        of({
          ...samplePost,
          content: 'Conteúdo atualizado',
          updatedAt: '2026-12-06T21:00:00',
        })
      ),
      delete: vi.fn().mockReturnValue(of(void 0)),
      listComments: vi.fn().mockReturnValue(of([sampleComment])),
      createComment: vi.fn().mockReturnValue(
        of({
          id: 101,
          postId: 10,
          content: 'Valeu!',
          author,
          createdAt: '2026-12-06T20:30:00',
        })
      ),
      deleteComment: vi.fn().mockReturnValue(of(void 0)),
      report: vi.fn().mockReturnValue(of({ postId: 10, reportsCount: 1, hidden: false })),
    };

    await TestBed.configureTestingModule({
      imports: [PostCard],
      providers: [
        provideRouter([]),
        { provide: PostService, useValue: postServiceMock },
        {
          provide: AuthService,
          useValue: {
            currentStudent: currentStudentSignal.asReadonly(),
            isAuthenticated: isAuthenticatedSignal.asReadonly(),
          },
        },
      ],
    }).compileComponents();
  });

  it('deve renderizar o conteúdo e autor da postagem', async () => {
    const fixture = TestBed.createComponent(PostCard);
    fixture.componentRef.setInput('post', samplePost);
    await fixture.whenStable();

    const element = fixture.nativeElement as HTMLElement;
    expect(element.textContent).toContain('Ana Souza');
    expect(element.textContent).toContain('Alguém tem o resumo da aula de LP3?');
  });

  it('deve abrir o perfil do autor ao clicar no nome', async () => {
    const fixture = TestBed.createComponent(PostCard);
    fixture.componentRef.setInput('post', samplePost);
    await fixture.whenStable();

    const authorLink = (fixture.nativeElement as HTMLElement).querySelector(
      'a'
    ) as HTMLAnchorElement;
    expect(authorLink.getAttribute('href')).toBe('/students/1');
  });

  it('deve ocultar botões de editar e excluir para quem não é o autor', async () => {
    currentStudentSignal.set(otherStudent);

    const fixture = TestBed.createComponent(PostCard);
    fixture.componentRef.setInput('post', samplePost);
    await fixture.whenStable();

    const element = fixture.nativeElement as HTMLElement;
    expect(element.querySelector('[aria-label="Editar postagem"]')).toBeNull();
    expect(element.querySelector('[aria-label="Excluir postagem"]')).toBeNull();
  });

  it('deve curtir a postagem e atualizar o contador', async () => {
    const fixture = TestBed.createComponent(PostCard);
    fixture.componentRef.setInput('post', samplePost);
    await fixture.whenStable();

    fixture.componentInstance.toggleLike();
    await fixture.whenStable();

    expect(postServiceMock.like).toHaveBeenCalledWith(10);
    expect(fixture.componentInstance.currentPost().likesCount).toBe(3);
    expect(fixture.componentInstance.currentPost().likedByMe).toBe(true);
  });

  it('deve carregar comentários ao expandir a seção', async () => {
    const fixture = TestBed.createComponent(PostCard);
    fixture.componentRef.setInput('post', samplePost);
    await fixture.whenStable();

    const element = fixture.nativeElement as HTMLElement;
    const commentsButton = element.querySelector(
      'button[aria-label="Ver comentários"]'
    ) as HTMLButtonElement;
    expect(commentsButton.textContent).toContain('Ver comentários');
    commentsButton.click();
    await fixture.whenStable();
    fixture.detectChanges();

    expect(postServiceMock.listComments).toHaveBeenCalledWith(10);
    expect(element.textContent).toContain('Tenho sim, já subo no grupo!');
    expect(element.querySelector('button[aria-label="Ocultar comentários"]')).not.toBeNull();
    const commentAuthorLink = element.querySelector(
      'app-post-comments a[href="/students/2"]'
    ) as HTMLAnchorElement | null;
    expect(commentAuthorLink).not.toBeNull();
  });

  it('deve emitir postDeleted após confirmar a exclusão', async () => {
    const fixture = TestBed.createComponent(PostCard);
    fixture.componentRef.setInput('post', samplePost);
    const deletedSpy = vi.fn();
    fixture.componentInstance.postDeleted.subscribe(deletedSpy);
    await fixture.whenStable();

    fixture.componentInstance.requestDelete();
    expect(fixture.componentInstance.showDeleteDialog()).toBe(true);

    fixture.componentInstance.confirmDelete();
    await fixture.whenStable();

    expect(postServiceMock.delete).toHaveBeenCalledWith(10);
    expect(deletedSpy).toHaveBeenCalledWith(10);
  });

  it('deve denunciar postagem de outro autor e emitir postDeleted quando ocultada', async () => {
    currentStudentSignal.set(otherStudent);
    postServiceMock.report.mockReturnValueOnce(
      of({ postId: 10, reportsCount: 3, hidden: true })
    );

    const fixture = TestBed.createComponent(PostCard);
    fixture.componentRef.setInput('post', samplePost);
    const deletedSpy = vi.fn();
    fixture.componentInstance.postDeleted.subscribe(deletedSpy);
    await fixture.whenStable();

    fixture.componentInstance.startReport();
    fixture.componentInstance.reportForm.setValue({ reason: 'Conteúdo impróprio no feed' });
    fixture.componentInstance.submitReport();
    await fixture.whenStable();

    expect(postServiceMock.report).toHaveBeenCalledWith(10, {
      reason: 'Conteúdo impróprio no feed',
    });
    expect(deletedSpy).toHaveBeenCalledWith(10);
  });
});
