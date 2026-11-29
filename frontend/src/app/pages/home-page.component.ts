import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { TranslatePipe } from '@ngx-translate/core';
import { ApiService } from '../core/api.service';

@Component({
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, TranslatePipe],
  template: `
    <section class="hero">
      <div class="hero-inner">
        <div class="hero-copy">
          <p class="eyebrow">{{ 'home.eyebrow' | translate }}</p>
          <h1>{{ 'home.title' | translate }}</h1>
          <p class="hero-description">{{ 'home.description' | translate }}</p>
          <form class="hero-search" (ngSubmit)="search()">
            <div class="field">
              <label for="homeCategory">{{ 'search.category' | translate }}</label>
              <select id="homeCategory" name="category" [(ngModel)]="category">
                <option value="">{{ 'search.allCategories' | translate }}</option>
                <option *ngFor="let item of categories" [value]="item">{{ item }}</option>
              </select>
            </div>
            <div class="field">
              <label for="homeZone">{{ 'search.zone' | translate }}</label>
              <input id="homeZone" name="zone" [(ngModel)]="zone" [placeholder]="'search.zoneHint' | translate">
            </div>
            <button class="button button-primary" type="submit">{{ 'home.startSearch' | translate }}</button>
          </form>
          <div class="trust-line"><span class="trust-dot" aria-hidden="true"></span>{{ 'home.trusted' | translate }}</div>
        </div>
        <div class="hero-art" aria-hidden="true">
          <div class="hero-orbit orbit-one"></div>
          <div class="hero-orbit orbit-two"></div>
          <div class="hero-symbol">⌂</div>
          <span class="floating-icon icon-home">✦</span>
          <span class="floating-icon icon-pin">⌖</span>
        </div>
      </div>
    </section>

    <section class="content-wrap home-discovery" aria-labelledby="categories-title">
      <header class="section-heading">
        <div>
          <p class="eyebrow">{{ 'home.searchEyebrow' | translate }}</p>
          <h2 id="categories-title">{{ 'home.searchTitle' | translate }}</h2>
        </div>
        <a class="button button-subtle" routerLink="/search">{{ 'home.startSearch' | translate }}</a>
      </header>
      <p class="loading-state" role="status" *ngIf="loading">{{ 'common.loading' | translate }}</p>
      <p class="error-message" role="alert" *ngIf="error">{{ error | translate }}</p>
      <p class="empty-state" *ngIf="!loading && !error && categories.length === 0">{{ 'home.noCategories' | translate }}</p>
      <div class="category-grid" *ngIf="categories.length">
        <a class="category-card" *ngFor="let item of categories"
          [routerLink]="['/search/results']" [queryParams]="{category: item}">
          <span class="category-icon" aria-hidden="true">{{ categoryIcon(item) }}</span>
          <span class="category-name">{{ item }}</span>
          <span class="category-link">{{ 'home.exploreCategory' | translate }} <span aria-hidden="true">→</span></span>
        </a>
      </div>
    </section>

    <section class="how-it-works">
      <div class="content-wrap">
        <p class="eyebrow">{{ 'home.howEyebrow' | translate }}</p>
        <h2>{{ 'home.howTitle' | translate }}</h2>
        <div class="steps-grid">
          <article class="step-card">
            <span class="step-number">01</span>
            <h3>{{ 'home.stepOneTitle' | translate }}</h3>
            <p>{{ 'home.stepOneText' | translate }}</p>
          </article>
          <article class="step-card">
            <span class="step-number">02</span>
            <h3>{{ 'home.stepTwoTitle' | translate }}</h3>
            <p>{{ 'home.stepTwoText' | translate }}</p>
          </article>
          <article class="step-card">
            <span class="step-number">03</span>
            <h3>{{ 'home.stepThreeTitle' | translate }}</h3>
            <p>{{ 'home.stepThreeText' | translate }}</p>
          </article>
        </div>
        <p class="home-assistant"><a routerLink="/chatbot">{{ 'home.chatbotLink' | translate }}</a></p>
      </div>
    </section>
  `,
  styles: [`
    .hero {
      background:
        radial-gradient(circle at 78% 45%, rgba(108, 187, 136, .16), transparent 25rem),
        linear-gradient(110deg, #eff7f0 0%, #f8faf7 58%, #f3f8f2 100%);
      overflow: hidden;
    }
    :host-context([data-theme='dark']) .hero { background: linear-gradient(110deg, #19261e, #1b3024); }
    .hero-inner {
      align-items: center;
      display: grid;
      gap: 2rem;
      grid-template-columns: minmax(0, 1.15fr) minmax(17rem, .75fr);
      margin-inline: auto;
      max-width: 1280px;
      min-height: 34rem;
      padding: clamp(2.5rem, 7vw, 5rem) var(--container-gutter);
    }
    .hero-copy { max-width: 46rem; position: relative; z-index: 1; }
    .eyebrow { color: var(--accent); font-size: .78rem; font-weight: 800; letter-spacing: .1em; margin: 0 0 .75rem; text-transform: uppercase; }
    h1, h2, h3, p { margin-top: 0; }
    .hero h1 { font-size: clamp(2.4rem, 5vw, 4rem); letter-spacing: -.055em; line-height: 1.08; margin-bottom: 1rem; max-width: 13ch; }
    .hero-description { color: var(--muted); font-size: 1.05rem; line-height: 1.7; max-width: 40rem; }
    .hero-search {
      align-items: end;
      background: var(--surface);
      border: 1px solid var(--border);
      border-radius: var(--radius-md);
      box-shadow: var(--shadow);
      display: grid;
      gap: .8rem;
      grid-template-columns: 1fr 1fr auto;
      margin-top: 1.7rem;
      padding: 1rem;
    }
    .hero-search .field label { font-size: .8rem; }
    .hero-search .button { min-height: 2.85rem; }
    .trust-line { align-items: center; color: var(--muted); display: flex; font-size: .9rem; gap: .55rem; margin-top: 1.2rem; }
    .trust-dot { background: #eab956; border-radius: 50%; height: .55rem; width: .55rem; }
    .hero-art { align-items: center; display: flex; height: 22rem; justify-content: center; position: relative; }
    .hero-orbit { border: 1px solid rgba(35, 122, 82, .15); border-radius: 50%; position: absolute; }
    .orbit-one { height: 20rem; width: 20rem; }
    .orbit-two { height: 15rem; width: 15rem; }
    .hero-symbol {
      align-items: center;
      background: var(--surface);
      border: 1px solid var(--border);
      border-radius: 2rem;
      box-shadow: var(--shadow);
      color: var(--accent);
      display: flex;
      font-size: 6rem;
      height: 12rem;
      justify-content: center;
      transform: rotate(4deg);
      width: 12rem;
    }
    .floating-icon { align-items: center; background: var(--surface); border-radius: 1rem; box-shadow: var(--shadow); color: var(--accent); display: flex; font-size: 1.4rem; height: 3.2rem; justify-content: center; position: absolute; width: 3.2rem; }
    .icon-home { left: 8%; top: 20%; }
    .icon-pin { bottom: 12%; right: 7%; }
    .home-discovery { padding-block: clamp(2.5rem, 6vw, 4.5rem); }
    .section-heading { align-items: end; display: flex; gap: 1rem; justify-content: space-between; margin-bottom: 1.5rem; }
    .section-heading h2, .how-it-works h2 { font-size: clamp(1.7rem, 3vw, 2.2rem); letter-spacing: -.04em; margin-bottom: 0; }
    .category-grid { display: grid; gap: 1rem; grid-template-columns: repeat(auto-fit, minmax(13rem, 1fr)); }
    .category-card { background: var(--surface); border: 1px solid var(--border); border-radius: var(--radius-md); display: grid; gap: .75rem; min-height: 10rem; padding: 1.2rem; text-decoration: none; transition: border-color 150ms ease, transform 150ms ease; }
    .category-card:hover { border-color: var(--accent); transform: translateY(-2px); }
    .category-icon { align-items: center; background: var(--accent-soft); border-radius: .8rem; color: var(--accent); display: inline-flex; font-size: 1.4rem; height: 2.8rem; justify-content: center; width: 2.8rem; }
    .category-name { color: var(--ink); font-size: 1.05rem; font-weight: 750; }
    .category-link { color: var(--accent); font-size: .85rem; font-weight: 700; }
    .loading-state, .empty-state { color: var(--muted); padding: 1.5rem; text-align: center; }
    .how-it-works { background: var(--surface-soft); padding-block: clamp(2.5rem, 6vw, 4.5rem); }
    .steps-grid { display: grid; gap: 1rem; grid-template-columns: repeat(3, 1fr); margin-top: 1.6rem; }
    .step-card { background: var(--surface); border: 1px solid var(--border); border-radius: var(--radius-md); padding: 1.4rem; }
    .step-number { color: var(--accent); display: block; font-size: .82rem; font-weight: 800; letter-spacing: .08em; margin-bottom: 1rem; }
    .step-card h3 { font-size: 1.05rem; margin-bottom: .5rem; }
    .step-card p { color: var(--muted); line-height: 1.6; margin-bottom: 0; }
    .home-assistant { margin: 1.5rem 0 0; }
    @media (max-width: 760px) {
      .hero-inner { grid-template-columns: 1fr; min-height: 0; }
      .hero-art { height: 12rem; }
      .orbit-one { height: 11rem; width: 11rem; }
      .orbit-two { height: 8rem; width: 8rem; }
      .hero-symbol { border-radius: 1.5rem; font-size: 4rem; height: 8rem; width: 8rem; }
      .hero-search { grid-template-columns: 1fr; }
      .steps-grid { grid-template-columns: 1fr; }
    }
    @media (max-width: 480px) {
      .section-heading { align-items: flex-start; flex-direction: column; }
    }
  `]
})
export class HomePageComponent implements OnInit {
  private readonly api = inject(ApiService);
  private readonly router = inject(Router);
  categories: string[] = [];
  loading = true;
  error = '';
  category = '';
  zone = '';

  ngOnInit(): void {
    this.api.getCategories().subscribe({
      next: categories => {
        this.categories = categories;
        this.loading = false;
      },
      error: () => {
        this.error = 'errors.categoriesLoad';
        this.loading = false;
      }
    });
  }

  search(): void {
    void this.router.navigate(['/search/results'], {
      queryParams: { category: this.category || null, zone: this.zone.trim() || null }
    });
  }

  categoryIcon(category: string): string {
    return category.toLocaleLowerCase().includes('plomb') ? '⌁' : '✦';
  }
}
