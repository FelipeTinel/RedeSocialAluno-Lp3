import { Component, computed, effect, inject, input, output, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { nonBlankValidator } from '../../../../shared/utils/form-validators.util';
import { AuthService } from '../../../auth/services/auth.service';
import type { StudentProfileResponseDTO } from '../../dtos/student-profile.dto';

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
export class EditProfile {
  private readonly fb = inject(FormBuilder);
  private readonly router = inject(Router);
  private readonly authService = inject(AuthService);

  profile = input<StudentProfileResponseDTO | undefined>(undefined);
  errorMessage = input<string | null>(null);

  protected readonly resolvedProfile = computed<StudentProfileResponseDTO | null>(() => {
    const inputProfile = this.profile();
    if (inputProfile) {
      return inputProfile;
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

  protected readonly confirmDelete = signal(false);
  protected readonly validationError = signal<string | null>(null);

  protected readonly displayError = computed(
    () => this.validationError() || this.errorMessage()
  );

  readonly form = this.fb.nonNullable.group({
    avatarUrl: ['', [Validators.maxLength(500), Validators.pattern(OPTIONAL_HTTP_URL_PATTERN)]],
    bannerColor: [DEFAULT_BANNER_COLOR, [Validators.required, Validators.pattern(HEX_COLOR_PATTERN)]],
    bio: ['', [Validators.maxLength(500)]],
    course: ['', [Validators.required, nonBlankValidator, Validators.maxLength(120)]],
    semester: [1, [Validators.required, Validators.min(1), Validators.max(20)]],
  });

  constructor() {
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
      });
      this.validationError.set(null);
    });
  }

  protected onBackClick(): void {
    this.editProfile.emit();
    void this.router.navigate(['/user-profile']);
  }

  protected onDismissError(): void {
    this.validationError.set(null);
    this.dismissError.emit();
  }

  protected onSave(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.validationError.set('Corrija os campos destacados antes de salvar o perfil.');
      return;
    }

    this.validationError.set(null);
    const raw = this.form.getRawValue();

    this.saveProfile.emit({
      id: this.resolvedProfile()?.id,
      avatarUrl: raw.avatarUrl.trim(),
      bannerColor: raw.bannerColor.trim() || DEFAULT_BANNER_COLOR,
      bio: raw.bio.trim(),
      course: raw.course.trim(),
      semester: Number(raw.semester),
    });
  }

  protected onCancel(): void {
    this.cancelEdit.emit();
  }

  protected requestDelete(): void {
    this.confirmDelete.set(true);
  }

  protected cancelDelete(): void {
    this.confirmDelete.set(false);
  }

  protected confirmDeleteProfile(): void {
    this.deleteProfile.emit(this.resolvedProfile()?.id);
  }
}