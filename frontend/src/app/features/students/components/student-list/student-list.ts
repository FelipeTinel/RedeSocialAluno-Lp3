import { StudentService } from './../../services/student.service';
import { ReactiveFormsModule, FormBuilder } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { StudentSummaryDTO } from '../../../../shared/dtos/student.dto';
import { Component, OnInit, inject, signal } from '@angular/core';
import { finalize } from 'rxjs';
import { extractApiErrorMessage } from '../../../../shared/utils/http-error.util';
import { getInitials } from '../../../../shared/utils/initials.util';

@Component({
  imports: [ReactiveFormsModule, RouterLink],
  selector: 'app-student-list',
  styleUrl: './student-list.css',
  templateUrl: './student-list.html',
})
export class StudentList implements OnInit {
  private readonly studentService = inject(StudentService);
  private readonly fb = inject(FormBuilder);

  readonly students = signal<StudentSummaryDTO[]>([]);
  readonly isLoading = signal(true);
  readonly errorMessage = signal<string | null>(null);
  readonly page = signal(0);
  readonly totalPages = signal(0);

  readonly searchForm = this.fb.nonNullable.group({
    searchTerm: [''],
  });

  readonly getInitials = getInitials;

  ngOnInit(): void {
    this.loadStudents(0);
  }

  // carrega lista paginada de alunos
  loadStudents(targetPage = 0): void {
    this.errorMessage.set(null);
    this.isLoading.set(true);

    const searchTerm = this.searchForm.getRawValue().searchTerm.trim();

    this.studentService
      .list({ searchTerm, page: targetPage, size: 10 })
      .pipe(finalize(() => this.isLoading.set(false)))
      .subscribe({
        next: (response) => {
          this.students.set(response.content);
          this.page.set(response.number);
          this.totalPages.set(response.totalPages);
        },
        error: (err) => {
          this.errorMessage.set(
            extractApiErrorMessage(err, 'Não foi possível carregar os alunos.')
          );
        },
      });
  }

  // executa busca por termo
  onSearch(): void {
    this.loadStudents(0);
  }

  // limpa filtro de busca
  clearSearch(): void {
    this.searchForm.reset({ searchTerm: '' });
    this.loadStudents(0);
  }

  // valida e troca de página
  goToPage(targetPage: number): void {
    if (targetPage < 0 || targetPage >= this.totalPages() || this.isLoading()) {
      return;
    }
    this.loadStudents(targetPage);
  }

}
