import { Component } from '@angular/core';
import type { StudentProfileResponseDTO } from './features/students/dtos/student-profile.dto';
import { UserProfile } from './components/user-profile/user-profile';

@Component({
  imports: [UserProfile],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  protected readonly studentProfile: StudentProfileResponseDTO = {
    id: 1,
    registration: '202400123',
    name: 'Alex Santos',
    email: 'alex@example.com',
    course: 'Computer Science',
    semester: 4,
    avatarUrl: null,
    bio: 'Interested in web development and collaborative projects.',
    followersCount: 128,
    followingCount: 84,
    isFollowing: false,
  };
}
