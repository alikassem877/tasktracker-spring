import { Component, input, output } from '@angular/core';
import { TaskItem } from '../../models/task.model';
import { TaskRow } from '../task-row/task-row';

@Component({
  selector: 'app-task-list',
  imports: [TaskRow],
  templateUrl: './task-list.html',
  styleUrl: './task-list.css',
})
export class TaskList {
  readonly tasks = input.required<TaskItem[]>();

  readonly taskCompleted = output<number>();
  readonly taskDeleted = output<number>();
}