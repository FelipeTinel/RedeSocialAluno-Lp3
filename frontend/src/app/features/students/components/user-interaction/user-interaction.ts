import { Component, input, output, signal } from '@angular/core';

@Component({
  selector: 'app-user-interaction',
  templateUrl: './user-interaction.html',
})

export class UserInteraction {
  isFollowing = input<boolean>(false);
  targetName = input<string>('este aluno');

  followToggle = output<boolean>();

  protected readonly showUnfollowModal = signal(false);

  protected onMainButtonClick(): void {
    if (!this.isFollowing()) {
      this.followToggle.emit(true);
      return;
    }

    this.showUnfollowModal.set(true);
  }

  protected confirmUnfollow(): void {
    this.showUnfollowModal.set(false);
    this.followToggle.emit(false);
  }

  protected cancelUnfollow(): void {
    this.showUnfollowModal.set(false);
  }
}