import { provideHttpClient } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { StudyGroupDetail } from './study-group-detail';

describe('StudyGroupDetail', () => {
  let component: StudyGroupDetail;
  let fixture: ComponentFixture<StudyGroupDetail>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [StudyGroupDetail],
      providers: [provideHttpClient(), provideRouter([])],
    }).compileComponents();

    fixture = TestBed.createComponent(StudyGroupDetail);
    component = fixture.componentInstance;
    fixture.detectChanges();
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
