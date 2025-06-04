
#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>

// 进程状态枚举
typedef enum {
    NEW, READY, RUNNING, WAITING, TERMINATED
} ProcessState;

// 进程控制块结构
typedef struct PCB {
    int pid;                // 进程ID
    ProcessState state;     // 进程状态
    int priority;           // 优先级
    void (*task)(void);     // 进程要执行的任务函数
    struct PCB *next;       // 指向下一个PCB的指针(用于队列)
} PCB;

// 全局变量
PCB *ready_queue = NULL;    // 就绪队列
PCB *current_process = NULL; // 当前运行进程

// 创建新进程
PCB *create_process(int pid, void (*task)(void), int priority) {
    PCB *new_process = (PCB *)malloc(sizeof(PCB));
    if (!new_process) {
        perror("Failed to allocate memory for new process");
        exit(EXIT_FAILURE);
    }
    
    new_process->pid = pid;
    new_process->state = NEW;
    new_process->priority = priority;
    new_process->task = task;
    new_process->next = NULL;
    
    return new_process;
}

// 将进程加入就绪队列
void enqueue_process(PCB *process) {
    process->state = READY;
    
    if (!ready_queue) {
        ready_queue = process;
    } else {
        PCB *temp = ready_queue;
        while (temp->next) {
            temp = temp->next;
        }
        temp->next = process;
    }
}

// 从就绪队列取出下一个进程
PCB *dequeue_process() {
    if (!ready_queue) {
        return NULL;
    }
    
    PCB *process = ready_queue;
    ready_queue = ready_queue->next;
    process->next = NULL;
    return process;
}

// 进程调度函数
void schedule() {
    if (current_process) {
        current_process->state = READY;
        enqueue_process(current_process);
    }
    
    current_process = dequeue_process();
    if (current_process) {
        current_process->state = RUNNING;
    }
}

// 执行当前进程
void execute_process() {
    if (current_process) {
        printf("Executing process %d\n", current_process->pid);
        current_process->task();
        current_process->state = TERMINATED;
        printf("Process %d terminated\n", current_process->pid);
        free(current_process);
        current_process = NULL;
    }
}

// 示例进程任务1
void task1() {
    for (int i = 0; i < 3; i++) {
        printf("Task 1 - iteration %d\n", i);
        sleep(1);
    }
}

// 示例进程任务2
void task2() {
    for (int i = 0; i < 2; i++) {
        printf("Task 2 - iteration %d\n", i);
        sleep(1);
    }
}

// 示例进程任务3
void task3() {
    for (int i = 0; i < 4; i++) {
        printf("Task 3 - iteration %d\n", i);
        sleep(1);
    }
}

int main() {
    // 创建几个示例进程
    PCB *p1 = create_process(1, task1, 1);
    PCB *p2 = create_process(2, task2, 2);
    PCB *p3 = create_process(3, task3, 3);
    
    // 将进程加入就绪队列
    enqueue_process(p1);
    enqueue_process(p2);
    enqueue_process(p3);
    
    // 模拟调度和执行
    while (ready_queue || current_process) {
        schedule();
        execute_process();
    }
    
    printf("All processes completed\n");
    return 0;
}