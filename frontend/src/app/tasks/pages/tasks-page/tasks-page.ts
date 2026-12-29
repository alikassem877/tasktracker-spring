import {
  Component,
  computed,
  DestroyRef,
  inject,
  OnInit,
  signal,
} from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { debounceTime, distinctUntilChanged } from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';

import { TaskForm } from '../../components/task-form/task-form';
import { TaskList } from '../../components/task-list/task-list';
import { TaskApiService } from '../../services/task-api.service';
import { TaskItem, Priority } from '../../models/task.model';

@Component({
  selector: 'app-tasks-page',
  imports: [TaskForm, TaskList, ReactiveFormsModule],
  templateUrl: './tasks-page.html',
  styleUrl: './tasks-page.css',
})
export class TasksPage implements OnInit {
  private readonly taskApi = inject(TaskApiService);
  private readonly destroyRef = inject(DestroyRef);

  // Search
  readonly searchControl = new FormControl('', {
    nonNullable: true,
  });

  readonly searchTerm = signal('');

  // Task state
  readonly tasks = signal<TaskItem[]>([]);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);

  // Derived state
  readonly filteredTasks = computed(() => {
    const term = this.searchTerm().trim().toLowerCase();

    return this.tasks().filter(task =>
      task.title.toLowerCase().includes(term)
    );
  });

  readonly completedCount = computed(
    () => this.tasks().filter(task => task.done).length
  );

  // Initialize
  ngOnInit(): void {
    this.searchControl.valueChanges
      .pipe(
        debounceTime(300),
        distinctUntilChanged(),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe(value => this.searchTerm.set(value));

    this.loadTasks();
  }

  // Load tasks
  loadTasks(): void {
    this.loading.set(true);
    this.error.set(null);

    this.taskApi.getTasks().subscribe({
      next: tasks => {
        this.tasks.set(tasks);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Unable to load tasks. Please try again.');
        this.loading.set(false);
      },
    });
  }

  // Create task
  addTask(task: { title: string; priority: Priority }): void {
    this.error.set(null);

    this.taskApi.createTask(task).subscribe({
      next: () => this.loadTasks(),
      error: () => {
        this.error.set('Unable to create task. Please try again.');
      },
    });
  }

  // Complete task
  completeTask(id: number): void {
    this.error.set(null);

    this.taskApi.completeTask(id).subscribe({
      next: () => this.loadTasks(),
      error: () => {
        this.error.set('Unable to complete task. Please try again.');
      },
    });
  }

  // Delete task
  deleteTask(id: number): void {
    this.error.set(null);

    this.taskApi.deleteTask(id).subscribe({
      next: () => this.loadTasks(),
      error: () => {
        this.error.set('Unable to delete task. Please try again.');
      },
    });
  }
}
