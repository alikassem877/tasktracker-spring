import { Service, computed, signal } from '@angular/core';
import { TaskItem, Priority } from '../models/task.model';

@Service()
export class TaskStore {
  readonly tasks = signal<TaskItem[]>([]);

  readonly filter = signal<'All' | 'Active' | 'Done'>('All');

  readonly filteredTasks = computed(() => {
    const currentFilter = this.filter();

    if (currentFilter === 'Active') {
      return this.tasks().filter(task => !task.done);
    }

    if (currentFilter === 'Done') {
      return this.tasks().filter(task => task.done);
    }

    return this.tasks();
  });

  readonly completedCount = computed(
    () => this.tasks().filter(task => task.done).length
  );

  addTask(title: string, priority: Priority): void {
    const newTask: TaskItem = {
      id: 1,
      title,
      priority,
      done: false,
    };

    this.tasks.update(tasks => [
      ...tasks,
      { ...newTask, id: this.nextLocalId(tasks) },
    ]);
  }

  private nextLocalId(tasks: TaskItem[]): number {
    return tasks.length === 0
      ? 1
      : Math.max(...tasks.map(task => task.id)) + 1;
  }

  toggleTask(id: number): void {
    this.tasks.update(tasks =>
      tasks.map(task =>
        task.id === id
          ? { ...task, done: !task.done }
          : task
      )
    );
  }

  deleteTask(id: number): void {
    this.tasks.update(tasks =>
      tasks.filter(task => task.id !== id)
    );
  }
}