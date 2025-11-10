import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Router } from '@angular/router';
import { Subject, takeUntil } from 'rxjs';
import { LayoutComponent } from '../layout/layout.component';

interface AuditLog {
  id: number;
  eventType: string;
  userId?: number;
  actor?: string;
  source?: string;
  eventDetails: string;
  timestamp: string;
  payload: string;
  createdAt: string;
}

@Component({
  selector: 'app-audit-logs',
  standalone: true,
  imports: [CommonModule, LayoutComponent],
  template: `
    <app-layout>
      <div class="audit-container">
        <h2>Audit Logs (Kafka Messages)</h2>
        <p class="description">Event audit system - Available only for administrators</p>
        
        <div *ngIf="!isAdmin" class="access-denied">
          <div class="warning-icon">!</div>
          <h3>Access Denied</h3>
          <p>Only users with Administrator role can access the audit logs.</p>
          <p class="hint">You must be logged in as administrator to view this information.</p>
          <button (click)="goBack()" class="back-button">Back to Dashboard</button>
        </div>

        <div *ngIf="isAdmin" class="logs-content">
          <div class="admin-info">
            <span class="admin-badge">Admin Panel</span>
            <span class="user-info">User: {{ adminUserEmail }}</span>
          </div>

          <div class="controls">
            <button (click)="refreshLogs()" [disabled]="loading" class="refresh-button">
              {{ loading ? 'Loading...' : 'Refresh' }}
            </button>
            <span class="log-count">Total events: {{ logs.length }}</span>
          </div>

          <div *ngIf="loading && logs.length === 0" class="loading">
            Loading audit logs...
          </div>

          <div *ngIf="!loading && logs.length === 0" class="no-data">
            No audit logs available
          </div>

          <div *ngIf="logs.length > 0" class="logs-list">
            <div *ngFor="let log of logs; trackBy: trackByLogId" class="log-entry" [ngClass]="getLogClass(log.eventType)">
              <div class="log-header">
                <span class="event-type">{{ log.eventType }}</span>
                <span class="timestamp">{{ formatDate(log.timestamp) }}</span>
              </div>
              <div class="log-details">
                <div class="detail-row" *ngIf="log.actor">
                  <strong>Actor:</strong> {{ log.actor }}
                </div>
                <div class="detail-row" *ngIf="log.userId">
                  <strong>User ID:</strong> {{ log.userId }}
                </div>
                <div class="detail-row" *ngIf="log.source">
                  <strong>Source:</strong> {{ log.source }}
                </div>
                <div class="detail-row">
                  <strong>Details:</strong> {{ log.eventDetails }}
                </div>
                <div class="payload-section" *ngIf="log.payload">
                  <button (click)="togglePayload(log.id)" class="toggle-payload">
                    {{ expandedLogs.has(log.id) ? '🔽 Hide' : '▶️ Show' }} JSON Payload
                  </button>
                  <pre *ngIf="expandedLogs.has(log.id)" class="payload">{{ formatJSON(log.payload) }}</pre>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div *ngIf="error" class="error">
          Error: {{ error }}
        </div>
      </div>
    </app-layout>
  `,
  styles: [`
    .audit-container {
      max-width: 1200px;
      margin: 0 auto;
      padding: 20px;
      font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
    }

    h2 {
      color: #333;
      margin-bottom: 8px;
    }

    .description {
      color: #666;
      margin-bottom: 30px;
      font-style: italic;
    }

    .access-denied {
      text-align: center;
      padding: 40px;
      background: #fff3cd;
      border: 1px solid #ffeaa7;
      border-radius: 10px;
      color: #856404;
    }

    .warning-icon {
      font-size: 48px;
      margin-bottom: 20px;
    }

    .hint {
      margin-top: 10px;
      font-size: 14px;
      color: #6c757d;
    }

    .back-button {
      background: linear-gradient(135deg, #6c5ce7, #a29bfe);
      color: white;
      border: none;
      padding: 12px 24px;
      border-radius: 8px;
      cursor: pointer;
      font-size: 16px;
      margin-top: 20px;
      transition: transform 0.2s;
    }

    .back-button:hover {
      transform: translateY(-2px);
    }

    .admin-info {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20px;
      padding: 15px;
      background: linear-gradient(135deg, #667eea, #764ba2);
      color: white;
      border-radius: 10px;
    }

    .admin-badge {
      font-weight: 600;
      font-size: 16px;
    }

    .user-info {
      font-size: 14px;
      opacity: 0.9;
    }

    .controls {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20px;
      padding: 15px;
      background: #f8f9fa;
      border-radius: 8px;
    }

    .refresh-button {
      background: linear-gradient(135deg, #00b894, #00cec9);
      color: white;
      border: none;
      padding: 10px 20px;
      border-radius: 6px;
      cursor: pointer;
      font-size: 14px;
      transition: opacity 0.3s;
    }

    .refresh-button:disabled {
      opacity: 0.6;
      cursor: not-allowed;
    }

    .log-count {
      color: #666;
      font-weight: 500;
    }

    .loading, .no-data {
      text-align: center;
      padding: 40px;
      color: #666;
      font-style: italic;
    }

    .logs-list {
      display: flex;
      flex-direction: column;
      gap: 15px;
    }

    .log-entry {
      background: white;
      border: 1px solid #e0e0e0;
      border-radius: 10px;
      padding: 20px;
      box-shadow: 0 2px 4px rgba(0,0,0,0.1);
      transition: transform 0.2s, box-shadow 0.2s;
    }

    .log-entry:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 12px rgba(0,0,0,0.15);
    }

    .log-entry.user-created {
      border-left: 4px solid #00b894;
    }

    .log-entry.user-event {
      border-left: 4px solid #0984e3;
    }

    .log-entry.error {
      border-left: 4px solid #e74c3c;
    }

    .log-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 15px;
    }

    .event-type {
      background: linear-gradient(135deg, #6c5ce7, #a29bfe);
      color: white;
      padding: 6px 12px;
      border-radius: 20px;
      font-size: 12px;
      font-weight: 600;
      text-transform: uppercase;
    }

    .timestamp {
      color: #666;
      font-size: 14px;
      font-family: 'Courier New', monospace;
    }

    .log-details {
      display: flex;
      flex-direction: column;
      gap: 8px;
    }

    .detail-row {
      display: flex;
      gap: 10px;
      font-size: 14px;
    }

    .detail-row strong {
      color: #333;
      min-width: 80px;
    }

    .payload-section {
      margin-top: 15px;
      border-top: 1px solid #eee;
      padding-top: 15px;
    }

    .toggle-payload {
      background: #f8f9fa;
      border: 1px solid #dee2e6;
      padding: 8px 16px;
      border-radius: 6px;
      cursor: pointer;
      font-size: 12px;
      transition: background-color 0.2s;
    }

    .toggle-payload:hover {
      background: #e9ecef;
    }

    .payload {
      background: #2d3748;
      color: #e2e8f0;
      padding: 15px;
      border-radius: 6px;
      font-size: 12px;
      overflow-x: auto;
      margin-top: 10px;
      border: 1px solid #4a5568;
    }

    .error {
      background: #fee;
      color: #c53030;
      padding: 15px;
      border-radius: 8px;
      border: 1px solid #feb2b2;
      margin-top: 20px;
    }

    @media (max-width: 768px) {
      .audit-container {
        padding: 15px;
      }
      
      .admin-info {
        flex-direction: column;
        gap: 10px;
        text-align: center;
      }
      
      .controls {
        flex-direction: column;
        gap: 15px;
        text-align: center;
      }
      
      .log-header {
        flex-direction: column;
        gap: 10px;
        align-items: flex-start;
      }
    }
  `]
})
export class AuditLogsComponent implements OnInit, OnDestroy {
  logs: AuditLog[] = [];
  loading = false;
  error = '';
  expandedLogs = new Set<number>();
  adminUserEmail = '';
  
  private destroy$ = new Subject<void>();
  private readonly API_URL = 'http://localhost:8080/api';

  constructor(
    private http: HttpClient,
    private router: Router
  ) {}

  get isAdmin(): boolean {
    // Simple verification with localStorage
    const userInfo = localStorage.getItem('user');
    const userRole = localStorage.getItem('role');
    
    // First verification: by role in localStorage
    if (userRole === 'ADMIN') {
      const userData = userInfo ? JSON.parse(userInfo) : null;
      this.adminUserEmail = userData?.email || 'admin@example.com';
      return true;
    }
    
    // Second verification: by saved user data
    if (!userInfo) {
      return false;
    }
    
    try {
      const userData = JSON.parse(userInfo);
      this.adminUserEmail = userData.email || '';
      
      // Check if admin by email or by role
      const isAdminByEmail = userData.email === 'admin@example.com';
      const isAdminByRoles = userData.roles?.includes('ROLE_ADMIN');
      const isAdminByRole = userData.role === 'ADMIN';
      
      return isAdminByEmail || isAdminByRoles || isAdminByRole;
    } catch (error) {
      console.error('Error parsing userInfo:', error);
      return false;
    }
  }

  private getAuthHeaders(): HttpHeaders {
    const token = localStorage.getItem('token');
    return new HttpHeaders().set('Authorization', `Bearer ${token}`);
  }

  ngOnInit() {
    if (this.isAdmin) {
      this.loadAuditLogs();
    }
  }

  ngOnDestroy() {
    this.destroy$.next();
    this.destroy$.complete();
  }

  loadAuditLogs() {
    if (!this.isAdmin) {
      this.error = 'Access denied: Only administrators can view logs';
      return;
    }

    this.loading = true;
    this.error = '';
    
    const headers = this.getAuthHeaders();

    this.http.get<AuditLog[]>(`${this.API_URL}/admin/audit-logs/recent`, { headers })
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (logs) => {
          this.logs = logs;
          this.loading = false;
        },
        error: (error) => {
          console.error('Error loading audit logs:', error);
          this.error = error.error?.message || 'Error loading audit logs';
          this.loading = false;
        }
      });
  }

  refreshLogs() {
    this.loadAuditLogs();
  }

  goBack() {
    this.router.navigate(['/dashboard']);
  }

  togglePayload(logId: number) {
    if (this.expandedLogs.has(logId)) {
      this.expandedLogs.delete(logId);
    } else {
      this.expandedLogs.add(logId);
    }
  }

  trackByLogId(index: number, log: AuditLog): number {
    return log.id;
  }

  getLogClass(eventType: string): string {
    return eventType.toLowerCase().replace('_', '-');
  }

  formatDate(dateString: string): string {
    try {
      const date = new Date(dateString);
      return new Intl.DateTimeFormat('en-US', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
      }).format(date);
    } catch {
      return dateString;
    }
  }

  formatJSON(jsonString: string): string {
    try {
      const parsed = JSON.parse(jsonString);
      return JSON.stringify(parsed, null, 2);
    } catch {
      return jsonString;
    }
  }
}