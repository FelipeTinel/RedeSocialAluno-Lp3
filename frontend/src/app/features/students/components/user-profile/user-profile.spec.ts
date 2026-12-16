import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { vi } from 'vitest';
import type { StudentProfileResponseDTO } from '../../dtos/student-profile.dto';
import { FollowService } from '../../services/follow.service';
import { StudentService } from '../../services/student.service';
import { UserProfile } from './user-profile';

const mockProfile: StudentProfileResponseDTO = {
  id: 1,
  registration: '202610001',
  name: 'Alex Santos',
  email: 'alex@uneb.br',
  course: 'Computer Science',
  semester: 4,
  avatarUrl: null,
  bannerColor: '#0ea5e9',
  bio: 'Interested in web development.',
  followersCount: 128,
  followingCount: 84,
  isFollowing: false,
  isMe: true,
};

describe('UserProfile', () => {
  let component: UserProfile;
  let fixture: ComponentFixture<UserProfile>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [UserProfile],
      providers: [
        provideRouter([]),
        {
          provide: StudentService,
          useValue: {
            getMe: vi.fn().mockReturnValue(of(mockProfile)),
            getById: vi.fn().mockReturnValue(of(mockProfile)),
          },
        },
        {
          provide: FollowService,
          useValue: {
            follow: vi.fn().mockReturnValue(of(void 0)),
            unfollow: vi.fn().mockReturnValue(of(void 0)),
          },
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(UserProfile);
    component = fixture.componentInstance;
    fixture.detectChanges();
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should render the loaded profile without exposing private data', () => {
    const element = fixture.nativeElement as HTMLElement;

    expect(element.querySelector('h1')?.textContent).toContain('Alex Santos');
    expect(element.querySelector('.profile-bio')?.textContent).toContain(
      'Interested in web development.'
    );
    expect(element.querySelector('.profile-stats')?.textContent).toContain('128');
    expect(element.querySelector('.profile-stats')?.textContent).toContain('84');
    expect(element.textContent).not.toContain('202610001');
    expect(element.textContent).not.toContain('alex@uneb.br');
  });
});
