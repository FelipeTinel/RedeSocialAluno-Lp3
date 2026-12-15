import { Component, computed, effect, input, output, signal, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import type { StudentProfileResponseDTO } from '../../dtos/student-profile.dto';
import { Router } from '@angular/router';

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

@Component({
  selector: 'app-edit-profile',
  imports: [FormsModule],
  templateUrl: './edit-profile.html',
})
export class EditProfile {
  profile = input<StudentProfileResponseDTO | undefined>(undefined);
  errorMessage = input<string | null>(null);

  saveProfile = output<EditProfilePayload>();
  cancelEdit = output<void>();
  deleteProfile = output<number | undefined>();
  dismissError = output<void>();

  private readonly router = inject(Router);
  editProfile = output<void>();

  protected onBackClick(): void {
    this.editProfile.emit();
    void this.router.navigate(['/user-profile']);
  }

  protected readonly avatarUrl = signal('');
  protected readonly bannerColor = signal(DEFAULT_BANNER_COLOR);
  protected readonly bio = signal('');
  protected readonly course = signal('');
  protected readonly semester = signal<number>(1);
  protected readonly confirmDelete = signal(false);

  protected readonly validationError = signal<string | null>(null);
  protected readonly avatarUrlError = signal<string | null>(null);
  protected readonly bannerColorError = signal<string | null>(null);
  protected readonly bioError = signal<string | null>(null);
  protected readonly courseError = signal<string | null>(null);
  protected readonly semesterError = signal<string | null>(null);

  protected readonly displayError = computed(
    () => this.validationError() || this.errorMessage()
  );

  constructor() {
    effect(() => {
      const current = this.profile();
      if (!current) {
        return;
      }

      this.avatarUrl.set(current.avatarUrl ?? '');
      this.bannerColor.set(current.bannerColor || DEFAULT_BANNER_COLOR);
      this.bio.set(current.bio ?? '');
      this.course.set(current.course ?? '');
      this.semester.set(current.semester ?? 1);
      this.clearValidationErrors();
    });
  }

  protected onAvatarUrlChange(event: Event): void {
    const value = (event.target as HTMLInputElement).value;
    this.avatarUrl.set(value);
    this.avatarUrlError.set(null);
  }

  protected onBannerColorChange(event: Event): void {
    const value = (event.target as HTMLInputElement).value;
    this.bannerColor.set(value);
    this.bannerColorError.set(null);
  }

  protected onBioChange(event: Event): void {
    const value = (event.target as HTMLTextAreaElement).value;
    this.bio.set(value);
    this.bioError.set(null);
  }

  protected onCourseChange(event: Event): void {
    const value = (event.target as HTMLInputElement).value;
    this.course.set(value);
    this.courseError.set(null);
  }

  protected onSemesterChange(event: Event): void {
    const raw = Number((event.target as HTMLInputElement).value);
    this.semester.set(Number.isNaN(raw) ? 0 : raw);
    this.semesterError.set(null);
  }

  protected onDismissError(): void {
    this.validationError.set(null);
    this.dismissError.emit();
  }

  protected onSave(): void {
    if (!this.validate()) {
      return;
    }

    this.saveProfile.emit({
      id: this.profile()?.id,
      avatarUrl: this.avatarUrl().trim(),
      bannerColor: this.bannerColor().trim() || DEFAULT_BANNER_COLOR,
      bio: this.bio().trim(),
      course: this.course().trim(),
      semester: this.semester(),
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
    this.deleteProfile.emit(this.profile()?.id);
  }

  private clearValidationErrors(): void {
    this.validationError.set(null);
    this.avatarUrlError.set(null);
    this.bannerColorError.set(null);
    this.bioError.set(null);
    this.courseError.set(null);
    this.semesterError.set(null);
  }

  private validate(): boolean {
    this.clearValidationErrors();

    let isValid = true;
    const trimmedAvatar = this.avatarUrl().trim();
    const trimmedBanner = this.bannerColor().trim();
    const trimmedBio = this.bio().trim();
    const trimmedCourse = this.course().trim();
    const currentSemester = this.semester();

    if (trimmedAvatar) {
      if (trimmedAvatar.length > 500) {
        this.avatarUrlError.set('A URL da imagem deve ter no máximo 500 caracteres.');
        isValid = false;
      } else if (!/^https?:\/\/.+/i.test(trimmedAvatar)) {
        this.avatarUrlError.set('Informe uma URL válida começando com http:// ou https://.');
        isValid = false;
      }
    }

    if (trimmedBanner && !HEX_COLOR_PATTERN.test(trimmedBanner)) {
      this.bannerColorError.set('Selecione uma cor de banner válida.');
      isValid = false;
    }

    if (trimmedBio.length > 500) {
      this.bioError.set('A biografia deve ter no máximo 500 caracteres.');
      isValid = false;
    }

    if (!trimmedCourse) {
      this.courseError.set('Informe o seu curso.');
      isValid = false;
    } else if (trimmedCourse.length > 120) {
      this.courseError.set('O curso deve ter no máximo 120 caracteres.');
      isValid = false;
    }

    if (!Number.isInteger(currentSemester) || currentSemester < 1 || currentSemester > 20) {
      this.semesterError.set('Informe um semestre válido entre 1 e 20.');
      isValid = false;
    }

    if (!isValid) {
      this.validationError.set('Corrija os campos destacados antes de salvar o perfil.');
    }

    return isValid;
  }
}