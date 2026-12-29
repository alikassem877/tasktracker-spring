package com.alikassem.tasktracker.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "tasks")
public class TaskItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TaskPriority priority;

    @Column(nullable = false)
    private boolean done;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    protected TaskItem() {
    }

    public TaskItem(String title, TaskPriority priority, User user) {
        this.title = title;
        this.priority = priority;
        this.done = false;
        this.user = user;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public TaskPriority getPriority() {
        return priority;
    }

    public boolean isDone() {
        return done;
    }

    public User getUser() {
        return user;
    }

    public void complete() {
        this.done = true;
    }
}