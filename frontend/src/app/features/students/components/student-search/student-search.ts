import { Component, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { Subject, catchError, distinctUntilChanged, finalize, map, of, switchMap, timer } from 'rxjs';
import type { StudentSummaryDTO } from '../../../../shared/dtos/student.dto';
import { extractApiErrorMessage } from '../../../../shared/utils/http-error.util';
import { StudentService } from '../../services/student.service';

@Component({
  imports: [RouterLink],
  selector: 'app-student-search',
  templateUrl: './student-search.html',
})
export class StudentSearch {
  private readonly studentService = inject(StudentService);
  private readonly searchTerms = new Subject<string>();

  protected readonly searchTerm = signal('');
  protected readonly students = signal<StudentSummaryDTO[]>([]);
  protected readonly isLoading = signal(false);
  protected readonly errorMessage = signal<string | null>(null);

  constructor() {
    this.searchTerms
      .pipe(
        map((term) => term.trim()),
        distinctUntilChanged(),
        switchMap((term) => {
          this.errorMessage.set(null);

          if (term.length < 2) {
            this.students.set([]);
            this.isLoading.set(false);
            return of(null);
          }

          this.isLoading.set(true);
          return timer(300).pipe(
            switchMap(() => this.studentService.search(term)),
            catchError((error: unknown) => {
              this.errorMessage.set(
                extractApiErrorMessage(error, 'Não foi possível buscar os usuários.')
              );
              return of(null);
            }),
            finalize(() => this.isLoading.set(false))
          );
        }),
        takeUntilDestroyed()
      )
      .subscribe((page) => this.students.set(page?.content ?? []));
  }

  protected onSearchInput(event: Event): void {
    const term = (event.target as HTMLInputElement).value;
    this.searchTerm.set(term);
    this.searchTerms.next(term);
  }
}
