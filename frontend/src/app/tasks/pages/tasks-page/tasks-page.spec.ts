import { TestBed } from '@angular/core/testing';
import { describe, expect, it, vi } from 'vitest';
import { of, throwError } from 'rxjs';

import { TasksPage } from './tasks-page';
import { TaskApiService } from '../../services/task-api.service';

describe('TasksPage', () => {
  it('should display the empty state when no tasks exist', async () => {
    const getTasksMock = vi.fn().mockReturnValue(of([]));

    await TestBed.configureTestingModule({
      imports: [TasksPage],
      providers: [
        {
          provide: TaskApiService,
          useValue: { getTasks: getTasksMock },
        },
      ],
    }).compileComponents();

    const fixture = TestBed.createComponent(TasksPage);
    fixture.detectChanges();

    expect(getTasksMock).toHaveBeenCalledOnce();

    expect(fixture.nativeElement.textContent).toContain(
      'Nothing here yet',
    );

    expect(fixture.nativeElement.textContent).toContain(
      'Create your first task to get started.',
    );
  });

  it('should display an error and retry loading tasks', async () => {
    const getTasksMock = vi
      .fn()
      .mockReturnValueOnce(
        throwError(() => new Error('Network error')),
      )
      .mockReturnValueOnce(of([]));

    await TestBed.configureTestingModule({
      imports: [TasksPage],
      providers: [
        {
          provide: TaskApiService,
          useValue: { getTasks: getTasksMock },
        },
      ],
    }).compileComponents();

    const fixture = TestBed.createComponent(TasksPage);
    fixture.detectChanges();

    // Verify the initial API failure.
    expect(getTasksMock).toHaveBeenCalledOnce();

    expect(
      fixture.nativeElement.querySelector('[role="alert"]')?.textContent,
    ).toContain('Unable to load tasks. Please try again.');

    // Find and click the retry button.
    const buttons = Array.from(
      fixture.nativeElement.querySelectorAll('button'),
    ) as HTMLButtonElement[];

    const retryButton = buttons.find((button) =>
      button.textContent?.includes('Try again'),
    );

    expect(retryButton).toBeDefined();

    retryButton!.click();
    fixture.detectChanges();

    // Verify the second API request succeeded.
    expect(getTasksMock).toHaveBeenCalledTimes(2);

    expect(fixture.nativeElement.textContent).toContain(
      'Nothing here yet',
    );
  });
});
