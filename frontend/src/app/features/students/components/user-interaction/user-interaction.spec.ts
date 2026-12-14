import { ComponentFixture, TestBed } from '@angular/core/testing';
import { UserInteraction } from './user-interaction';

describe('UserInteraction', () => {
  let component: UserInteraction;
  let fixture: ComponentFixture<UserInteraction>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [UserInteraction],
    }).compileComponents();

    fixture = TestBed.createComponent(UserInteraction);
    fixture.componentRef.setInput('isFollowing', false);
    fixture.componentRef.setInput('targetName', 'Marina Souza');
    component = fixture.componentInstance;
    fixture.detectChanges();
    await fixture.whenStable();
  });

  it('should emit true when clicking Seguir', () => {
    let result: boolean | undefined;
    component.followToggle.subscribe((value) => (result = value));

    const btn = (fixture.nativeElement as HTMLElement).querySelector('button');
    btn?.click();

    expect(result).toBe(true);
  });

  it('should ask confirmation before emitting false on unfollow', () => {
    fixture.componentRef.setInput('isFollowing', true);
    fixture.detectChanges();

    let result: boolean | undefined;
    component.followToggle.subscribe((value) => (result = value));

    const root = fixture.nativeElement as HTMLElement;
    const followingBtn = Array.from(root.querySelectorAll('button')).find((b) =>
      b.textContent?.includes('Seguindo'),
    );
    followingBtn?.click();
    fixture.detectChanges();

    expect(result).toBeUndefined();

    const confirmBtn = Array.from(root.querySelectorAll('button')).find((b) =>
      b.textContent?.includes('Confirmar'),
    );
    confirmBtn?.click();

    expect(result).toBe(false);
  });
});