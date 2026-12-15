import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { vi } from 'vitest';
import type { StudentSummaryDTO } from '../../../../shared/dtos/student.dto';
import { StudentService } from '../../services/student.service';
import { StudentSearch } from './student-search';

describe('StudentSearch', () => {
  let component: StudentSearch;
  let fixture: ComponentFixture<StudentSearch>;
  let studentServiceMock: {
    search: ReturnType<typeof vi.fn>;
  };

  const student: StudentSummaryDTO = {
    id: 7,
    name: 'Ana Souza',
    email: 'ana@uneb.br',
    course: 'Sistemas de Informação',
    semester: 4,
    avatarUrl: null,
  };

  beforeEach(async () => {
    studentServiceMock = {
      search: vi.fn().mockReturnValue(of({
        content: [],
        totalElements: 0,
        totalPages: 0,
        size: 10,
        number: 0,
        first: true,
        last: true,
        empty: true,
      })),
    };

    await TestBed.configureTestingModule({
      imports: [StudentSearch],
      providers: [
        provideRouter([]),
        { provide: StudentService, useValue: studentServiceMock },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(StudentSearch);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('searches after the user types and links the result to their profile', async () => {
    studentServiceMock.search.mockReturnValue(of({
      content: [student],
      totalElements: 1,
      totalPages: 1,
      size: 10,
      number: 0,
      first: true,
      last: true,
      empty: false,
    }));

    vi.useFakeTimers();
    try {
      const input = (fixture.nativeElement as HTMLElement).querySelector(
        '#student-search'
      ) as HTMLInputElement;
      input.value = ' Ana ';
      input.dispatchEvent(new Event('input'));

      await vi.advanceTimersByTimeAsync(300);
      fixture.detectChanges();

      expect(studentServiceMock.search).toHaveBeenCalledWith('Ana');
      expect((fixture.nativeElement as HTMLElement).textContent).toContain('Ana Souza');
      expect(
        (fixture.nativeElement as HTMLElement)
          .querySelector('a[href="/students/7"]')
      ).not.toBeNull();
    } finally {
      vi.useRealTimers();
    }
  });
});
