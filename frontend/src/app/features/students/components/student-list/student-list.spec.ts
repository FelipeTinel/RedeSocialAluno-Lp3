import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { vi } from 'vitest';
import type { StudentSummaryDTO } from '../../../../shared/dtos/student.dto';
import { StudentService } from '../../services/student.service';
import { StudentList } from './student-list';

const mockStudents: StudentSummaryDTO[] = [
  {
    id: 1,
    name: 'Ana Souza',
    email: 'ana.souza@uneb.br',
    course: 'Sistemas de Informação',
    semester: 4,
    avatarUrl: null,
  },
  {
    id: 2,
    name: 'Bruno Lima',
    email: 'bruno.lima@uneb.br',
    course: 'Ciência da Computação',
    semester: 5,
    avatarUrl: null,
  },
];

describe('StudentList', () => {
  let component: StudentList;
  let fixture: ComponentFixture<StudentList>;
  let studentServiceMock: { list: ReturnType<typeof vi.fn> };

  beforeEach(async () => {
    studentServiceMock = {
      list: vi.fn().mockReturnValue(
        of({
          content: mockStudents,
          totalElements: 2,
          totalPages: 1,
          size: 10,
          number: 0,
          first: true,
          last: true,
          empty: false,
        })
      ),
    };

    await TestBed.configureTestingModule({
      imports: [StudentList],
      providers: [
        provideRouter([]),
        { provide: StudentService, useValue: studentServiceMock },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(StudentList);
    component = fixture.componentInstance;
    fixture.detectChanges();
    await fixture.whenStable();
  });

  it('should create and load students on init', () => {
    expect(component).toBeTruthy();
    expect(studentServiceMock.list).toHaveBeenCalledWith({
      searchTerm: '',
      page: 0,
      size: 10,
    });

    const text = (fixture.nativeElement as HTMLElement).textContent ?? '';
    expect(text).toContain('Ana Souza');
    expect(text).toContain('Sistemas de Informação');
    expect(text).toContain('Bruno Lima');
  });

  it('should search students by name or course', () => {
    component.searchForm.setValue({ searchTerm: '  Ana  ' });
    component.onSearch();

    expect(studentServiceMock.list).toHaveBeenLastCalledWith({
      searchTerm: 'Ana',
      page: 0,
      size: 10,
    });
  });

  it('should render empty state when no students are returned', () => {
    studentServiceMock.list.mockReturnValueOnce(
      of({
        content: [],
        totalElements: 0,
        totalPages: 0,
        size: 10,
        number: 0,
        first: true,
        last: true,
        empty: true,
      })
    );

    component.onSearch();
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain(
      'Nenhum aluno encontrado.'
    );
  });
});
