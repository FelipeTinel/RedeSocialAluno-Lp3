import { ComponentFixture, TestBed } from '@angular/core/testing';
import { signal } from '@angular/core';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { vi } from 'vitest';
import { AuthService } from '../../../auth/services/auth.service';
import type { StudentSummaryDTO } from '../../../../shared/dtos/student.dto';
import type { PostResponseDTO } from '../../../posts/dtos/post.dto';
import { PostService } from '../../../posts/services/post.service';
import { HomePage } from './home-page';

describe('HomePage', () => {
  let component: HomePage;
  let fixture: ComponentFixture<HomePage>;
  let postServiceMock: {
    list: ReturnType<typeof vi.fn>;
    create: ReturnType<typeof vi.fn>;
    like: ReturnType<typeof vi.fn>;
    unlike: ReturnType<typeof vi.fn>;
    update: ReturnType<typeof vi.fn>;
    delete: ReturnType<typeof vi.fn>;
    listComments: ReturnType<typeof vi.fn>;
    createComment: ReturnType<typeof vi.fn>;
    deleteComment: ReturnType<typeof vi.fn>;
  };
  const author: StudentSummaryDTO = {
    id: 2,
    name: 'Ana Souza',
    email: 'ana@uneb.br',
    course: 'Sistemas de Informação',
    semester: 4,
    avatarUrl: null,
  };
  const post: PostResponseDTO = {
    id: 12,
    content: 'Postagem carregada do servidor',
    imageUrl: null,
    author,
    likesCount: 0,
    commentsCount: 0,
    likedByMe: false,
    createdAt: '2026-12-15T10:00:00',
    updatedAt: null,
  };

  beforeEach(async () => {
    postServiceMock = {
      list: vi.fn().mockReturnValue(of({
        content: [post],
        totalElements: 1,
        totalPages: 1,
        size: 20,
        number: 0,
        first: true,
        last: true,
        empty: false,
      })),
      create: vi.fn().mockReturnValue(of(post)),
      like: vi.fn().mockReturnValue(of({ postId: post.id, likesCount: 1, likedByMe: true })),
      unlike: vi.fn().mockReturnValue(of({ postId: post.id, likesCount: 0, likedByMe: false })),
      update: vi.fn().mockReturnValue(of(post)),
      delete: vi.fn().mockReturnValue(of(void 0)),
      listComments: vi.fn().mockReturnValue(of([])),
      createComment: vi.fn().mockReturnValue(of({})),
      deleteComment: vi.fn().mockReturnValue(of(void 0)),
    };

    await TestBed.configureTestingModule({
      imports: [HomePage],
      providers: [
        provideRouter([]),
        {
          provide: AuthService,
          useValue: {
            currentStudent: signal(author).asReadonly(),
            isAuthenticated: signal(true).asReadonly(),
          },
        },
        { provide: PostService, useValue: postServiceMock },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(HomePage);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('loads real posts with the comments-enabled post card', () => {
    expect(postServiceMock.list).toHaveBeenCalledWith({ page: 0, size: 20 });
    expect((fixture.nativeElement as HTMLElement).textContent).toContain(
      'Postagem carregada do servidor'
    );
    expect((fixture.nativeElement as HTMLElement).querySelector('app-post-card')).not.toBeNull();
  });

  it('validates and submits a new post with optional imageUrl using Reactive Forms', () => {
    const form = (component as unknown as {
      createForm: {
        invalid: boolean;
        setValue: (value: { content: string; imageUrl: string }) => void;
      };
      createPost: () => void;
    });

    expect(form.createForm.invalid).toBe(true);

    form.createForm.setValue({ content: '   ', imageUrl: 'not-a-url' });
    expect(form.createForm.invalid).toBe(true);

    form.createForm.setValue({
      content: '  Nova postagem com foto  ',
      imageUrl: '  https://example.com/foto.png  ',
    });
    expect(form.createForm.invalid).toBe(false);

    form.createPost();
    expect(postServiceMock.create).toHaveBeenCalledWith({
      content: 'Nova postagem com foto',
      imageUrl: 'https://example.com/foto.png',
    });
  });
});
