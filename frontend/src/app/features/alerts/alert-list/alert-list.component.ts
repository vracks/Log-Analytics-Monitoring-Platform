import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { TableModule } from 'primeng/table';
import { TagModule } from 'primeng/tag';
import { TabViewModule } from 'primeng/tabview';
import { CardModule } from 'primeng/card';
import { DialogModule } from 'primeng/dialog';
import { InputTextModule } from 'primeng/inputtext';
import { InputTextareaModule } from 'primeng/inputtextarea';
import { DropdownModule } from 'primeng/dropdown';
import { InputSwitchModule } from 'primeng/inputswitch';
import { TooltipModule } from 'primeng/tooltip';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { ConfirmationService, MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { InputNumberModule } from 'primeng/inputnumber';
import { Subject, takeUntil, forkJoin } from 'rxjs';
import { AlertService } from '../../../core/services/alert.service';
import { NotificationService } from '../../../core/services/notification.service';
import { AlertRule, AlertRuleCreateRequest, AlertInstance, AlertSilence, AlertSilenceCreateRequest, AlertStats } from '../../../core/models/alert.model';
import { NotificationChannel, NotificationChannelCreateRequest } from '../../../core/models/notification.model';

@Component({
  selector: 'app-alert-list',
  standalone: true,
  imports: [
    CommonModule, FormsModule, ButtonModule, TableModule, TagModule,
    TabViewModule, CardModule, DialogModule, InputTextModule, InputTextareaModule,
    DropdownModule, InputSwitchModule, TooltipModule, ConfirmDialogModule,
    ToastModule, InputNumberModule
  ],
  providers: [ConfirmationService, MessageService],
  template: `
    <div class="alerts-page">
      <div class="page-header">
        <h1>Alerts</h1>
        <div class="header-stats" *ngIf="stats">
          <p-tag [value]="stats.firingCount + ' Firing'" severity="danger" styleClass="mr-2"></p-tag>
          <p-tag [value]="stats.acknowledgedCount + ' Acknowledged'" severity="warning" styleClass="mr-2"></p-tag>
          <p-tag [value]="stats.silencedCount + ' Silenced'" severity="info" styleClass="mr-2"></p-tag>
          <p-tag [value]="stats.enabledRules + '/' + stats.totalRules + ' Rules'" severity="success"></p-tag>
        </div>
      </div>

      <p-toast></p-toast>
      <p-confirmDialog></p-confirmDialog>

      <p-tabView>
        <!-- Active Alerts Tab -->
        <p-tabPanel header="Active Alerts">
          <div class="tab-actions mb-3">
            <p-dropdown [options]="instanceStatusOptions" [(ngModel)]="instanceStatusFilter"
                        placeholder="Filter by status" (onChange)="loadInstances()"
                        [showClear]="true" styleClass="mr-2"></p-dropdown>
          </div>
          <p-table [value]="alertInstances" styleClass="p-datatable-sm" [paginator]="true" [rows]="15">
            <ng-template pTemplate="header">
              <tr>
                <th>Severity</th>
                <th>Rule</th>
                <th>Status</th>
                <th>Value</th>
                <th>Triggered</th>
                <th>Actions</th>
              </tr>
            </ng-template>
            <ng-template pTemplate="body" let-alert>
              <tr>
                <td>
                  <p-tag [value]="alert.severity" [severity]="getSeverityColor(alert.severity)"></p-tag>
                </td>
                <td>{{ alert.ruleName || 'Unknown Rule' }}</td>
                <td>
                  <p-tag [value]="alert.status" [severity]="getStatusColor(alert.status)"></p-tag>
                </td>
                <td>{{ alert.value !== null ? alert.value : '-' }}</td>
                <td>{{ alert.triggeredAt | date:'short' }}</td>
                <td>
                  <button pButton icon="pi pi-check" class="p-button-text p-button-sm p-button-success"
                          pTooltip="Acknowledge" *ngIf="alert.status === 'firing'"
                          (click)="acknowledgeAlert(alert)"></button>
                  <button pButton icon="pi pi-check-circle" class="p-button-text p-button-sm p-button-info"
                          pTooltip="Resolve" *ngIf="alert.status !== 'resolved'"
                          (click)="resolveAlert(alert)"></button>
                  <button pButton icon="pi pi-volume-off" class="p-button-text p-button-sm p-button-warning"
                          pTooltip="Silence" *ngIf="alert.status === 'firing'"
                          (click)="silenceAlert(alert)"></button>
                </td>
              </tr>
            </ng-template>
            <ng-template pTemplate="emptymessage">
              <tr>
                <td colspan="6" class="text-center p-4 text-muted">
                  <i class="pi pi-check-circle text-4xl text-green-500 mb-2" style="display:block"></i>
                  <p>No active alerts. All systems operational.</p>
                </td>
              </tr>
            </ng-template>
          </p-table>
        </p-tabPanel>

        <!-- Alert Rules Tab -->
        <p-tabPanel header="Alert Rules">
          <div class="tab-actions mb-3">
            <button pButton icon="pi pi-plus" label="Create Rule" (click)="showRuleDialog()"></button>
          </div>
          <p-table [value]="alertRules" styleClass="p-datatable-sm" [paginator]="true" [rows]="15">
            <ng-template pTemplate="header">
              <tr>
                <th>Name</th>
                <th>Type</th>
                <th>Source</th>
                <th>Severity</th>
                <th>Enabled</th>
                <th>Actions</th>
              </tr>
            </ng-template>
            <ng-template pTemplate="body" let-rule>
              <tr>
                <td>{{ rule.name }}</td>
                <td>
                  <p-tag [value]="rule.type" severity="info"></p-tag>
                </td>
                <td>{{ rule.source }}</td>
                <td>
                  <p-tag [value]="rule.severity" [severity]="getSeverityColor(rule.severity)"></p-tag>
                </td>
                <td>
                  <i [class]="rule.enabled ? 'pi pi-check text-green-500' : 'pi pi-times text-red-500'"
                     style="cursor: pointer" (click)="toggleRule(rule)" pTooltip="Toggle enabled"></i>
                </td>
                <td>
                  <button pButton icon="pi pi-pencil" class="p-button-text p-button-sm"
                          (click)="editRule(rule)"></button>
                  <button pButton icon="pi pi-trash" class="p-button-text p-button-sm p-button-danger"
                          (click)="confirmDeleteRule(rule)"></button>
                </td>
              </tr>
            </ng-template>
            <ng-template pTemplate="emptymessage">
              <tr>
                <td colspan="6" class="text-center p-4 text-muted">No alert rules configured yet.</td>
              </tr>
            </ng-template>
          </p-table>
        </p-tabPanel>

        <!-- Silences Tab -->
        <p-tabPanel header="Silences">
          <div class="tab-actions mb-3">
            <button pButton icon="pi pi-plus" label="Create Silence" (click)="showSilenceDialog()"></button>
          </div>
          <p-table [value]="silences" styleClass="p-datatable-sm" [paginator]="true" [rows]="15">
            <ng-template pTemplate="header">
              <tr>
                <th>Matchers</th>
                <th>Comment</th>
                <th>Status</th>
                <th>Starts</th>
                <th>Ends</th>
                <th>Actions</th>
              </tr>
            </ng-template>
            <ng-template pTemplate="body" let-silence>
              <tr>
                <td>
                  <span *ngFor="let matcher of silence.matchers; let last = last">
                    <p-tag [value]="formatMatcher(matcher)" severity="info" styleClass="mr-1"></p-tag>
                  </span>
                </td>
                <td>{{ silence.comment || '-' }}</td>
                <td>
                  <p-tag [value]="silence.status" [severity]="getSilenceStatusColor(silence.status)"></p-tag>
                </td>
                <td>{{ silence.startsAt | date:'short' }}</td>
                <td>{{ silence.endsAt | date:'short' }}</td>
                <td>
                  <button pButton icon="pi pi-clock" class="p-button-text p-button-sm p-button-warning"
                          pTooltip="Expire now" *ngIf="silence.status === 'active'"
                          (click)="expireSilence(silence)"></button>
                  <button pButton icon="pi pi-trash" class="p-button-text p-button-sm p-button-danger"
                          (click)="confirmDeleteSilence(silence)"></button>
                </td>
              </tr>
            </ng-template>
            <ng-template pTemplate="emptymessage">
              <tr>
                <td colspan="6" class="text-center p-4 text-muted">No silences configured.</td>
              </tr>
            </ng-template>
          </p-table>
        </p-tabPanel>

        <!-- Notification Channels Tab -->
        <p-tabPanel header="Notification Channels">
          <div class="tab-actions mb-3">
            <button pButton icon="pi pi-plus" label="Add Channel" (click)="showChannelDialog()"></button>
          </div>
          <div class="grid">
            @for (channel of notificationChannels; track channel.id) {
              <div class="col-12 md:col-6 lg:col-4">
                <p-card>
                  <div class="flex align-items-center gap-3">
                    <i [class]="getChannelIcon(channel.type)" class="text-2xl"></i>
                    <div class="flex-1">
                      <h4 class="m-0">{{ channel.name }}</h4>
                      <span class="text-muted text-sm">{{ channel.type }}</span>
                      <span *ngIf="channel.isDefault" class="ml-2">
                        <p-tag value="Default" severity="info"></p-tag>
                      </span>
                    </div>
                    <div class="flex gap-1">
                      <button pButton icon="pi pi-power-off" class="p-button-text p-button-sm"
                              [class.text-green-500]="channel.enabled" [class.text-red-500]="!channel.enabled"
                              pTooltip="Toggle enabled" (click)="toggleChannel(channel)"></button>
                      <button pButton icon="pi pi-send" class="p-button-text p-button-sm"
                              pTooltip="Send test" (click)="testChannel(channel)"></button>
                      <button pButton icon="pi pi-trash" class="p-button-text p-button-sm p-button-danger"
                              (click)="confirmDeleteChannel(channel)"></button>
                    </div>
                  </div>
                </p-card>
              </div>
            }
            <div class="col-12" *ngIf="notificationChannels.length === 0">
              <p class="text-center text-muted p-4">No notification channels configured yet.</p>
            </div>
          </div>
        </p-tabPanel>
      </p-tabView>

      <!-- Create/Edit Rule Dialog -->
      <p-dialog [(visible)]="ruleDialogVisible" [header]="editingRule ? 'Edit Alert Rule' : 'Create Alert Rule'"
                [style]="{width: '600px'}" [modal]="true">
        <div class="flex flex-column gap-3" *ngIf="ruleForm">
          <div class="flex flex-column gap-1">
            <label>Name *</label>
            <input pInputText [(ngModel)]="ruleForm.name" placeholder="Alert rule name" />
          </div>
          <div class="flex flex-column gap-1">
            <label>Description</label>
            <textarea pInputTextarea [(ngModel)]="ruleForm.description" rows="2" placeholder="Description"></textarea>
          </div>
          <div class="flex gap-3">
            <div class="flex flex-column gap-1 flex-1">
              <label>Type *</label>
              <p-dropdown [options]="ruleTypeOptions" [(ngModel)]="ruleForm.type" placeholder="Select type"></p-dropdown>
            </div>
            <div class="flex flex-column gap-1 flex-1">
              <label>Source *</label>
              <p-dropdown [options]="ruleSourceOptions" [(ngModel)]="ruleForm.source" placeholder="Select source"></p-dropdown>
            </div>
          </div>
          <div class="flex flex-column gap-1">
            <label>Query *</label>
            <textarea pInputTextarea [(ngModel)]="ruleForm.query" rows="2" placeholder="PromQL or log query"></textarea>
          </div>
          <div class="flex gap-3">
            <div class="flex flex-column gap-1 flex-1">
              <label>Severity *</label>
              <p-dropdown [options]="severityOptions" [(ngModel)]="ruleForm.severity" placeholder="Select severity"></p-dropdown>
            </div>
            <div class="flex flex-column gap-1 flex-1">
              <label>Cooldown (minutes)</label>
              <p-inputNumber [(ngModel)]="ruleForm.cooldownMinutes" [min]="0" [max]="1440"></p-inputNumber>
            </div>
          </div>
          <div class="flex gap-3">
            <div class="flex flex-column gap-1 flex-1">
              <label>Evaluation Interval (seconds)</label>
              <p-inputNumber [(ngModel)]="ruleForm.evaluationIntervalSeconds" [min]="10" [max]="3600"></p-inputNumber>
            </div>
            <div class="flex flex-column gap-1 flex-1">
              <label>For Duration (seconds)</label>
              <p-inputNumber [(ngModel)]="ruleForm.forDurationSeconds" [min]="0" [max]="3600"></p-inputNumber>
            </div>
          </div>
          <div class="flex flex-column gap-1">
            <label>Condition (JSON) *</label>
            <textarea pInputTextarea [(ngModel)]="ruleConditionJson" rows="3"
                      placeholder='{"operator": "gt", "threshold": 100}'></textarea>
          </div>
        </div>
        <ng-template pTemplate="footer">
          <button pButton label="Cancel" class="p-button-text" (click)="ruleDialogVisible = false"></button>
          <button pButton [label]="editingRule ? 'Update' : 'Create'" (click)="saveRule()"></button>
        </ng-template>
      </p-dialog>

      <!-- Create Silence Dialog -->
      <p-dialog [(visible)]="silenceDialogVisible" header="Create Silence"
                [style]="{width: '500px'}" [modal]="true">
        <div class="flex flex-column gap-3" *ngIf="silenceForm">
          <div class="flex flex-column gap-1">
            <label>Matcher Label *</label>
            <input pInputText [(ngModel)]="silenceMatcherName" placeholder="e.g., alertname" />
          </div>
          <div class="flex flex-column gap-1">
            <label>Matcher Value *</label>
            <input pInputText [(ngModel)]="silenceMatcherValue" placeholder="e.g., HighErrorRate" />
          </div>
          <div class="flex gap-3">
            <div class="flex flex-column gap-1 flex-1">
              <label>Duration (hours) *</label>
              <p-inputNumber [(ngModel)]="silenceDurationHours" [min]="1" [max]="720"></p-inputNumber>
            </div>
          </div>
          <div class="flex flex-column gap-1">
            <label>Comment</label>
            <textarea pInputTextarea [(ngModel)]="silenceForm.comment" rows="2" placeholder="Reason for silence"></textarea>
          </div>
        </div>
        <ng-template pTemplate="footer">
          <button pButton label="Cancel" class="p-button-text" (click)="silenceDialogVisible = false"></button>
          <button pButton label="Create" (click)="saveSilence()"></button>
        </ng-template>
      </p-dialog>

      <!-- Create Channel Dialog -->
      <p-dialog [(visible)]="channelDialogVisible" header="Add Notification Channel"
                [style]="{width: '500px'}" [modal]="true">
        <div class="flex flex-column gap-3" *ngIf="channelForm">
          <div class="flex flex-column gap-1">
            <label>Name *</label>
            <input pInputText [(ngModel)]="channelForm.name" placeholder="Channel name" />
          </div>
          <div class="flex flex-column gap-1">
            <label>Type *</label>
            <p-dropdown [options]="channelTypeOptions" [(ngModel)]="channelForm.type"
                        placeholder="Select type" (onChange)="onChannelTypeChange()"></p-dropdown>
          </div>
          <div class="flex flex-column gap-1">
            <label>Configuration (JSON) *</label>
            <textarea pInputTextarea [(ngModel)]="channelConfigJson" rows="4"
                      [placeholder]="channelConfigPlaceholder"></textarea>
          </div>
          <div class="flex align-items-center gap-2">
            <p-inputSwitch [(ngModel)]="channelForm.isDefault"></p-inputSwitch>
            <label>Set as default channel</label>
          </div>
        </div>
        <ng-template pTemplate="footer">
          <button pButton label="Cancel" class="p-button-text" (click)="channelDialogVisible = false"></button>
          <button pButton label="Create" (click)="saveChannel()"></button>
        </ng-template>
      </p-dialog>
    </div>
  `,
  styles: [`
    .page-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 1.5rem;
      flex-wrap: wrap;
      gap: 1rem;

      h1 {
        margin: 0;
        font-size: 1.5rem;
      }
    }
    .tab-actions {
      display: flex;
      align-items: center;
      gap: 0.5rem;
    }
  `]
})
export class AlertListComponent implements OnInit, OnDestroy {
  private destroy$ = new Subject<void>();

  // Data
  alertInstances: AlertInstance[] = [];
  alertRules: AlertRule[] = [];
  silences: AlertSilence[] = [];
  notificationChannels: NotificationChannel[] = [];
  stats: AlertStats | null = null;

  // Filters
  instanceStatusFilter: string | null = null;
  instanceStatusOptions = [
    { label: 'Firing', value: 'firing' },
    { label: 'Resolved', value: 'resolved' },
    { label: 'Silenced', value: 'silenced' },
    { label: 'Acknowledged', value: 'acknowledged' }
  ];

  // Rule Dialog
  ruleDialogVisible = false;
  editingRule: AlertRule | null = null;
  ruleForm: any = {};
  ruleConditionJson = '';
  ruleTypeOptions = [
    { label: 'Threshold', value: 'threshold' },
    { label: 'Anomaly', value: 'anomaly' },
    { label: 'Composite', value: 'composite' },
    { label: 'Absence', value: 'absence' }
  ];
  ruleSourceOptions = [
    { label: 'Metrics', value: 'metrics' },
    { label: 'Logs', value: 'logs' },
    { label: 'Traces', value: 'traces' }
  ];
  severityOptions = [
    { label: 'Critical', value: 'critical' },
    { label: 'High', value: 'high' },
    { label: 'Medium', value: 'medium' },
    { label: 'Low', value: 'low' },
    { label: 'Info', value: 'info' }
  ];

  // Silence Dialog
  silenceDialogVisible = false;
  silenceForm: any = {};
  silenceMatcherName = '';
  silenceMatcherValue = '';
  silenceDurationHours = 2;

  // Channel Dialog
  channelDialogVisible = false;
  channelForm: any = {};
  channelConfigJson = '';
  channelConfigPlaceholder = '{"webhookUrl": "https://..."}';
  channelTypeOptions = [
    { label: 'Email', value: 'email' },
    { label: 'Slack', value: 'slack' },
    { label: 'Webhook', value: 'webhook' },
    { label: 'PagerDuty', value: 'pagerduty' },
    { label: 'Microsoft Teams', value: 'teams' }
  ];

  constructor(
    private alertService: AlertService,
    private notificationService: NotificationService,
    private confirmationService: ConfirmationService,
    private messageService: MessageService
  ) {}

  ngOnInit() {
    this.loadAll();
  }

  ngOnDestroy() {
    this.destroy$.next();
    this.destroy$.complete();
  }

  loadAll() {
    forkJoin({
      instances: this.alertService.getInstances(),
      rules: this.alertService.getRules(),
      silences: this.alertService.getSilences(),
      channels: this.notificationService.getChannels(),
      stats: this.alertService.getStats()
    }).pipe(takeUntil(this.destroy$)).subscribe({
      next: (result) => {
        this.alertInstances = result.instances || [];
        this.alertRules = result.rules || [];
        this.silences = result.silences || [];
        this.notificationChannels = result.channels || [];
        this.stats = result.stats;
      },
      error: (err) => {
        console.error('Failed to load alert data:', err);
        this.messageService.add({ severity: 'error', summary: 'Error', detail: 'Failed to load alert data' });
      }
    });
  }

  loadInstances() {
    const params: any = {};
    if (this.instanceStatusFilter) {
      params.status = this.instanceStatusFilter;
    }
    this.alertService.getInstances(params).pipe(takeUntil(this.destroy$)).subscribe({
      next: (instances) => this.alertInstances = instances || [],
      error: () => this.messageService.add({ severity: 'error', summary: 'Error', detail: 'Failed to load instances' })
    });
  }

  // Alert Instance Actions
  acknowledgeAlert(alert: AlertInstance) {
    this.alertService.acknowledgeInstance(alert.id).pipe(takeUntil(this.destroy$)).subscribe({
      next: () => {
        this.messageService.add({ severity: 'success', summary: 'Success', detail: 'Alert acknowledged' });
        this.loadAll();
      },
      error: () => this.messageService.add({ severity: 'error', summary: 'Error', detail: 'Failed to acknowledge alert' })
    });
  }

  resolveAlert(alert: AlertInstance) {
    this.alertService.resolveInstance(alert.id).pipe(takeUntil(this.destroy$)).subscribe({
      next: () => {
        this.messageService.add({ severity: 'success', summary: 'Success', detail: 'Alert resolved' });
        this.loadAll();
      },
      error: () => this.messageService.add({ severity: 'error', summary: 'Error', detail: 'Failed to resolve alert' })
    });
  }

  silenceAlert(alert: AlertInstance) {
    this.alertService.silenceInstance(alert.id).pipe(takeUntil(this.destroy$)).subscribe({
      next: () => {
        this.messageService.add({ severity: 'success', summary: 'Success', detail: 'Alert silenced' });
        this.loadAll();
      },
      error: () => this.messageService.add({ severity: 'error', summary: 'Error', detail: 'Failed to silence alert' })
    });
  }

  // Rule CRUD
  showRuleDialog() {
    this.editingRule = null;
    this.ruleForm = {
      name: '', description: '', type: 'threshold', source: 'metrics',
      query: '', severity: 'medium', cooldownMinutes: 5,
      evaluationIntervalSeconds: 60, forDurationSeconds: 0
    };
    this.ruleConditionJson = '{"operator": "gt", "threshold": 100}';
    this.ruleDialogVisible = true;
  }

  editRule(rule: AlertRule) {
    this.editingRule = rule;
    this.ruleForm = { ...rule };
    this.ruleConditionJson = JSON.stringify(rule.condition, null, 2);
    this.ruleDialogVisible = true;
  }

  saveRule() {
    let condition: any;
    try {
      condition = JSON.parse(this.ruleConditionJson);
    } catch {
      this.messageService.add({ severity: 'error', summary: 'Error', detail: 'Invalid condition JSON' });
      return;
    }

    if (this.editingRule) {
      const update = { ...this.ruleForm, condition };
      this.alertService.updateRule(this.editingRule.id, update).pipe(takeUntil(this.destroy$)).subscribe({
        next: () => {
          this.messageService.add({ severity: 'success', summary: 'Success', detail: 'Rule updated' });
          this.ruleDialogVisible = false;
          this.loadAll();
        },
        error: () => this.messageService.add({ severity: 'error', summary: 'Error', detail: 'Failed to update rule' })
      });
    } else {
      const request: AlertRuleCreateRequest = { ...this.ruleForm, condition };
      this.alertService.createRule(request).pipe(takeUntil(this.destroy$)).subscribe({
        next: () => {
          this.messageService.add({ severity: 'success', summary: 'Success', detail: 'Rule created' });
          this.ruleDialogVisible = false;
          this.loadAll();
        },
        error: () => this.messageService.add({ severity: 'error', summary: 'Error', detail: 'Failed to create rule' })
      });
    }
  }

  toggleRule(rule: AlertRule) {
    this.alertService.toggleRule(rule.id).pipe(takeUntil(this.destroy$)).subscribe({
      next: () => {
        this.messageService.add({ severity: 'success', summary: 'Success', detail: `Rule ${rule.enabled ? 'disabled' : 'enabled'}` });
        this.loadAll();
      },
      error: () => this.messageService.add({ severity: 'error', summary: 'Error', detail: 'Failed to toggle rule' })
    });
  }

  confirmDeleteRule(rule: AlertRule) {
    this.confirmationService.confirm({
      message: `Delete alert rule "${rule.name}"?`,
      accept: () => {
        this.alertService.deleteRule(rule.id).pipe(takeUntil(this.destroy$)).subscribe({
          next: () => {
            this.messageService.add({ severity: 'success', summary: 'Success', detail: 'Rule deleted' });
            this.loadAll();
          },
          error: () => this.messageService.add({ severity: 'error', summary: 'Error', detail: 'Failed to delete rule' })
        });
      }
    });
  }

  // Silence CRUD
  showSilenceDialog() {
    this.silenceForm = { comment: '' };
    this.silenceMatcherName = 'alertname';
    this.silenceMatcherValue = '';
    this.silenceDurationHours = 2;
    this.silenceDialogVisible = true;
  }

  saveSilence() {
    if (!this.silenceMatcherName || !this.silenceMatcherValue) {
      this.messageService.add({ severity: 'error', summary: 'Error', detail: 'Matcher name and value are required' });
      return;
    }
    const now = new Date();
    const end = new Date(now.getTime() + this.silenceDurationHours * 60 * 60 * 1000);
    const request: AlertSilenceCreateRequest = {
      matchers: [{ name: this.silenceMatcherName, value: this.silenceMatcherValue, isRegex: 'false' }],
      startsAt: now.toISOString(),
      endsAt: end.toISOString(),
      comment: this.silenceForm.comment
    };

    this.alertService.createSilence(request).pipe(takeUntil(this.destroy$)).subscribe({
      next: () => {
        this.messageService.add({ severity: 'success', summary: 'Success', detail: 'Silence created' });
        this.silenceDialogVisible = false;
        this.loadAll();
      },
      error: () => this.messageService.add({ severity: 'error', summary: 'Error', detail: 'Failed to create silence' })
    });
  }

  expireSilence(silence: AlertSilence) {
    this.alertService.expireSilence(silence.id).pipe(takeUntil(this.destroy$)).subscribe({
      next: () => {
        this.messageService.add({ severity: 'success', summary: 'Success', detail: 'Silence expired' });
        this.loadAll();
      },
      error: () => this.messageService.add({ severity: 'error', summary: 'Error', detail: 'Failed to expire silence' })
    });
  }

  confirmDeleteSilence(silence: AlertSilence) {
    this.confirmationService.confirm({
      message: 'Delete this silence?',
      accept: () => {
        this.alertService.deleteSilence(silence.id).pipe(takeUntil(this.destroy$)).subscribe({
          next: () => {
            this.messageService.add({ severity: 'success', summary: 'Success', detail: 'Silence deleted' });
            this.loadAll();
          },
          error: () => this.messageService.add({ severity: 'error', summary: 'Error', detail: 'Failed to delete silence' })
        });
      }
    });
  }

  // Notification Channel CRUD
  showChannelDialog() {
    this.channelForm = { name: '', type: 'slack', isDefault: false };
    this.channelConfigJson = '{"webhookUrl": "https://hooks.slack.com/services/..."}';
    this.channelConfigPlaceholder = this.getConfigPlaceholder('slack');
    this.channelDialogVisible = true;
  }

  onChannelTypeChange() {
    this.channelConfigPlaceholder = this.getConfigPlaceholder(this.channelForm.type);
    this.channelConfigJson = this.channelConfigPlaceholder;
  }

  saveChannel() {
    let config: any;
    try {
      config = JSON.parse(this.channelConfigJson);
    } catch {
      this.messageService.add({ severity: 'error', summary: 'Error', detail: 'Invalid config JSON' });
      return;
    }

    const request: NotificationChannelCreateRequest = {
      name: this.channelForm.name,
      type: this.channelForm.type,
      config,
      isDefault: this.channelForm.isDefault
    };

    this.notificationService.createChannel(request).pipe(takeUntil(this.destroy$)).subscribe({
      next: () => {
        this.messageService.add({ severity: 'success', summary: 'Success', detail: 'Channel created' });
        this.channelDialogVisible = false;
        this.loadAll();
      },
      error: () => this.messageService.add({ severity: 'error', summary: 'Error', detail: 'Failed to create channel' })
    });
  }

  toggleChannel(channel: NotificationChannel) {
    this.notificationService.toggleChannel(channel.id).pipe(takeUntil(this.destroy$)).subscribe({
      next: () => {
        this.messageService.add({ severity: 'success', summary: 'Success', detail: `Channel ${channel.enabled ? 'disabled' : 'enabled'}` });
        this.loadAll();
      },
      error: () => this.messageService.add({ severity: 'error', summary: 'Error', detail: 'Failed to toggle channel' })
    });
  }

  testChannel(channel: NotificationChannel) {
    this.notificationService.testChannel({ channelId: channel.id, message: 'Test notification from LAMP' })
      .pipe(takeUntil(this.destroy$)).subscribe({
        next: () => this.messageService.add({ severity: 'success', summary: 'Success', detail: 'Test notification sent' }),
        error: () => this.messageService.add({ severity: 'error', summary: 'Error', detail: 'Failed to send test notification' })
      });
  }

  confirmDeleteChannel(channel: NotificationChannel) {
    this.confirmationService.confirm({
      message: `Delete notification channel "${channel.name}"?`,
      accept: () => {
        this.notificationService.deleteChannel(channel.id).pipe(takeUntil(this.destroy$)).subscribe({
          next: () => {
            this.messageService.add({ severity: 'success', summary: 'Success', detail: 'Channel deleted' });
            this.loadAll();
          },
          error: () => this.messageService.add({ severity: 'error', summary: 'Error', detail: 'Failed to delete channel' })
        });
      }
    });
  }

  // Helpers
  getSeverityColor(severity: string): 'success' | 'info' | 'warning' | 'danger' {
    switch (severity) {
      case 'critical': return 'danger';
      case 'high': return 'danger';
      case 'medium': return 'warning';
      case 'low': return 'info';
      case 'info': return 'info';
      default: return 'info';
    }
  }

  getStatusColor(status: string): 'success' | 'info' | 'warning' | 'danger' {
    switch (status) {
      case 'firing': return 'danger';
      case 'resolved': return 'success';
      case 'silenced': return 'info';
      case 'acknowledged': return 'warning';
      default: return 'info';
    }
  }

  getSilenceStatusColor(status: string): 'success' | 'info' | 'warning' | 'danger' {
    switch (status) {
      case 'active': return 'success';
      case 'pending': return 'warning';
      case 'expired': return 'info';
      default: return 'info';
    }
  }

  getChannelIcon(type: string): string {
    switch (type) {
      case 'slack': return 'pi pi-slack';
      case 'email': return 'pi pi-envelope';
      case 'pagerduty': return 'pi pi-phone';
      case 'webhook': return 'pi pi-link';
      case 'teams': return 'pi pi-microsoft';
      default: return 'pi pi-bell';
    }
  }

  formatMatcher(matcher: Record<string, string>): string {
    return `${matcher['name']}=${matcher['value']}`;
  }

  private getConfigPlaceholder(type: string): string {
    switch (type) {
      case 'slack': return '{"webhookUrl": "https://hooks.slack.com/services/...", "channel": "#alerts"}';
      case 'email': return '{"to": "ops@example.com", "from": "alerts@lamp.local"}';
      case 'webhook': return '{"url": "https://...", "headers": {}}';
      case 'pagerduty': return '{"routingKey": "your-routing-key"}';
      case 'teams': return '{"webhookUrl": "https://outlook.office.com/webhook/..."}';
      default: return '{}';
    }
  }
}
