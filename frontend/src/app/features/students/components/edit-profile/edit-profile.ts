import { Component, effect, input, output, signal, inject } from '@angular/core';
import type { StudentProfileResponseDTO } from '../../dtos/student-profile.dto';
import { Router } from '@angular/router';

export interface EditProfilePayload {
  id?: number;
  avatarUrl: string;
  bannerColor: string;
  bio: string;
  registration: string;
  course: string;
  semester: number;
}

@Component({
  selector: 'app-edit-profile',
  templateUrl: './edit-profile.html',
})
export class EditProfile {
  profile = input<StudentProfileResponseDTO | undefined>(undefined);

  saveProfile = output<EditProfilePayload>();
  cancelEdit = output<void>();
  deleteProfile = output<number | undefined>();

  private readonly router = inject(Router);
  editProfile = output<void>();

  protected onBackClick(): void {
    this.editProfile.emit();
    void this.router.navigate(['/user-profile']);
  }

  protected readonly avatarUrl = signal('');
  protected readonly bannerColor = signal('#4f46e5');
  protected readonly bio = signal('');
  protected readonly registration = signal('');
  protected readonly course = signal('');
  protected readonly semester = signal<number>(1);
  protected readonly confirmDelete = signal(false);

  constructor() {
    effect(() => {
      const current = this.profile();
      if (!current) {
        return;
      }

      this.avatarUrl.set(current.avatarUrl ?? '');
      this.bio.set(current.bio ?? '');
      this.registration.set(current.registration ?? '');
      this.course.set(current.course ?? '');
      this.semester.set(current.semester ?? 1);
    });
  }

  protected onAvatarUrlChange(event: Event): void {
    const value = (event.target as HTMLInputElement).value;
    this.avatarUrl.set(value);
  }

  protected onBannerColorChange(event: Event): void {
    const value = (event.target as HTMLInputElement).value;
    this.bannerColor.set(value);
  }

  protected onBioChange(event: Event): void {
    const value = (event.target as HTMLTextAreaElement).value;
    this.bio.set(value);
  }

  protected onRegistrationChange(event: Event): void {
    const value = (event.target as HTMLInputElement).value;
    this.registration.set(value);
  }

  protected onCourseChange(event: Event): void {
    const value = (event.target as HTMLInputElement).value;
    this.course.set(value);
  }

  protected onSemesterChange(event: Event): void {
    const raw = Number((event.target as HTMLInputElement).value);
    this.semester.set(Number.isNaN(raw) || raw < 1 ? 1 : raw);
  }

  protected onSave(): void {
    this.saveProfile.emit({
      id: this.profile()?.id,
      avatarUrl: this.avatarUrl().trim(),
      bannerColor: this.bannerColor(),
      bio: this.bio().trim(),
      registration: this.registration().trim(),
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
}