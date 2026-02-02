import { Component, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router, RouterLink, ActivatedRoute } from '@angular/router';
import { InputTextModule } from 'primeng/inputtext';
import { PasswordModule } from 'primeng/password';
import { ButtonModule } from 'primeng/button';
import { CheckboxModule } from 'primeng/checkbox';
import { MessageModule } from 'primeng/message';
import { AuthService } from '@core/services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    RouterLink,
    InputTextModule,
    PasswordModule,
    ButtonModule,
    CheckboxModule,
    MessageModule
  ],
  template: `
    <div class="auth-card">
      <h2>Welcome back</h2>
      <p class="subtitle">Sign in to your account</p>

      @if (errorMessage()) {
        <p-message severity="error" [text]="errorMessage()"></p-message>
      }

      <form [formGroup]="loginForm" (ngSubmit)="onSubmit()">
        <div class="field">
          <label for="email">Email</label>
          <input
            id="email"
            type="email"
            pInputText
            formControlName="email"
            placeholder="Enter your email"
            class="w-full"
          />
          @if (loginForm.get('email')?.touched && loginForm.get('email')?.errors?.['required']) {
            <small class="p-error">Email is required</small>
          }
          @if (loginForm.get('email')?.touched && loginForm.get('email')?.errors?.['email']) {
            <small class="p-error">Please enter a valid email</small>
          }
        </div>

        <div class="field">
          <label for="password">Password</label>
          <p-password
            id="password"
            formControlName="password"
            placeholder="Enter your password"
            [toggleMask]="true"
            [feedback]="false"
            styleClass="w-full"
            inputStyleClass="w-full"
          ></p-password>
          @if (loginForm.get('password')?.touched && loginForm.get('password')?.errors?.['required']) {
            <small class="p-error">Password is required</small>
          }
        </div>

        <div class="flex justify-content-between align-items-center mb-4">
          <div class="flex align-items-center">
            <p-checkbox
              formControlName="rememberMe"
              [binary]="true"
              inputId="rememberMe"
            ></p-checkbox>
            <label for="rememberMe" class="ml-2">Remember me</label>
          </div>
          <a routerLink="/auth/forgot-password" class="text-primary">Forgot password?</a>
        </div>

        <p-button
          type="submit"
          label="Sign In"
          [loading]="isLoading()"
          styleClass="w-full"
          [disabled]="loginForm.invalid || isLoading()"
        ></p-button>
      </form>

      <div class="auth-footer">
        <span>Don't have an account?</span>
        <a routerLink="/auth/register">Create account</a>
      </div>
    </div>
  `,
  styles: [`
    .auth-card {
      background: white;
      border-radius: 12px;
      padding: 2rem;
      box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);

      h2 {
        margin: 0 0 0.25rem 0;
        color: #1e293b;
        font-size: 1.5rem;
      }

      .subtitle {
        color: #64748b;
        margin: 0 0 1.5rem 0;
      }
    }

    .field {
      margin-bottom: 1.25rem;

      label {
        display: block;
        margin-bottom: 0.5rem;
        font-weight: 500;
        color: #334155;
      }
    }

    .auth-footer {
      text-align: center;
      margin-top: 1.5rem;
      padding-top: 1.5rem;
      border-top: 1px solid #e2e8f0;
      color: #64748b;

      a {
        color: #3b82f6;
        font-weight: 500;
        margin-left: 0.25rem;
      }
    }

    :host ::ng-deep {
      .p-password {
        width: 100%;
      }

      .p-message {
        width: 100%;
        margin-bottom: 1rem;
      }
    }
  `]
})
export class LoginComponent {
  loginForm: FormGroup;
  isLoading = signal(false);
  errorMessage = signal('');

  private returnUrl: string;

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private router: Router,
    private route: ActivatedRoute
  ) {
    this.loginForm = this.fb.group({
      email: ['', [Validators.required, Validators.email]],
      password: ['', Validators.required],
      rememberMe: [false]
    });

    this.returnUrl = this.route.snapshot.queryParams['returnUrl'] || '/dashboard';
  }

  onSubmit(): void {
    if (this.loginForm.invalid) {
      this.loginForm.markAllAsTouched();
      return;
    }

    this.isLoading.set(true);
    this.errorMessage.set('');

    const { email, password } = this.loginForm.value;

    this.authService.login({ email, password }).subscribe({
      next: (response) => {
        this.isLoading.set(false);
        if (response.success) {
          this.router.navigateByUrl(this.returnUrl);
        }
      },
      error: (error) => {
        this.isLoading.set(false);
        this.errorMessage.set(
          error.error?.error?.message || 'Login failed. Please check your credentials.'
        );
      }
    });
  }
}
