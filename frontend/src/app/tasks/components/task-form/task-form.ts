import { Component, inject, output } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { PRIORITIES, Priority } from '../../models/task.model';

@Component({
  selector: 'app-task-form',
  imports: [ReactiveFormsModule],
  templateUrl: './task-form.html',
  styleUrl: './task-form.css',
})
export class TaskForm {
  private readonly fb = inject(FormBuilder);

  readonly priorities = PRIORITIES;

  readonly taskAdded = output<{ title: string; priority: Priority }>();

  readonly form = this.fb.nonNullable.group({
    title: this.fb.nonNullable.control('', [
      Validators.required,
      Validators.maxLength(100),
    ]),
    priority: this.fb.nonNullable.control<Priority>('MEDIUM'),
  });

  onSubmit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.taskAdded.emit(this.form.getRawValue());
    this.form.reset({ title: '', priority: 'MEDIUM' });
  }
}