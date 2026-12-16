import { Component, computed, effect, inject, input, output, signal, OnInit } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { nonBlankValidator } from '../../../../shared/utils/form-validators.util';
import { AuthService } from '../../../auth/services/auth.service';
import type {
  StudentProfileResponseDTO,
  StudentUpdateRequestDTO,
} from '../../dtos/student-profile.dto';
import { StudentService } from '../../services/student.service';
import { extractApiErrorMessage } from '../../../../shared/utils/http-error.util';
import { finalize } from 'rxjs';

export interface EditProfilePayload {
  id?: number;
  avatarUrl: string;
  bannerColor: string;
  bio: string;
  course: string;
  semester: number;
}

const DEFAULT_BANNER_COLOR = '#4f46e5';
const HEX_COLOR_PATTERN = /^#[0-9a-fA-F]{6}$/;
const OPTIONAL_HTTP_URL_PATTERN = /^(\s*|https?:\/\/.+)$/i;

@Component({
  selector: 'app-edit-profile',
  imports: [ReactiveFormsModule],
  templateUrl: './edit-profile.html',
})
export class EditProfile implements OnInit{
  private readonly fb = inject(FormBuilder);
  private readonly router = inject(Router);
  private readonly studentService = inject(StudentService);
  private readonly authService = inject(AuthService);

  profile = input<StudentProfileResponseDTO | undefined>(undefined);
  errorMessage = input<string | null>(null);

  // resolve perfil atual do aluno
  protected readonly resolvedProfile = computed<StudentProfileResponseDTO | null>(() => {
    const inputProfile = this.profile();
    if (inputProfile) {
      return inputProfile;
    }

    if(this.loadedProfile()){
      return this.loadedProfile();
    }

    const currentStudent = this.authService.currentStudent();
    if (!currentStudent) {
      return null;
    }

    return {
      ...currentStudent,
      bio: null,
      bannerColor: DEFAULT_BANNER_COLOR,
      followersCount: 0,
      followingCount: 0,
      isFollowing: false,
      isMe: true,
    };
  });

  saveProfile = output<EditProfilePayload>();
  cancelEdit = output<void>();
  deleteProfile = output<number | undefined>();
  dismissError = output<void>();
  editProfile = output<void>();

  protected readonly loadedProfile = signal<StudentProfileResponseDTO | null>(null);
  protected readonly isLoading = signal(false);
  protected readonly isSubmitting = signal(false);
  protected readonly isDeleting = signal(false);
  protected readonly apiError = signal<string | null>(null);

  protected readonly confirmDelete = signal(false);
  protected readonly validationError = signal<string | null>(null);

  protected readonly displayError = computed(
    () => this.validationError() || this.apiError() || this.errorMessage()
  );

  // formulário de edição do perfil
  readonly form = this.fb.nonNullable.group({
    avatarUrl: ['', [Validators.maxLength(500), Validators.pattern(OPTIONAL_HTTP_URL_PATTERN)]],
    bannerColor: [DEFAULT_BANNER_COLOR, [Validators.required, Validators.pattern(HEX_COLOR_PATTERN)]],
    bio: ['', [Validators.maxLength(500)]],
    course: ['', [Validators.required, nonBlankValidator, Validators.maxLength(120)]],
    semester: [1, [Validators.required, Validators.min(1), Validators.max(20)]],
    email: ['', [Validators.required, nonBlankValidator, Validators.email, Validators.maxLength(160)]],
    name: ['', [Validators.required, nonBlankValidator, Validators.maxLength(120)]],
    registration: ['', [Validators.required, nonBlankValidator, Validators.maxLength(120)]],
  });

  constructor() {
    // preenche formulário ao carregar perfil
    effect(() => {
      const current = this.resolvedProfile();
      if (!current) {
        return;
      }

      this.form.patchValue({
        avatarUrl: current.avatarUrl ?? '',
        bannerColor: current.bannerColor || DEFAULT_BANNER_COLOR,
        bio: current.bio ?? '',
        course: current.course ?? '',
        semester: current.semester ?? 1,
        email: current.email ?? '',
        name: current.name ?? '',
        registration: current.registration ?? ''
      });
      this.validationError.set(null);
    });
  }

  public ngOnInit(): void {
    // busca perfil do aluno logado
    if (!this.profile()) {
      this.isLoading.set(true);
      this.apiError.set(null);
      this.studentService
        .getMe()
        .pipe(finalize(() => this.isLoading.set(false)))
        .subscribe({
          next: (response) => {
            this.loadedProfile.set(response);
          },
          error: (err) => {
            this.apiError.set(extractApiErrorMessage(err, 'Não foi possível carregar o perfil.'));
          },
        });
    }
  }

  protected onBackClick(): void {
    this.editProfile.emit();
    void this.router.navigate(['/user-profile']);
  }

  protected onDismissError(): void {
    this.apiError.set(null);
    this.validationError.set(null);
    this.dismissError.emit();
  }

  // valida e salva alterações
  protected onSave(): void {
    // valida campos obrigatórios
    if (this.form.invalid || this.isSubmitting()) {
      this.form.markAllAsTouched();
      this.validationError.set('Corrija os campos destacados antes de salvar o perfil.');
      return;
    }

    const id = this.resolvedProfile()?.id;
    if (!id) {
      this.apiError.set('Não foi possível identificar o aluno logado.');
      return;
    }

    this.validationError.set(null);
    this.apiError.set(null);
    const raw = this.form.getRawValue();

    this.saveProfile.emit({
      id,
      avatarUrl: raw.avatarUrl.trim(),
      bannerColor: raw.bannerColor.trim() || DEFAULT_BANNER_COLOR,
      bio: raw.bio.trim(),
      course: raw.course.trim(),
      semester: Number(raw.semester),
    });

    const payload: StudentUpdateRequestDTO = {
      name: raw.name.trim(),
      email: raw.email.trim(),
      registration: raw.registration.trim(),
      course: raw.course.trim(),
      semester: Number(raw.semester),
      bio: raw.bio.trim() || null,
      avatarUrl: raw.avatarUrl.trim() || null,
      bannerColor: raw.bannerColor.trim() || DEFAULT_BANNER_COLOR,
    };

    this.isSubmitting.set(true);
    this.studentService
      .update(id, payload)
      .pipe(finalize(() => this.isSubmitting.set(false)))
      .subscribe({
        next: (updated) => {
          this.loadedProfile.set(updated);
          this.authService.checkSession().subscribe();
          void this.router.navigate(['/user-profile']);
        },
        error: (err) => {
          this.apiError.set(extractApiErrorMessage(err, 'Não foi possível salvar o perfil.'));
        },
      });
  }

  protected onCancel(): void {
    this.cancelEdit.emit();
    void this.router.navigate(['/user-profile']);
  }

  // solicita confirmação de exclusão
  protected requestDelete(): void {
    this.confirmDelete.set(true);
  }

  protected cancelDelete(): void {
    this.confirmDelete.set(false);
  }

  // exclui conta e encerra sessão
  protected confirmDeleteProfile(): void {
    const id = this.resolvedProfile()?.id;
    if (!id || this.isDeleting()) {
      return;
    }

    this.deleteProfile.emit(id);
    this.apiError.set(null);
    this.isDeleting.set(true);

    this.studentService
      .delete(id)
      .pipe(finalize(() => this.isDeleting.set(false)))
      .subscribe({
        next: () => {
          this.authService.clearSession();
          void this.router.navigate(['/login']);
        },
        error: (err) => {
          this.confirmDelete.set(false);
          this.apiError.set(extractApiErrorMessage(err, 'Não foi possível excluir o perfil.'));
        },
      });
  }
}