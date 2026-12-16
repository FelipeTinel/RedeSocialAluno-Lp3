import { provideHttpClient } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { EditProfile, type EditProfilePayload } from './edit-profile';
import type { StudentProfileResponseDTO } from '../../dtos/student-profile.dto';

const mockProfile: StudentProfileResponseDTO = {
  id: 1,
  registration: '202610001',
  name: 'Alex Santos',
  email: 'alex@example.com',
  course: 'Sistemas de Informação',
  semester: 4,
  avatarUrl: null,
  bannerColor: '#0ea5e9',
  bio: 'Estudante de tecnologia.',
  followersCount: 128,
  followingCount: 84,
  isFollowing: false,
  isMe: true,
};

describe('EditProfile', () => {
  let component: EditProfile;
  let fixture: ComponentFixture<EditProfile>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [EditProfile],
      providers: [provideHttpClient()],
    }).compileComponents();

    fixture = TestBed.createComponent(EditProfile);
    fixture.componentRef.setInput('profile', mockProfile);
    component = fixture.componentInstance;
    fixture.detectChanges();
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should populate initial values from profile input', () => {
    const element = fixture.nativeElement as HTMLElement;
    const courseInput = element.querySelector('#student-course') as HTMLInputElement | null;
    const semesterInput = element.querySelector('#student-semester') as HTMLInputElement | null;
    const bioTextarea = element.querySelector('#profile-bio') as HTMLTextAreaElement | null;

    const registrationInput = element.querySelector('#student-registration') as HTMLInputElement | null;

    expect(courseInput?.value).toBe('Sistemas de Informação');
    expect(semesterInput?.value).toBe('4');
    expect(bioTextarea?.value).toBe('Estudante de tecnologia.');
    expect(registrationInput?.value).toBe('202610001');
  });

  it('should display validation error when course is blank', () => {
    let emitted: EditProfilePayload | undefined;
    component.saveProfile.subscribe((payload) => {
      emitted = payload;
    });

    const element = fixture.nativeElement as HTMLElement;
    const courseInput = element.querySelector('#student-course') as HTMLInputElement;
    courseInput.value = '   ';
    courseInput.dispatchEvent(new Event('input'));

    const form = element.querySelector('form') as HTMLFormElement;
    form.dispatchEvent(new Event('submit'));
    fixture.detectChanges();

    expect(emitted).toBeUndefined();
    expect(element.querySelector('[role="alert"]')?.textContent).toContain('Corrija os campos destacados');
  });

  it('should emit saveProfile with updated values on submit', () => {
    let emitted: EditProfilePayload | undefined;
    component.saveProfile.subscribe((payload) => {
      emitted = payload;
    });

    const element = fixture.nativeElement as HTMLElement;
    const bioTextarea = element.querySelector('#profile-bio') as HTMLTextAreaElement;
    bioTextarea.value = 'Nova descrição do aluno';
    bioTextarea.dispatchEvent(new Event('input'));

    const form = element.querySelector('form') as HTMLFormElement;
    form.dispatchEvent(new Event('submit'));

    expect(emitted).toBeDefined();
    expect(emitted?.id).toBe(1);
    expect(emitted?.bio).toBe('Nova descrição do aluno');
  });

  it('should emit deleteProfile only after confirmation', () => {
    let deletedId: number | undefined;
    component.deleteProfile.subscribe((id) => {
      deletedId = id;
    });

    const buttons = Array.from(
      (fixture.nativeElement as HTMLElement).querySelectorAll('button'),
    );

    const deleteButton = buttons.find((btn) =>
      btn.textContent?.includes('Excluir perfil'),
    );
    deleteButton?.click();
    fixture.detectChanges();

    expect(deletedId).toBeUndefined();

    const updatedButtons = Array.from(
      (fixture.nativeElement as HTMLElement).querySelectorAll('button'),
    );
    const confirmButton = updatedButtons.find((btn) =>
      btn.textContent?.includes('Confirmar exclusão'),
    );
    confirmButton?.click();

    expect(deletedId).toBe(1);
  });
});