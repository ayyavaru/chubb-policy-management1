
import { Component, OnInit, inject } from '@angular/core';
import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { PolicyService } from './services/policy.service';
import { Policy, PolicySummary } from './models/policy.model';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule, CurrencyPipe, DatePipe],
  template: `
    <div class="shell">
      <header>
        <div>
          <div class="eyebrow">APAC · INSURANCE OPERATIONS</div>
          <h1>Policy management</h1>
          <p>Search, review and monitor your policy portfolio.</p>
        </div>
        <div class="brand">CHUBB <span>●</span></div>
      </header>

      <section class="stats" *ngIf="summary">
        <article>
          <small>Total policies</small>
          <strong>{{ summary.totalPolicies | number }}</strong>
        </article>
        <article>
          <small>Active</small>
          <strong>{{ (summary.countsByStatus['ACTIVE'] || 0) | number }}</strong>
        </article>
        <article>
          <small>Pending</small>
          <strong>{{ (summary.countsByStatus['PENDING'] || 0) | number }}</strong>
        </article>
        <article>
          <small>Expiring in 30 days</small>
          <strong>{{ summary.expiringInNext30Days | number }}</strong>
        </article>
      </section>

      <section class="premium-strip" *ngIf="summary">
        <div>
          <small>Premium by line of business</small>
          <span *ngFor="let item of (summary.premiumByLineOfBusiness | keyvalue)">
            {{ item.key }}
            <b>{{ item.value | number:'1.0-0' }}</b>
          </span>
        </div>
      </section>

      <section class="panel">
        <div class="toolbar">
          <div>
            <h2>Policies</h2>
            <p>Browse and flag policies that need attention.</p>
          </div>

          <button
            class="primary"
            [disabled]="!selected.size || busy"
            (click)="flagSelected()">
            Flag selected ({{ selected.size }})
          </button>
        </div>

        <div class="filters">
          <input
            aria-label="Search policies"
            placeholder="Search policy number, policyholder or underwriter"
            [(ngModel)]="search"
            (keyup.enter)="load(0)">

          <select [(ngModel)]="status" (change)="load(0)">
            <option value="">All statuses</option>
            <option>ACTIVE</option>
            <option>PENDING</option>
            <option>EXPIRED</option>
            <option>CANCELLED</option>
          </select>

          <select [(ngModel)]="lob" (change)="load(0)">
            <option value="">All lines</option>
            <option>PROPERTY</option>
            <option>CASUALTY</option>
            <option>ABH</option>
            <option>MARINE</option>
          </select>

          <button class="secondary" (click)="clearFilters()">Clear</button>
        </div>

        <div *ngIf="error" class="error" role="alert">
          {{ error }}
        </div>

        <div *ngIf="loading" class="empty">
          Loading policies…
        </div>

        <div class="table-wrap" *ngIf="!loading">
          <table>
            <thead>
              <tr>
                <th>
                  <input
                    type="checkbox"
                    aria-label="Select all on page"
                    [checked]="allSelected"
                    (change)="toggleAll($event)">
                </th>

                <th>
                  <button class="sort" (click)="changeSort('policyNumber')">
                    Policy number ↕
                  </button>
                </th>

                <th>
                  <button class="sort" (click)="changeSort('policyholderName')">
                    Policyholder ↕
                  </button>
                </th>

                <th>Line of business</th>

                <th>
                  <button class="sort" (click)="changeSort('status')">
                    Status ↕
                  </button>
                </th>

                <th>
                  <button class="sort" (click)="changeSort('premiumAmount')">
                    Premium ↕
                  </button>
                </th>

                <th>
                  <button class="sort" (click)="changeSort('expiryDate')">
                    Expiry date ↕
                  </button>
                </th>

                <th>Review</th>
              </tr>
            </thead>

            <tbody>
              <tr *ngFor="let p of policies">
                <td>
                  <input
                    type="checkbox"
                    [checked]="selected.has(p.id)"
                    (change)="toggle(p.id, $event)">
                </td>

                <td class="number">{{ p.policyNumber }}</td>
                <td>{{ p.policyholderName }}</td>
                <td>{{ p.lineOfBusiness }}</td>

                <td>
                  <span
                    class="status"
                    [class]="'status ' + p.status.toLowerCase()">
                    {{ p.status }}
                  </span>
                </td>

                <td>
                  {{ p.premiumAmount | currency:p.currency:'symbol':'1.0-0' }}
                </td>

                <td>{{ p.expiryDate | date:'dd MMM yyyy' }}</td>

                <td>{{ p.flaggedForReview ? 'Flagged' : '—' }}</td>
              </tr>

              <tr *ngIf="!policies.length">
                <td colspan="8" class="empty">
                  No policies match your filters.
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <footer>
          <span>
            {{ total }} policies · Page {{ page + 1 }} of {{ totalPages || 1 }}
          </span>

          <div>
            <button
              class="secondary"
              [disabled]="page === 0"
              (click)="load(page - 1)">
              Previous
            </button>

            <button
              class="secondary"
              [disabled]="page + 1 >= totalPages"
              (click)="load(page + 1)">
              Next
            </button>
          </div>
        </footer>
      </section>

      <div class="toast" *ngIf="notice" role="status">
        {{ notice }}
      </div>
    </div>
  `
})
export class AppComponent implements OnInit {

  private api = inject(PolicyService);

  policies: Policy[] = [];
  summary: PolicySummary | null = null;

  selected = new Set<string>();

  search = '';
  status = '';
  lob = '';

  page = 0;
  size = 20;
  total = 0;
  totalPages = 0;

  sortBy = 'policyNumber';
  sortDirection = 'asc';

  loading = false;
  busy = false;

  error = '';
  notice = '';

  get allSelected(): boolean {
    return this.policies.length > 0 &&
      this.policies.every(p => this.selected.has(p.id));
  }

  ngOnInit(): void {
    this.api.summary().subscribe({
      next: s => this.summary = s,
      error: err => {
        console.error('Summary API failed:', err);
        this.error = 'Could not load summary. Check that the backend is running.';
      }
    });

    this.load();
  }

  load(page = this.page): void {
    this.loading = true;
    this.error = '';
    this.page = page;

    this.api.list({
      search: this.search,
      status: this.status,
      lineOfBusiness: this.lob,
      page: this.page,
      size: this.size,
      sortBy: this.sortBy,
      sortDirection: this.sortDirection
    }).subscribe({
      next: r => {
        console.log('Policy API response:', r);

        this.policies = r.content;
        this.total = r.totalElements;
        this.totalPages = r.totalPages;
        this.loading = false;
      },

      error: (err) => {
        console.error('Policy API failed:', err);
        console.error('Status:', err.status);
        console.error('Response:', err.error);
        console.error('Message:', err.message);

        this.loading = false;

        this.error =
          `Unable to load policies. HTTP ${err.status}: ${err.message}`;
      }
    });
  }

  toggle(id: string, e: Event): void {
    const checked = (e.target as HTMLInputElement).checked;

    if (checked) {
      this.selected.add(id);
    } else {
      this.selected.delete(id);
    }
  }

  toggleAll(e: Event): void {
    const checked = (e.target as HTMLInputElement).checked;

    this.policies.forEach(p =>
      checked ? this.selected.add(p.id) : this.selected.delete(p.id)
    );
  }

  flagSelected(): void {
    const ids = [...this.selected];

    if (!ids.length) {
      return;
    }

    this.busy = true;

    this.api.flag(ids).subscribe({
      next: r => {
        this.notice = r.message;
        this.selected.clear();
        this.busy = false;

        this.load();

        this.api.summary().subscribe({
          next: s => this.summary = s,
          error: err => console.error('Summary refresh failed:', err)
        });
      },

      error: err => {
        console.error('Flag API failed:', err);

        this.busy = false;
        this.error = 'Flag action failed. Please retry.';
      }
    });
  }

  changeSort(field: string): void {
    if (this.sortBy === field) {
      this.sortDirection =
        this.sortDirection === 'asc' ? 'desc' : 'asc';
    } else {
      this.sortBy = field;
      this.sortDirection = 'asc';
    }

    this.load(0);
  }

  clearFilters(): void {
    this.search = '';
    this.status = '';
    this.lob = '';

    this.load(0);
  }
}
