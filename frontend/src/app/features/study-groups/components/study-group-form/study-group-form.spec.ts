import { provideHttpClient } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { StudyGroupForm } from './study-group-form';

describe('StudyGroupForm', () => {
  let component: StudyGroupForm;
  let fixture: ComponentFixture<StudyGroupForm>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [StudyGroupForm],
      providers: [provideHttpClient(), provideRouter([])],
    }).compileComponents();

    fixture = TestBed.createComponent(StudyGroupForm);
    component = fixture.componentInstance;
    fixture.detectChanges();
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
