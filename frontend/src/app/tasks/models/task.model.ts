export const PRIORITIES = ['LOW', 'MEDIUM', 'HIGH'] as const;

export type Priority = (typeof PRIORITIES)[number];

export interface TaskItem {
  id: number;
  title: string;
  priority: Priority;
  done: boolean;
}