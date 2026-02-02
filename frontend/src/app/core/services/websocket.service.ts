import { Injectable, OnDestroy } from '@angular/core';
import { Observable, Subject, BehaviorSubject, timer } from 'rxjs';
import { filter, takeUntil, retryWhen, delay } from 'rxjs/operators';
import { environment } from '../../../environments/environment';
import { LogEntry } from './log.service';

export type ConnectionStatus = 'connected' | 'connecting' | 'disconnected' | 'error';

interface StompFrame {
  command: string;
  headers: Record<string, string>;
  body: string;
}

@Injectable({
  providedIn: 'root'
})
export class WebSocketService implements OnDestroy {
  private socket: WebSocket | null = null;
  private destroy$ = new Subject<void>();
  private messageSubject = new Subject<LogEntry>();
  private statusSubject = new BehaviorSubject<ConnectionStatus>('disconnected');
  private subscriptions: Map<string, Subject<any>> = new Map();
  private reconnectAttempts = 0;
  private maxReconnectAttempts = 5;
  private isConnecting = false;
  private stompConnected = false;

  constructor() {}

  ngOnDestroy(): void {
    this.disconnect();
    this.destroy$.next();
    this.destroy$.complete();
  }

  get connectionStatus$(): Observable<ConnectionStatus> {
    return this.statusSubject.asObservable();
  }

  get isConnected(): boolean {
    return this.stompConnected;
  }

  connect(): void {
    if (this.isConnecting || this.stompConnected) {
      return;
    }

    this.isConnecting = true;
    this.statusSubject.next('connecting');

    const wsUrl = environment.wsUrl || `ws://${window.location.hostname}:8082/ws`;

    try {
      this.socket = new WebSocket(`${wsUrl}/websocket`);

      this.socket.onopen = () => {
        console.log('WebSocket connected');
        this.sendStompConnect();
      };

      this.socket.onmessage = (event) => {
        this.handleStompMessage(event.data);
      };

      this.socket.onerror = (error) => {
        console.error('WebSocket error:', error);
        this.statusSubject.next('error');
        this.isConnecting = false;
      };

      this.socket.onclose = (event) => {
        console.log('WebSocket closed:', event.code, event.reason);
        this.stompConnected = false;
        this.isConnecting = false;
        this.statusSubject.next('disconnected');

        if (this.reconnectAttempts < this.maxReconnectAttempts) {
          this.reconnectAttempts++;
          const delayMs = Math.min(1000 * Math.pow(2, this.reconnectAttempts), 30000);
          console.log(`Reconnecting in ${delayMs}ms (attempt ${this.reconnectAttempts})`);
          timer(delayMs).pipe(takeUntil(this.destroy$)).subscribe(() => this.connect());
        }
      };
    } catch (error) {
      console.error('Failed to create WebSocket:', error);
      this.statusSubject.next('error');
      this.isConnecting = false;
    }
  }

  disconnect(): void {
    this.reconnectAttempts = this.maxReconnectAttempts; // Prevent reconnection

    if (this.socket) {
      // Send STOMP DISCONNECT
      if (this.stompConnected) {
        this.sendStompFrame({ command: 'DISCONNECT', headers: {}, body: '' });
      }
      this.socket.close();
      this.socket = null;
    }

    this.stompConnected = false;
    this.statusSubject.next('disconnected');
    this.subscriptions.forEach(subject => subject.complete());
    this.subscriptions.clear();
  }

  subscribeLogs(): Observable<LogEntry> {
    return this.subscribe<LogEntry>('/topic/logs');
  }

  subscribe<T>(destination: string): Observable<T> {
    if (!this.subscriptions.has(destination)) {
      const subject = new Subject<T>();
      this.subscriptions.set(destination, subject);

      // Subscribe via STOMP if connected
      if (this.stompConnected) {
        this.sendStompSubscribe(destination);
      }
    }

    return this.subscriptions.get(destination)!.asObservable();
  }

  unsubscribe(destination: string): void {
    const subject = this.subscriptions.get(destination);
    if (subject) {
      // Send STOMP UNSUBSCRIBE
      if (this.stompConnected) {
        this.sendStompFrame({
          command: 'UNSUBSCRIBE',
          headers: { id: destination },
          body: ''
        });
      }
      subject.complete();
      this.subscriptions.delete(destination);
    }
  }

  private sendStompConnect(): void {
    this.sendStompFrame({
      command: 'CONNECT',
      headers: {
        'accept-version': '1.2,1.1,1.0',
        'heart-beat': '10000,10000'
      },
      body: ''
    });
  }

  private sendStompSubscribe(destination: string): void {
    this.sendStompFrame({
      command: 'SUBSCRIBE',
      headers: {
        id: destination,
        destination: destination,
        ack: 'auto'
      },
      body: ''
    });
  }

  private sendStompFrame(frame: StompFrame): void {
    if (this.socket && this.socket.readyState === WebSocket.OPEN) {
      let message = `${frame.command}\n`;

      for (const [key, value] of Object.entries(frame.headers)) {
        message += `${key}:${value}\n`;
      }

      message += '\n';
      message += frame.body;
      message += '\0';

      this.socket.send(message);
    }
  }

  private handleStompMessage(data: string): void {
    const frame = this.parseStompFrame(data);

    switch (frame.command) {
      case 'CONNECTED':
        console.log('STOMP connected');
        this.stompConnected = true;
        this.isConnecting = false;
        this.reconnectAttempts = 0;
        this.statusSubject.next('connected');

        // Subscribe to all pending subscriptions
        this.subscriptions.forEach((_, destination) => {
          this.sendStompSubscribe(destination);
        });
        break;

      case 'MESSAGE':
        const destination = frame.headers['destination'];
        const subject = this.subscriptions.get(destination);
        if (subject && frame.body) {
          try {
            const message = JSON.parse(frame.body);
            subject.next(message);
          } catch (e) {
            console.error('Failed to parse STOMP message body:', e);
          }
        }
        break;

      case 'ERROR':
        console.error('STOMP error:', frame.body);
        this.statusSubject.next('error');
        break;

      case 'RECEIPT':
        // Handle receipts if needed
        break;

      default:
        // Heartbeat or unknown frame
        break;
    }
  }

  private parseStompFrame(data: string): StompFrame {
    const lines = data.split('\n');
    const command = lines[0] || '';
    const headers: Record<string, string> = {};
    let body = '';
    let i = 1;

    // Parse headers
    while (i < lines.length && lines[i] !== '') {
      const colonIndex = lines[i].indexOf(':');
      if (colonIndex > 0) {
        const key = lines[i].substring(0, colonIndex);
        const value = lines[i].substring(colonIndex + 1);
        headers[key] = value;
      }
      i++;
    }

    // Skip empty line
    i++;

    // Parse body (everything until null terminator)
    while (i < lines.length) {
      body += lines[i];
      if (i < lines.length - 1) body += '\n';
      i++;
    }

    // Remove null terminator
    body = body.replace(/\0/g, '');

    return { command, headers, body };
  }
}
