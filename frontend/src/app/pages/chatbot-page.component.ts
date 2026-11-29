import { errorTranslationKey } from '../core/error-translation';
import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { TranslatePipe } from '@ngx-translate/core';
import { ApiService } from '../core/api.service';
import { ChatbotReply, ServiceCard } from '../core/models';

interface ChatMessage {
  sender: 'assistant' | 'client';
  text: string;
  services: ServiceCard[];
  incidentId: string | null;
}

@Component({
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, TranslatePipe],
  template: `
    <section class="chat-page">
      <header class="chat-heading">
        <p class="eyebrow">{{ 'chat.eyebrow' | translate }}</p>
        <h1>{{ 'chat.title' | translate }}</h1>
        <p class="muted">{{ 'chat.description' | translate }}</p>
      </header>
      <div class="chat-card">
        <div class="chat-top">
          <span class="bot-avatar" aria-hidden="true">✦</span>
          <div><strong>{{ 'chat.assistantName' | translate }}</strong><small>{{ 'chat.online' | translate }}</small></div>
          <span class="online-dot" aria-label="Online"></span>
        </div>
        <div class="message-list" aria-live="polite">
          <article class="message-row assistant-message">
            <span class="mini-avatar" aria-hidden="true">✦</span>
            <p>{{ 'chat.welcome' | translate }}</p>
          </article>
          <ng-container *ngFor="let message of messages">
            <article class="message-row" [class.client-message]="message.sender === 'client'"
              [class.assistant-message]="message.sender === 'assistant'">
              <span class="mini-avatar" *ngIf="message.sender === 'assistant'" aria-hidden="true">✦</span>
              <p>{{ message.text }}</p>
            </article>
            <div class="recommendations" *ngIf="message.services.length">
              <a class="recommendation-card" *ngFor="let service of message.services" [routerLink]="['/services', service.id]">
                <span class="recommendation-icon" aria-hidden="true">⌂</span>
                <span><strong>{{ service.title }}</strong><small>{{ service.category }} · {{ service.zone }}</small></span>
                <span class="rating">★ {{ service.averageRating | number:'1.1-1' }}</span>
              </a>
            </div>
            <form class="appeal-panel" *ngIf="message.incidentId" (ngSubmit)="submitAppeal(message.incidentId)">
              <label class="field">
                <span>{{ 'chat.appealPrompt' | translate }}</span>
                <textarea name="appealReason" [(ngModel)]="appealReason" maxlength="1000" required></textarea>
              </label>
              <button type="submit" class="button button-outline" [disabled]="!appealReason.trim()">{{ 'chat.submitAppeal' | translate }}</button>
            </form>
          </ng-container>
          <p class="error-message" role="alert" *ngIf="error">{{ error | translate }}</p>
        </div>
        <form class="chat-compose" (ngSubmit)="send()">
          <label class="visually-hidden" for="chat-message">{{ 'chat.messageLabel' | translate }}</label>
          <input id="chat-message" name="message" [(ngModel)]="draft" [placeholder]="'chat.placeholder' | translate"
            maxlength="1000" required>
          <button type="submit" class="button button-primary" [disabled]="busy || !draft.trim()">
            {{ 'chat.send' | translate }} <span aria-hidden="true">→</span>
          </button>
        </form>
        <p class="chat-footnote">{{ 'chat.disclaimer' | translate }}</p>
      </div>
    </section>
  `,
  styleUrl: './chatbot-page.component.scss'
})
export class ChatbotPageComponent implements OnInit {
  private readonly api = inject(ApiService);
  messages: ChatMessage[] = [];
  draft = '';
  appealReason = '';
  busy = false;
  error = '';
  private locale = 'fr';

  ngOnInit(): void {
    this.locale = localStorage.getItem('services.language') === 'ar' ? 'ar' : 'fr';
  }

  send(): void {
    const text = this.draft.trim();
    if (!text) return;
    this.messages.push({ sender: 'client', text, services: [], incidentId: null });
    this.draft = '';
    this.error = '';
    this.busy = true;
    this.api.chat(text, this.locale).subscribe({
      next: (reply: ChatbotReply) => {
        this.messages.push({
          sender: 'assistant',
          text: reply.reply,
          services: reply.services,
          incidentId: reply.moderationIncidentId
        });
        this.busy = false;
      },
      error: error => {
        this.error = errorTranslationKey(error, 'errors.chatbotReply');
        this.busy = false;
      }
    });
  }

  submitAppeal(incidentId: string): void {
    this.api.createModerationAppeal(incidentId, this.appealReason).subscribe({
      next: () => {
        this.error = '';
        this.messages.push({
          sender: 'assistant',
          text: this.locale === 'ar'
            ? 'تم إرسال الاعتراض للمراجعة البشرية.'
            : 'Votre contestation a été transmise pour examen humain.',
          services: [],
          incidentId: null
        });
        this.appealReason = '';
      },
      error: error => this.error = errorTranslationKey(error, 'errors.appealSubmit')
    });
  }
}
