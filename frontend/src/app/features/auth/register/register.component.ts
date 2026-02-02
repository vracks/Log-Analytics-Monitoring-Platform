import { Component, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { InputTextModule } from 'primeng/inputtext';
import { PasswordModule } from 'primeng/password';
import { ButtonModule } from 'primeng/button';
import { MessageModule } from 'primeng/message';
import { AuthService } from '@core/services/auth.service';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    RouterLink,
    InputTextModule,
    PasswordModule,
    ButtonModule,
    MessageModule
  ],
  template: `
    <div class="auth-card">
      <h2>Create account</h2>
      <p class="subtitle">Get started with LAMP</p>

      @if (errorMessage()) {
        <p-message severity="error" [text]="errorMessage()"></p-message>
      }

      <form [formGroup]="registerForm" (ngSubmit)="onSubmit()">
        <div class="grid">
          <div class="col-6">
            <div class="field">
              <label for="firstName">First Name</label>
              <input
                id="firstName"
                type="text"
                pInputText
                formControlName="firstName"
                placeholder="John"
                class="w-full"
              />
            </div>
          </div>
          <div class="col-6">
            <div class="field">
              <label for="lastName">Last Name</label>
              <input
                id="lastName"
                type="text"
                pInputText
                formControlName="lastName"
                placeholder="Doe"
                class="w-full"
              />
            </div>
          </div>
        </div>

        <div class="field">
          <label for="email">Email</label>
          <input
            id="email"
            type="email"
            pInputText
            formControlName="email"
            placeholder="john.doe@example.com"
            class="w-full"
          />
          @if (registerForm.get('email')?.touched && registerForm.get('email')?.errors?.['required']) {
            <small class="p-error">Email is required</small>
          }
          @if (registerForm.get('email')?.touched && registerForm.get('email')?.errors?.['email']) {
            <small class="p-error">Please enter a valid email</small>
          }
        </div>

        <div class="field">
          <label for="password">Password</label>
          <p-password
            id="password"
            formControlName="password"
            placeholder="Create a password"
            [toggleMask]="true"
            styleClass="w-full"
            inputStyleClass="w-full"
            promptLabel="Choose a password"
            weakLabel="Weak"
            mediumLabel="Medium"
            strongLabel="Strong"
          ></p-password>
          @if (registerForm.get('password')?.touched && registerForm.get('password')?.errors?.['required']) {
            <small class="p-error">Password is required</small>
          }
          @if (registerForm.get('password')?.touched && registerForm.get('password')?.errors?.['minlength']) {
            <small class="p-error">Password must be at least 8 characters</small>
          }
        </div>

        <div class="field">
          <label for="confirmPassword">Confirm Password</label>
          <p-password
            id="confirmPassword"
            formControlName="confirmPassword"
            placeholder="Confirm your password"
            [toggleMask]="true"
            [feedback]="false"
            styleClass="w-full"
            inputStyleClass="w-full"
          ></p-password>
          @if (registerForm.get('confirmPassword')?.touched && registerForm.errors?.['passwordMismatch']) {
            <small class="p-error">Passwords do not match</small>
          }
        </div>

        <p-button
          type="submit"
          label="Create Account"
          [loading]="isLoading()"
          styleClass="w-full"
          [disabled]="registerForm.invalid || isLoading()"
        ></p-button>
      </form>

      <div class="auth-footer">
        <span>Already have an account?</span>
        <a routerLink="/auth/login">Sign in</a>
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
export class RegisterComponent {
  registerForm: FormGroup;
  isLoading = signal(false);
  errorMessage = signal('');

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private router: Router
  ) {
    this.registerForm = this.fb.group({
      firstName: [''],
      lastName: [''],
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.minLength(8)]],
      confirmPassword: ['', Validators.required]
    }, {
      validators: this.passwordMatchValidator
    });
  }

  passwordMatchValidator(form: FormGroup) {
    const password = form.get('password')?.value;
    const confirmPassword = form.get('confirmPassword')?.value;

    if (password !== confirmPassword) {
      return { passwordMismatch: true };
    }
    return null;
  }

  onSubmit(): void {
    if (this.registerForm.invalid) {
      this.registerForm.markAllAsTouched();
      return;
    }

    this.isLoading.set(true);
    this.errorMessage.set('');

    const { email, password, firstName, lastName } = this.registerForm.value;

    this.authService.register({ email, password, firstName, lastName }).subscribe({
      next: (response) => {
        this.isLoading.set(false);
        if (response.success) {
          this.router.navigate(['/dashboard']);
        }
      },
      error: (error) => {
        this.isLoading.set(false);
        this.errorMessage.set(
          error.error?.error?.message || 'Registration failed. Please try again.'
        );
      }
    });
  }
}
