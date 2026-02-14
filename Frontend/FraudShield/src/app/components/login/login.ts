import { Component, signal, OnInit, inject } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { UsersService } from '../../services/Users/users-service';
import { Router, RouterLink } from '@angular/router';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './login.html',
  styleUrls: ['./login.css'],
})
export class Login implements OnInit {

  private readonly fb = inject(FormBuilder);
  private readonly usersService = inject(UsersService);
  private readonly router = inject(Router);

  loginForm!: FormGroup;

  authStatus = signal<{ success: boolean; message: string } | null>(null);

  private readonly passwordRegex =
    /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{8,}$/;

  ngOnInit() {
    this.loginForm = this.fb.group({
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.pattern(this.passwordRegex)]]
    });

    // Redirect already logged-in user
    const loggedUser = this.usersService.getLoggedInUser();
    if (loggedUser) {
      const role = (loggedUser.role || '').toString().toLowerCase();
      if (role === 'admin') {
        this.router.navigateByUrl('/admin');
      } else {
        this.router.navigateByUrl('/investigator');
      }
    }
  }
  async onSubmit() {
    if (this.loginForm.invalid) {
      this.loginForm.markAllAsTouched();
      this.authStatus.set({
        success: false,
        message: 'Please resolve the highlighted errors.',
      });
      return;
    }

    const { email, password } = this.loginForm.value;

    // Call UsersService.login which will store token and minimal user info on success
    const resp = await this.usersService.login(email, password);

    if (resp && resp.token) {
      this.authStatus.set({ success: true, message: resp.message || 'Logged in.' });
      this.loginForm.reset();
      const role = (resp.role || '').toString().toLowerCase();
      if (role === 'admin') this.router.navigateByUrl('/admin');
      else this.router.navigateByUrl('/investigator');
    } else {
      this.authStatus.set({ success: false, message: resp?.message || 'Invalid email or password.' });
    }
  }
}