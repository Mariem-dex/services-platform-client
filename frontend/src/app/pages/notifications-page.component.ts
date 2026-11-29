import { errorTranslationKey } from '../core/error-translation';
import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { TranslatePipe } from '@ngx-translate/core';
import { ApiService } from '../core/api.service';
import { NotificationItem } from '../core/models';

@Component({
  standalone: true,
  imports: [CommonModule, TranslatePipe],
  template: `
    <section class="page-wrap">
      <header class="page-heading">
        <p class="eyebrow">{{ 'notifications.eyebrow' | translate }}</p>
        <h1>{{ 'notifications.title' | translate }}</h1>
        <p class="muted">{{ 'notifications.description' | translate }}</p>
      </header>
      <p class="error-message" role="alert" *ngIf="error">{{ error | translate }}</p>
      <section class="notification-group" *ngFor="let group of groups">
        <h2>{{ group.label | translate }} <span>{{ group.items.length }}</span></h2>
        <article class="notification-item" *ngFor="let item of group.items" [class.unread]="!item.read">
          <span class="notification-icon" aria-hidden="true">{{ iconFor(item.type) }}</span>
          <div class="notification-copy">
            <p>{{ item.message }}</p>
            <time [attr.datetime]="item.createdAt">{{ item.createdAt | date:'short' }}</time>
          </div>
          <button type="button" class="mark-read" *ngIf="!item.read"
            (click)="markRead(item)" [attr.aria-label]="'notifications.markRead' | translate">●</button>
        </article>
      </section>
      <div class="empty-state" *ngIf="!loading && items.length === 0 && !error">
        <span aria-hidden="true">♧</span>
        <h2>{{ 'notifications.emptyTitle' | translate }}</h2>
        <p>{{ 'notifications.emptyDescription' | translate }}</p>
      </div>
      <p class="muted" *ngIf="loading">{{ 'common.loading' | translate }}</p>
    </section>
  `,
  styleUrl: './notifications-page.component.scss'
})
export class NotificationsPageComponent implements OnInit {
  private readonly api = inject(ApiService);
  items: NotificationItem[] = [];
  loading = false;
  error = '';

  get groups(): { label: string; items: NotificationItem[] }[] {
    const now = new Date();
    const todayStart = new Date(now.getFullYear(), now.getMonth(), now.getDate()).getTime();
    const weekStart = todayStart - ((new Date(todayStart).getDay() + 6) % 7) * 86400000;
    const today: NotificationItem[] = [];
    const week: NotificationItem[] = [];
    const older: NotificationItem[] = [];
    for (const item of this.items) {
      const created = new Date(item.createdAt).getTime();
      if (created >= todayStart) today.push(item);
      else if (created >= weekStart) week.push(item);
      else older.push(item);
    }
    return [
      { label: 'notifications.today', items: today },
      { label: 'notifications.thisWeek', items: week },
      { label: 'notifications.older', items: older }
    ].filter(group => group.items.length > 0);
  }

  ngOnInit(): void {
    this.load();
  }

  markRead(item: NotificationItem): void {
    this.api.markNotificationRead(item.id).subscribe({
      next: updated => this.items = this.items.map(current => current.id === updated.id ? updated : current),
      error: error => this.error = errorTranslationKey(error, 'errors.notificationsUpdate')
    });
  }

  iconFor(type: string): string {
    if (type.includes('REGISTRATION')) return '✓';
    if (type.includes('MODERATION')) return '!';
    return '◷';
  }

  private load(): void {
    this.loading = true;
    this.api.getNotifications().subscribe({
      next: items => {
        this.items = items;
        this.loading = false;
      },
      error: error => {
        this.error = errorTranslationKey(error, 'errors.notificationsLoad');
        this.loading = false;
      }
    });
  }
}
