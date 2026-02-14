import { Component, signal, OnInit, inject, ChangeDetectionStrategy } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { UsersService } from '../../services/Users/users-service';
import { RouterLink } from "@angular/router";
import { Router } from '@angular/router';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './register.html',
  styleUrls: ['./register.css'],
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Register implements OnInit {

  private fb = inject(FormBuilder);
  private usersService = inject(UsersService);
  private router = inject(Router);

  registerForm!: FormGroup;
  registerStatus = signal<{ success: boolean; message: string } | null>(null);

  private readonly passwordRegex =
    /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{8,}$/;

  ngOnInit() {
    this.registerForm = this.fb.group({
      name: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      role: ['INVESTIGATOR'],
      password: ['', [Validators.required, Validators.pattern(this.passwordRegex)]],
    });
  }

  onRegister() {
    if (this.registerForm.invalid) {
      this.registerForm.markAllAsTouched();
      this.registerStatus.set({
        success: false,
        message: 'Please resolve the highlighted errors.',
      });
      return;
    }

    const newUser = this.registerForm.value;

    this.usersService.register(newUser).subscribe({
      next: (res) => {
        this.registerStatus.set({ success: true, message: 'Registration successful! Redirecting...' });
        
        // Delay navigation slightly so user can see the success message
        setTimeout(() => {
          this.router.navigate(['/login']);
          this.registerForm.reset();
        }, 1500);
      },
      error: (err) => {
        console.error('Registration Error:', err);
        
        let errorMessage = 'An error occurred. Please try again later.';

        // Handle specific HTTP Status Codes
        if (err.status === 409) {
          errorMessage = 'This email is already registered. Please use a different one or log in.';
        } else if (err.status === 400) {
          errorMessage = 'Invalid data provided. Please check your inputs.';
        } else if (err.error?.message) {
          errorMessage = err.error.message;
        }

        this.registerStatus.set({
          success: false,
          message: errorMessage,
        });
      }
    });
  }
  
}