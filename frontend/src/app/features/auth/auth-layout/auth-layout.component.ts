import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-auth-layout',
  standalone: true,
  imports: [RouterOutlet],
  template: `
    <div class="auth-layout">
      <div class="auth-container">
        <div class="auth-header">
          <div class="logo">
            <i class="pi pi-chart-line"></i>
            <span>LAMP</span>
          </div>
          <p class="tagline">Log Analytics & Monitoring Platform</p>
        </div>
        <router-outlet></router-outlet>
      </div>
    </div>
  `,
  styles: [`
    .auth-layout {
      min-height: 100vh;
      display: flex;
      align-items: center;
      justify-content: center;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      padding: 2rem;
    }

    .auth-container {
      width: 100%;
      max-width: 420px;
    }

    .auth-header {
      text-align: center;
      margin-bottom: 2rem;
    }

    .logo {
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 0.75rem;
      color: white;
      font-size: 2rem;
      font-weight: 700;

      i {
        font-size: 2.5rem;
      }
    }

    .tagline {
      color: rgba(255, 255, 255, 0.8);
      margin-top: 0.5rem;
      font-size: 0.95rem;
    }
  `]
})
export class AuthLayoutComponent {}
