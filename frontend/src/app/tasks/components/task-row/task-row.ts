import { Component, input, output } from '@angular/core';
import { TaskItem } from '../../models/task.model';

@Component({
  selector: 'app-task-row',
  imports: [],
  templateUrl: './task-row.html',
  styleUrl: './task-row.css',
})
export class TaskRow {
  readonly task = input.required<TaskItem>();

  readonly completed = output<number>();
  readonly deleted = output<number>();

  onComplete(): void {
    if (!this.task().done) {
      this.completed.emit(this.task().id);
    }
  }

  onDelete(): void {
    this.deleted.emit(this.task().id);
  }
}