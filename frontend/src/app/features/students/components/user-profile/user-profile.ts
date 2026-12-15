import { Component, computed, inject, input, output } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../../auth/services/auth.service';
import type { StudentProfileResponseDTO } from '../../dtos/student-profile.dto';

@Component({
  selector: 'app-user-profile',
  templateUrl: './user-profile.html',
})
export class UserProfile {
  private readonly router = inject(Router);
  private readonly authService = inject(AuthService);

  profile = input<StudentProfileResponseDTO | undefined>(undefined);
  errorMessage = input<string | null>(null);
  editProfile = output<void>();
  dismissError = output<void>();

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
      bannerColor: '#4f46e5',
      followersCount: 0,
      followingCount: 0,
      isFollowing: false,
    };
  });

  protected onEditClick(): void {
    this.editProfile.emit();
    void this.router.navigate(['/edit-profile']);
  }

  protected onDismissError(): void {
    this.dismissError.emit();
  }
}
