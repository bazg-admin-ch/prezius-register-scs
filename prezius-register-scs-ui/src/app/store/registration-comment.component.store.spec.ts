import { RegistrationCommentStore, ViewModel } from './registration-comment.component.store';
import { TestBed } from '@angular/core/testing';
import { RegistrationCommentDto, RegistrationCommentService } from '../modules/openapi';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { of, throwError } from 'rxjs';

describe('RegistrationCommentStore', (): void => {
  let store: RegistrationCommentStore;

  const registrationCommentService: Partial<jest.Mocked<RegistrationCommentService>> = {
    getRegistrationComments: jest.fn(),
    createRegistrationComment: jest.fn(),
  };

  beforeEach((): void => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [RegistrationCommentStore, { provide: RegistrationCommentService, useValue: registrationCommentService }],
    });
    store = TestBed.inject(RegistrationCommentStore);
  });

  afterEach((): void => {
    jest.clearAllMocks();
  });

  describe('initial state', (): void => {
    it('should_have_empty_comments_when_initialized', (done: jest.DoneCallback): void => {
      store.viewModel$.subscribe((vm: ViewModel): void => {
        expect(vm.comments).toEqual([]);
        done();
      });
    });
  });

  describe('loadComments', (): void => {
    it('should_call_getRegistrationComments_when_loadComments_is_triggered', (): void => {
      const comments: RegistrationCommentDto[] = [];
      registrationCommentService.getRegistrationComments!.mockReturnValue(of(comments) as any);

      store.loadComments('test-registration-id');

      expect(registrationCommentService.getRegistrationComments).toHaveBeenCalledWith('test-registration-id');
    });

    it('should_update_state_with_loaded_comments', (done: jest.DoneCallback): void => {
      const comments: RegistrationCommentDto[] = [
        {
          id: 'comment-1',
          comment: 'First comment',
          commentBy: { fullName: 'John Doe', preferredUsername: 'johndoe' },
          createdAt: '2026-07-01T10:00:00Z',
        },
        {
          id: 'comment-2',
          comment: 'Second comment',
          commentBy: { fullName: 'Jane Smith', preferredUsername: 'janesmith' },
          createdAt: '2026-07-01T11:00:00Z',
        },
      ];
      registrationCommentService.getRegistrationComments!.mockReturnValue(of(comments) as any);

      store.loadComments('test-registration-id');

      store.viewModel$.subscribe((vm: ViewModel): void => {
        expect(vm.comments).toEqual(comments);
        expect(vm.comments).toHaveLength(2);
        expect(vm.comments[0].comment).toBe('First comment');
        expect(vm.comments[1].comment).toBe('Second comment');
        done();
      });
    });

    it('should_handle_error_gracefully_when_loadComments_fails', (done: jest.DoneCallback): void => {
      registrationCommentService.getRegistrationComments!.mockReturnValue(throwError(() => new Error('API error')));

      store.loadComments('test-registration-id');

      store.viewModel$.subscribe((vm: ViewModel): void => {
        expect(vm.comments).toEqual([]);
        done();
      });
    });
  });

  describe('createComment', (): void => {
    it('should_call_createRegistrationComment_when_createComment_is_triggered', (): void => {
      registrationCommentService.createRegistrationComment!.mockReturnValue(of(undefined) as any);
      registrationCommentService.getRegistrationComments!.mockReturnValue(of([]) as any);

      store.createComment({ registrationId: 'test-registration-id', comment: 'New comment' });

      expect(registrationCommentService.createRegistrationComment).toHaveBeenCalledWith('test-registration-id', { comment: 'New comment' });
    });

    it('should_reload_comments_after_successful_creation', (): void => {
      registrationCommentService.createRegistrationComment!.mockReturnValue(of(undefined) as any);
      registrationCommentService.getRegistrationComments!.mockReturnValue(of([]) as any);

      store.createComment({ registrationId: 'test-registration-id', comment: 'New comment' });

      expect(registrationCommentService.getRegistrationComments).toHaveBeenCalledWith('test-registration-id');
    });

    it('should_update_state_after_comment_creation_and_reload', (done: jest.DoneCallback): void => {
      const updatedComments: RegistrationCommentDto[] = [
        {
          id: 'comment-1',
          comment: 'New comment',
          commentBy: { fullName: 'John Doe', preferredUsername: 'johndoe' },
          createdAt: '2026-07-01T12:00:00Z',
        },
      ];
      registrationCommentService.createRegistrationComment!.mockReturnValue(of(undefined) as any);
      registrationCommentService.getRegistrationComments!.mockReturnValue(of(updatedComments) as any);

      store.createComment({ registrationId: 'test-registration-id', comment: 'New comment' });

      store.viewModel$.subscribe((vm: ViewModel): void => {
        expect(vm.comments).toEqual(updatedComments);
        expect(vm.comments).toHaveLength(1);
        expect(vm.comments[0].comment).toBe('New comment');
        done();
      });
    });

    it('should_handle_error_gracefully_when_createComment_fails', (done: jest.DoneCallback): void => {
      registrationCommentService.createRegistrationComment!.mockReturnValue(throwError(() => new Error('API error')));

      store.createComment({ registrationId: 'test-registration-id', comment: 'New comment' });

      store.viewModel$.subscribe((vm: ViewModel): void => {
        expect(vm.comments).toEqual([]);
        done();
      });
    });
  });
});
