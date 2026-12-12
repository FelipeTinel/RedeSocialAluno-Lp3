import { Component, input } from '@angular/core';
import type { StudentProfileResponseDTO } from '../../dtos/student-profile.dto';

@Component({
  selector: 'app-user-profile',
  templateUrl: './user-profile.html',
  styleUrl: './user-profile.css',
})
export class UserProfile {
  profile = input.required<StudentProfileResponseDTO>();
}