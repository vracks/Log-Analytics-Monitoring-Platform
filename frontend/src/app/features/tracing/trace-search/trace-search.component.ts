import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CardModule } from 'primeng/card';
import { InputTextModule } from 'primeng/inputtext';
import { ButtonModule } from 'primeng/button';
import { DropdownModule } from 'primeng/dropdown';
import { TableModule } from 'primeng/table';
import { TagModule } from 'primeng/tag';
import { DialogModule } from 'primeng/dialog';
import { ToastModule } from 'primeng/toast';
import { ProgressSpinnerModule } from 'primeng/progressspinner';
import { MessageService } from 'primeng/api';
import { TraceService } from '../../../core/services/trace.service';
import { TraceDto, SpanDto } from '../../../core/models/trace.model';

@Component({
  selector: 'app-trace-search',
  standalone: true,
  imports: [
    CommonModule, FormsModule, CardModule, InputTextModule, ButtonModule,
    DropdownModule, TableModule, TagModule, DialogModule, ToastModule,
    ProgressSpinnerModule
  ],
  providers: [MessageService],
  template: `
    <p-toast></p-toast>
    <div class="tracing-page">
      <div class="page-header">
        <h1>Distributed Tracing</h1>
      </div>

      <!-- Search -->
      <p-card class="mb-4">
        <div class="flex gap-3 flex-wrap align-items-end">
          <div class="flex flex-column gap-1">
            <label class="text-sm font-semibold">Service</label>
            <p-dropdown
              [options]="services"
              [(ngModel)]="selectedService"
              placeholder="Select Service"
              [showClear]="true"
              (onChange)="onServiceChange()"
              [style]="{ minWidth: '200px' }"
            ></p-dropdown>
          </div>
          <div class="flex flex-column gap-1">
            <label class="text-sm font-semibold">Operation</label>
            <p-dropdown
              [options]="operations"
              [(ngModel)]="selectedOperation"
              placeholder="Select Operation"
              [showClear]="true"
              [style]="{ minWidth: '200px' }"
            ></p-dropdown>
          </div>
          <div class="flex flex-column gap-1">
            <label class="text-sm font-semibold">Tags (JSON)</label>
            <input
              type="text"
              pInputText
              [(ngModel)]="tags"
              placeholder='e.g. http.status_code=200'
            />
          </div>
          <div class="flex flex-column gap-1">
            <label class="text-sm font-semibold">Lookback</label>
            <p-dropdown
              [options]="timeRanges"
              [(ngModel)]="selectedTimeRange"
              optionLabel="label"
              optionValue="value"
              [style]="{ minWidth: '160px' }"
            ></p-dropdown>
          </div>
          <div class="flex flex-column gap-1">
            <label class="text-sm font-semibold">Min Duration (μs)</label>
            <input
              type="number"
              pInputText
              [(ngModel)]="minDuration"
              placeholder="e.g. 1000"
              style="width: 120px"
            />
          </div>
          <div class="flex flex-column gap-1">
            <label class="text-sm font-semibold">Max Results</label>
            <input
              type="number"
              pInputText
              [(ngModel)]="limit"
              placeholder="20"
              style="width: 80px"
            />
          </div>
          <button pButton icon="pi pi-search" label="Search" (click)="search()" [loading]="loading"></button>
        </div>

        <!-- Direct trace ID lookup -->
        <div class="flex gap-3 mt-3 align-items-end">
          <div class="flex flex-column gap-1 flex-1">
            <label class="text-sm font-semibold">Trace ID Lookup</label>
            <input
              type="text"
              pInputText
              [(ngModel)]="traceId"
              placeholder="Enter Trace ID to view directly"
              class="w-full"
            />
          </div>
          <button pButton icon="pi pi-eye" label="View Trace" [outlined]="true" (click)="lookupTrace()"></button>
        </div>
      </p-card>

      <!-- Loading -->
      <div *ngIf="loading" class="flex justify-content-center p-5">
        <p-progressSpinner [style]="{ width: '50px', height: '50px' }"></p-progressSpinner>
      </div>

      <!-- Results -->
      <p-card *ngIf="!loading && traces.length > 0">
        <ng-template pTemplate="header">
          <div class="flex justify-content-between align-items-center px-3 pt-3">
            <span class="font-semibold">{{ traces.length }} Trace{{ traces.length !== 1 ? 's' : '' }} Found</span>
          </div>
        </ng-template>
        <p-table [value]="traces" styleClass="p-datatable-sm" [paginator]="traces.length > 20" [rows]="20">
          <ng-template pTemplate="header">
            <tr>
              <th>Trace ID</th>
              <th>Root Service</th>
              <th>Root Operation</th>
              <th>Duration</th>
              <th>Spans</th>
              <th>Services</th>
              <th>Status</th>
              <th>Started</th>
            </tr>
          </ng-template>
          <ng-template pTemplate="body" let-trace>
            <tr class="cursor-pointer" (click)="viewTrace(trace)">
              <td>
                <code class="trace-id">{{ trace.traceID | slice:0:12 }}...</code>
              </td>
              <td>{{ trace.rootServiceName || 'unknown' }}</td>
              <td>{{ trace.rootOperationName || 'unknown' }}</td>
              <td>{{ formatDuration(trace.duration) }}</td>
              <td>{{ trace.spanCount }}</td>
              <td>{{ trace.serviceCount }}</td>
              <td>
                <p-tag [value]="getTraceStatus(trace)" [severity]="getTraceStatus(trace) === 'error' ? 'danger' : 'success'"></p-tag>
              </td>
              <td>{{ formatTime(trace.startTime) }}</td>
            </tr>
          </ng-template>
          <ng-template pTemplate="emptymessage">
            <tr>
              <td colspan="8" class="text-center p-4">No traces found</td>
            </tr>
          </ng-template>
        </p-table>
      </p-card>

      <!-- No results message -->
      <p-card *ngIf="!loading && searched && traces.length === 0">
        <div class="text-center p-4">
          <i class="pi pi-search text-4xl text-400 mb-3"></i>
          <p class="text-600">No traces found matching your search criteria.</p>
        </div>
      </p-card>

      <!-- Trace Detail Dialog -->
      <p-dialog
        header="Trace Detail"
        [(visible)]="showTraceDetail"
        [style]="{ width: '90vw', maxWidth: '1200px' }"
        [modal]="true"
        [maximizable]="true"
      >
        <div *ngIf="selectedTrace" class="trace-detail">
          <div class="flex gap-4 mb-3">
            <div>
              <span class="text-500 text-sm">Trace ID</span>
              <div class="font-mono font-semibold">{{ selectedTrace.traceID }}</div>
            </div>
            <div>
              <span class="text-500 text-sm">Duration</span>
              <div class="font-semibold">{{ formatDuration(selectedTrace.duration) }}</div>
            </div>
            <div>
              <span class="text-500 text-sm">Services</span>
              <div class="font-semibold">{{ selectedTrace.serviceCount }}</div>
            </div>
            <div>
              <span class="text-500 text-sm">Spans</span>
              <div class="font-semibold">{{ selectedTrace.spanCount }}</div>
            </div>
            <div>
              <span class="text-500 text-sm">Started</span>
              <div class="font-semibold">{{ formatTime(selectedTrace.startTime) }}</div>
            </div>
          </div>

          <p-table [value]="selectedTrace.spans" styleClass="p-datatable-sm">
            <ng-template pTemplate="header">
              <tr>
                <th>Service</th>
                <th>Operation</th>
                <th>Span ID</th>
                <th>Duration</th>
                <th>Status</th>
                <th>Tags</th>
              </tr>
            </ng-template>
            <ng-template pTemplate="body" let-span>
              <tr>
                <td>
                  <span class="font-semibold">{{ span.serviceName }}</span>
                </td>
                <td>{{ span.operationName }}</td>
                <td><code class="text-sm">{{ span.spanID | slice:0:8 }}</code></td>
                <td>{{ formatDuration(span.duration) }}</td>
                <td>
                  <p-tag [value]="span.status" [severity]="span.status === 'error' ? 'danger' : 'success'" [style]="{ fontSize: '0.75rem' }"></p-tag>
                </td>
                <td>
                  <span *ngFor="let key of getTagKeys(span.tags)" class="tag-chip">
                    {{ key }}={{ span.tags[key] }}
                  </span>
                </td>
              </tr>
            </ng-template>
          </p-table>
        </div>
      </p-dialog>
    </div>
  `,
  styles: [`
    .page-header {
      margin-bottom: 1.5rem;
      h1 { margin: 0; font-size: 1.5rem; }
    }

    .trace-id {
      font-family: monospace;
      font-size: 0.85rem;
      color: #3b82f6;
    }

    .cursor-pointer {
      cursor: pointer;
      &:hover { background: #f8fafc; }
    }

    .font-mono {
      font-family: monospace;
    }

    .trace-detail {
      .tag-chip {
        display: inline-block;
        background: #f1f5f9;
        border-radius: 4px;
        padding: 2px 6px;
        margin: 1px 2px;
        font-size: 0.75rem;
        font-family: monospace;
      }
    }

    .mb-4 { margin-bottom: 1rem; }
  `]
})
export class TraceSearchComponent implements OnInit {
  // Search form
  selectedService = '';
  selectedOperation = '';
  traceId = '';
  tags = '';
  minDuration: number | null = null;
  limit: number = 20;
  selectedTimeRange = '1h';

  // Dropdown options
  services: string[] = [];
  operations: string[] = [];
  timeRanges = [
    { label: 'Last 15 minutes', value: '15m' },
    { label: 'Last 30 minutes', value: '30m' },
    { label: 'Last 1 hour', value: '1h' },
    { label: 'Last 3 hours', value: '3h' },
    { label: 'Last 6 hours', value: '6h' },
    { label: 'Last 12 hours', value: '12h' },
    { label: 'Last 24 hours', value: '24h' }
  ];

  // State
  traces: TraceDto[] = [];
  loading = false;
  searched = false;
  showTraceDetail = false;
  selectedTrace: TraceDto | null = null;

  constructor(
    private traceService: TraceService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    this.loadServices();
  }

  loadServices(): void {
    this.traceService.getServices().subscribe({
      next: (services) => {
        this.services = services.filter(s => s !== 'jaeger-query');
      },
      error: () => {
        this.messageService.add({
          severity: 'warn',
          summary: 'Warning',
          detail: 'Could not load services from tracing backend. Jaeger may not be running.'
        });
      }
    });
  }

  onServiceChange(): void {
    this.selectedOperation = '';
    this.operations = [];
    if (this.selectedService) {
      this.traceService.getOperations(this.selectedService).subscribe({
        next: (ops) => {
          this.operations = ops;
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to load operations'
          });
        }
      });
    }
  }

  search(): void {
    if (!this.selectedService) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Warning',
        detail: 'Please select a service to search traces'
      });
      return;
    }

    this.loading = true;
    this.searched = true;

    const now = Date.now() * 1000; // microseconds
    const lookbackMicros = this.parseLookback(this.selectedTimeRange);

    const params: Record<string, any> = {
      service: this.selectedService,
      startTimeMin: now - lookbackMicros,
      startTimeMax: now,
      limit: this.limit || 20
    };

    if (this.selectedOperation) {
      params['operation'] = this.selectedOperation;
    }
    if (this.tags) {
      params['tags'] = this.tags;
    }
    if (this.minDuration) {
      params['durationMin'] = this.minDuration;
    }

    this.traceService.searchTraces(params).subscribe({
      next: (response) => {
        this.traces = response.traces || [];
        this.loading = false;
      },
      error: (err) => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to search traces: ' + (err.message || 'Unknown error')
        });
      }
    });
  }

  lookupTrace(): void {
    if (!this.traceId) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Warning',
        detail: 'Please enter a Trace ID'
      });
      return;
    }

    this.loading = true;
    this.traceService.getTrace(this.traceId).subscribe({
      next: (trace) => {
        this.loading = false;
        if (trace) {
          this.selectedTrace = trace;
          this.showTraceDetail = true;
        } else {
          this.messageService.add({
            severity: 'warn',
            summary: 'Not Found',
            detail: `Trace ${this.traceId} not found`
          });
        }
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: `Failed to load trace ${this.traceId}`
        });
      }
    });
  }

  viewTrace(trace: TraceDto): void {
    this.selectedTrace = trace;
    this.showTraceDetail = true;
  }

  getTraceStatus(trace: TraceDto): string {
    if (!trace.spans) return 'ok';
    const hasError = trace.spans.some(s => s.status === 'error');
    return hasError ? 'error' : 'ok';
  }

  formatDuration(microseconds: number): string {
    if (microseconds < 1000) {
      return `${microseconds}μs`;
    } else if (microseconds < 1000000) {
      return `${(microseconds / 1000).toFixed(1)}ms`;
    } else {
      return `${(microseconds / 1000000).toFixed(2)}s`;
    }
  }

  formatTime(microseconds: number): string {
    if (!microseconds) return '-';
    const date = new Date(microseconds / 1000);
    return date.toLocaleTimeString();
  }

  getTagKeys(tags: Record<string, any>): string[] {
    if (!tags) return [];
    return Object.keys(tags).slice(0, 5);
  }

  private parseLookback(value: string): number {
    const num = parseInt(value, 10);
    const unit = value.replace(/\d/g, '');
    const multipliers: Record<string, number> = {
      'm': 60 * 1000 * 1000,
      'h': 3600 * 1000 * 1000,
      'd': 86400 * 1000 * 1000
    };
    return num * (multipliers[unit] || 3600 * 1000 * 1000);
  }
}
