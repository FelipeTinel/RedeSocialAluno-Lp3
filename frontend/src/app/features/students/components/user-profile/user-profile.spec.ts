import { provideHttpClient } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { UserProfile } from './user-profile';

describe('UserProfile', () => {
  let component: UserProfile;
  let fixture: ComponentFixture<UserProfile>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [UserProfile],
      providers: [provideHttpClient()],
    }).compileComponents();

    fixture = TestBed.createComponent(UserProfile);
    fixture.componentRef.setInput('profile', {
      id: 1,
      name: 'Alex Santos',
      email: 'alex@example.com',
      course: 'Computer Science',
      semester: 4,
      avatarUrl: null,
      bannerColor: '#0ea5e9',
      bio: 'Interested in web development.',
      followersCount: 128,
      followingCount: 84,
      isFollowing: false,
    });
    component = fixture.componentInstance;
    fixture.detectChanges();
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should render the profile input values', () => {
    const element = fixture.nativeElement as HTMLElement;

    expect(element.querySelector('h1')?.textContent).toContain('Alex Santos');
    expect(element.querySelector('.profile-bio')?.textContent).toContain(
      'Interested in web development.',
    );
    expect(element.querySelector('.profile-stats')?.textContent).toContain('128');
    expect(element.querySelector('.profile-stats')?.textContent).toContain('84');
    expect(element.textContent).not.toContain('Matrícula');
  });
});
