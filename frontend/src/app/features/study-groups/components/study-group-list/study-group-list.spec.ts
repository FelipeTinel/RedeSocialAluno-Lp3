import { provideHttpClient } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { vi } from 'vitest';
import { StudyGroupService } from '../../services/study-group.service';
import { StudyGroupList } from './study-group-list';

describe('StudyGroupList', () => {
  let component: StudyGroupList;
  let fixture: ComponentFixture<StudyGroupList>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [StudyGroupList],
      providers: [
        provideHttpClient(),
        provideRouter([]),
        {
          provide: StudyGroupService,
          useValue: {
            list: vi.fn().mockReturnValue(
              of({
                content: [],
                totalElements: 0,
                totalPages: 0,
                number: 0,
                size: 10,
              })
            ),
          },
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(StudyGroupList);
    component = fixture.componentInstance;
    fixture.detectChanges();
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
