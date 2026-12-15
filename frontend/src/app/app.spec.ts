import { TestBed } from '@angular/core/testing';
import { App } from './app';
import { GlobalErrorService } from './shared/services/global-error.service';

describe('App', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
    }).compileComponents();
  });

  it('should create the app', () => {
    const fixture = TestBed.createComponent(App);
    const app = fixture.componentInstance;
    expect(app).toBeTruthy();
  });

  it('should render and dismiss global error alert', () => {
    const fixture = TestBed.createComponent(App);
    const globalErrorService = TestBed.inject(GlobalErrorService);

    globalErrorService.show('Erro de comunicação com a API', 0);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    const alert = compiled.querySelector('[role="alert"]');
    expect(alert?.textContent).toContain('Erro de comunicação com a API');

    const closeButton = compiled.querySelector('button[aria-label="Fechar mensagem de erro"]') as HTMLButtonElement | null;
    closeButton?.click();
    fixture.detectChanges();

    expect(compiled.querySelector('[role="alert"]')).toBeNull();
  });
});
