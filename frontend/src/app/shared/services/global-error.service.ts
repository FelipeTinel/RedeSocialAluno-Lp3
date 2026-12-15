import { Injectable, signal } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class GlobalErrorService {
  private readonly _message = signal<string | null>(null);
  private dismissTimer: ReturnType<typeof setTimeout> | null = null;

  readonly message = this._message.asReadonly();

  show(message: string, durationMs = 6000): void {
    this.clearTimer();
    this._message.set(message);

    if (durationMs > 0) {
      this.dismissTimer = setTimeout(() => {
        this._message.set(null);
        this.dismissTimer = null;
      }, durationMs);
    }
  }

  clear(): void {
    this.clearTimer();
    this._message.set(null);
  }

  private clearTimer(): void {
    if (this.dismissTimer !== null) {
      clearTimeout(this.dismissTimer);
      this.dismissTimer = null;
    }
  }
}
