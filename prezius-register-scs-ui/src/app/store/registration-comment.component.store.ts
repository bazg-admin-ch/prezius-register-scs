import { inject, Injectable } from '@angular/core';
import { ComponentStore } from '@ngrx/component-store';
import { RegistrationCommentDto, RegistrationCommentService } from '../modules/openapi';
import { EMPTY, Observable, tap } from 'rxjs';
import { catchError, switchMap } from 'rxjs/operators';

export interface RegistrationCommentState {
  comments: RegistrationCommentDto[];
}

export interface ViewModel {
  comments: RegistrationCommentDto[];
}

@Injectable()
export class RegistrationCommentStore extends ComponentStore<RegistrationCommentState> {
  private readonly registrationCommentService = inject(RegistrationCommentService);

  constructor() {
    super({
      comments: [],
    });
  }

  private readonly comments$ = this.select((state) => state.comments);

  readonly viewModel$: Observable<ViewModel> = this.select({
    comments: this.comments$,
  });

  private readonly setComments = this.updater((state: RegistrationCommentState, comments: RegistrationCommentDto[]) => ({
    ...state,
    comments,
  }));

  readonly loadComments = this.effect((registrationId$: Observable<string>) =>
    registrationId$.pipe(
      switchMap((registrationId) =>
        this.registrationCommentService.getRegistrationComments(registrationId).pipe(
          tap({
            next: (comments: RegistrationCommentDto[]) => this.setComments(comments),
          }),
          catchError(() => EMPTY),
        ),
      ),
    ),
  );

  readonly createComment = this.effect((params$: Observable<{ registrationId: string; comment: string }>) =>
    params$.pipe(
      switchMap(({ registrationId, comment }) =>
        this.registrationCommentService.createRegistrationComment(registrationId, { comment }).pipe(
          tap({
            next: () => this.loadComments(registrationId),
          }),
          catchError(() => EMPTY),
        ),
      ),
    ),
  );
}
