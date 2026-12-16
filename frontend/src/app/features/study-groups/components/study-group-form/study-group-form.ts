import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { nonBlankValidator } from '../../../../shared/utils/form-validators.util';
import { extractApiErrorMessage } from '../../../../shared/utils/http-error.util';
import { StudyGroupService } from '../../services/study-group.service';

@Component({
  selector: 'app-study-group-form',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './study-group-form.html',
  styleUrl: './study-group-form.css',
})
export class StudyGroupForm implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly studyGroupService = inject(StudyGroupService);

  readonly groupId = signal<number | null>(null);
  readonly isEditMode = computed(() => this.groupId() !== null);
  readonly isLoading = signal(false);
  readonly isSubmitting = signal(false);
  readonly errorMessage = signal<string | null>(null);

  // formulário de grupo de estudo
  readonly form = this.fb.nonNullable.group({
    name: ['', [Validators.required, nonBlankValidator, Validators.maxLength(120)]],
    subject: ['', [Validators.required, nonBlankValidator, Validators.maxLength(120)]],
    description: ['', [Validators.maxLength(500)]],
    imageUrl: ['', [Validators.maxLength(500)]],
  });

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    // verifica se é modo edição
    if (idParam) {
      const parsedId = Number(idParam);
      if (Number.isInteger(parsedId) && parsedId > 0) {
        this.groupId.set(parsedId);
        this.loadGroup(parsedId);
      } else {
        this.errorMessage.set('Identificador de grupo inválido.');
      }
    }
  }

  // carrega grupo para edição
  private loadGroup(id: number): void {
    this.isLoading.set(true);
    this.errorMessage.set(null);

    this.studyGroupService
      .findById(id)
      .pipe(finalize(() => this.isLoading.set(false)))
      .subscribe({
        next: (group) => {
          this.form.patchValue({
            name: group.name,
            subject: group.subject,
            description: group.description ?? '',
            imageUrl: group.imageUrl ?? '',
          });
        },
        error: (err) => {
          this.errorMessage.set(
            extractApiErrorMessage(err, 'Não foi possível carregar o grupo para edição.')
          );
        },
      });
  }

  // valida e salva grupo
  submit(): void {
    if (this.form.invalid || this.isSubmitting()) {
      this.form.markAllAsTouched();
      return;
    }

    this.errorMessage.set(null);
    this.isSubmitting.set(true);

    const raw = this.form.getRawValue();
    const payload = {
      name: raw.name.trim(),
      subject: raw.subject.trim(),
      description: raw.description.trim() || null,
      imageUrl: raw.imageUrl.trim() || null,
    };

    const currentId = this.groupId();
    // decide entre criar ou atualizar
    const request$ =
      currentId !== null
        ? this.studyGroupService.update(currentId, payload)
        : this.studyGroupService.create(payload);

    request$
      .pipe(finalize(() => this.isSubmitting.set(false)))
      .subscribe({
        next: (saved) => {
          void this.router.navigate(['/study-groups', saved.id]);
        },
        error: (err) => {
          this.errorMessage.set(
            extractApiErrorMessage(err, 'Não foi possível salvar o grupo de estudo.')
          );
        },
      });
  }
}
