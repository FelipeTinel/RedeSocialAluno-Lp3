import { Component, inject, input, output } from '@angular/core';
import { Router } from '@angular/router';
import type { StudentProfileResponseDTO } from '../../dtos/student-profile.dto';

const MOCK_STUDENT_PROFILE: StudentProfileResponseDTO = {
  id: 1,
  name: 'Alex Santos',
  email: 'alex@example.com',
  course: 'Sistemas de Informação',
  semester: 4,
  avatarUrl: null,
  bannerColor: '#4f46e5',
  bio: 'Interessado em desenvolvimento web e projetos colaborativos.',
  followersCount: 128,
  followingCount: 84,
  isFollowing: false,
};
@Component({
  selector: 'app-user-profile',
  templateUrl: './user-profile.html',
})
export class UserProfile {
  private readonly router = inject(Router);

  profile = input<StudentProfileResponseDTO | undefined>(MOCK_STUDENT_PROFILE);
  errorMessage = input<string | null>(null);
  editProfile = output<void>();
  dismissError = output<void>();

  protected onEditClick(): void {
    this.editProfile.emit();
    void this.router.navigate(['/edit-profile']);
  }

  protected onDismissError(): void {
    this.dismissError.emit();
  }
}